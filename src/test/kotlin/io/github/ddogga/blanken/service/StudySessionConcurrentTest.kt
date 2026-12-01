package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.domain.quiz.Category
import io.github.ddogga.blanken.domain.quiz.Quiz
import io.github.ddogga.blanken.domain.quiz.QuizRevision
import io.github.ddogga.blanken.domain.quiz.QuizSet
import io.github.ddogga.blanken.domain.quiz.Visibility
import io.github.ddogga.blanken.dto.history.StudyHistoryResponse
import io.github.ddogga.blanken.dto.study.QuizResult
import io.github.ddogga.blanken.dto.study.StudyResult
import io.github.ddogga.blanken.dto.study.StudySessionResultsRequest
import io.github.ddogga.blanken.dto.study.StudySessionStartResult
import io.github.ddogga.blanken.repository.CategoryRepository
import io.github.ddogga.blanken.repository.QuizRepository
import io.github.ddogga.blanken.repository.QuizRevisionRepository
import io.github.ddogga.blanken.repository.QuizSetRepository
import io.github.ddogga.blanken.repository.StudyHistoryRepository
import io.github.ddogga.blanken.repository.StudySessionRedisRepository
import io.github.ddogga.blanken.repository.UserRepository
import io.github.ddogga.blanken.support.PostgresTestContainerConfig
import io.github.ddogga.blanken.support.RedisTestContainerConfig
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.jdbc.Sql
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(PostgresTestContainerConfig::class, RedisTestContainerConfig::class)
@ActiveProfiles("test")
@Sql("/user.sql")
class StudySessionConcurrentTest(

    @Autowired private val studySessionService: StudySessionService,
    @Autowired private val studyCompletionService: StudyCompletionService,
    @Autowired private val studyHistoryRepository: StudyHistoryRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val categoryRepository: CategoryRepository,
    @Autowired private val quizSetRepository: QuizSetRepository,
    @Autowired private val quizRepository: QuizRepository,
    @Autowired private val quizRevisionRepository: QuizRevisionRepository,
    @Autowired private val redisTemplate: StringRedisTemplate,
) {

    @BeforeEach
    fun init() {
        val user = userRepository.findFirstByOrderByIdAsc()!!
        USER_ID = user.id!!

        val category = categoryRepository.save(Category(name = CATEGORY_NAME))
        val quizSet = quizSetRepository.save(
            QuizSet(user, category = category, title = TITLE, visibility = Visibility.PUBLIC)
        )
        QUIZ_SET_ID = quizSet.id!!

        // 학습 시작 최소 문제 수만큼 퀴즈 + 리비전을 만든다 (toSnapshot 이 latestRevisionId 를 요구함)
        repeat(QuizSet.MIN_STUDY_QUIZ_COUNT) { index ->
            val quiz = Quiz(
                sentence = "She {{}} up early every morning $index.",
                answers = listOf("gets"),
                orderIndex = index,
                translation = "그녀는 매일 아침 일찍 일어난다.",
            )
            quizSet.addQuiz(quiz)
            val saved = quizRepository.save(quiz)

            val revision = quizRevisionRepository.save(QuizRevision.of(saved))
            saved.updateLatestRevision(revision.id!!)
            quizRepository.save(saved)
        }
    }

    // @Transactional 이 없으므로 DB·Redis 데이터를 수동으로 삭제해야 함.
    @AfterEach
    fun refresh() {
        redisTemplate.delete(StudySessionRedisRepository.key(USER_ID, QUIZ_SET_ID))
        // deleteAll(배치 아님): 엔티티 단위로 지워야 오답 목록 조인 테이블 행도 함께 삭제된다
        studyHistoryRepository.deleteAll()
        quizRevisionRepository.deleteAllInBatch()
        quizRepository.deleteAllInBatch()
        quizSetRepository.deleteAllInBatch()
        userRepository.deleteAllInBatch()
        categoryRepository.deleteAllInBatch()
    }


    @Test
    fun `같은_퀴즈셋에_학습_시작을_동시에_요청해도_세션은_하나만_생성된다`() {

        // given
        val threadCount = 2
        val results = ConcurrentLinkedQueue<StudySessionStartResult>()
        val errors = ConcurrentLinkedQueue<Throwable>()

        // when
        runConcurrently(threadCount, errors) {
            results.add(studySessionService.start(USER_ID, QUIZ_SET_ID))
        }

        // then
        assertTrue(errors.isEmpty(), "요청 중 예외 발생: $errors")
        assertEquals(threadCount, results.size)

        // 새로 만든 요청은 정확히 하나
        assertEquals(1, results.count { it.created })

        // 모든 요청이 같은 세션을 받음 (덮어쓰기 없음)
        val sessionIds = results.map { it.session.sessionId }.distinct()
        assertEquals(1, sessionIds.size)

        // Redis 에 남은 세션도 응답과 같은 세션
        val stored = redisTemplate.opsForHash<String, String>()
            .get(StudySessionRedisRepository.key(USER_ID, QUIZ_SET_ID), "sessionId")
        assertEquals(sessionIds.single(), stored)
    }


    @Test
    fun `같은_세션의_완주를_동시에_요청해도_학습_기록은_한번만_반영된다`() {

        // given - 세션을 만들고 모든 문제의 결과를 채워 완주 가능한 상태로 만든다
        val session = studySessionService.start(USER_ID, QUIZ_SET_ID).session
        val sessionId = session.sessionId
        val quizIds = session.quizzes.map { it.quizId }

        val request = StudySessionResultsRequest(
            results = quizIds.mapIndexed { index, quizId ->
                // 첫 문제만 포기 → 오답 목록이 있는 상태로 완주
                QuizResult(quizId, if (index == 0) StudyResult.GAVE_UP else StudyResult.CORRECT)
            }
        )
        val progress = studySessionService.saveResults(USER_ID, QUIZ_SET_ID, sessionId, request)
        assertTrue(progress.completable, "완주 가능한 상태가 아님")

        val threadCount = 20
        val results = ConcurrentLinkedQueue<StudyHistoryResponse>()
        val errors = ConcurrentLinkedQueue<Throwable>()

        // when
        runConcurrently(threadCount, errors) {
            results.add(studyCompletionService.complete(USER_ID, QUIZ_SET_ID, sessionId))
        }

        // then
        // 모든 요청이 예외 없이 같은 결과를 받아야 한다 (중복 요청은 멱등 응답)
        assertTrue(errors.isEmpty(), "요청 중 예외 발생: $errors")
        assertEquals(threadCount, results.size)
        assertEquals(1, results.map { it.historyId }.distinct().size)
        assertTrue(results.all { it.completionCount == 1 }, "완주 횟수가 1이 아닌 응답 존재: ${results.map { it.completionCount }}")

        // DB 에는 (유저, 퀴즈셋)당 1행, 완주 1회만 반영
        assertEquals(1, studyHistoryRepository.count())
        val history = studyHistoryRepository.findByUserIdAndQuizSetId(USER_ID, QUIZ_SET_ID)!!
        assertEquals(1, history.completionCount)
        assertEquals(quizIds.size - 1, history.correctCount)

        // 완주한 세션은 Redis 에서 삭제
        assertFalse(redisTemplate.hasKey(StudySessionRedisRepository.key(USER_ID, QUIZ_SET_ID)))
    }


    /** ready → start → done 래치로 모든 스레드를 동시에 출발시킨다 */
    private fun runConcurrently(threadCount: Int, errors: MutableCollection<Throwable>, task: () -> Unit) {
        val executor = Executors.newFixedThreadPool(threadCount)
        val ready = CountDownLatch(threadCount)
        val start = CountDownLatch(1)
        val done = CountDownLatch(threadCount)

        repeat(threadCount) {
            executor.submit {
                try {
                    ready.countDown()
                    start.await()
                    task()
                } catch (e: Throwable) {
                    errors.add(e)
                } finally {
                    done.countDown()
                }
            }
        }

        ready.await()       // 모든 스레드가 준비될 때까지 대기
        start.countDown()   // 동시에 시작
        val finished = done.await(10, TimeUnit.SECONDS)
        executor.shutdown()

        assertTrue(finished, "제한 시간 내에 모든 요청이 끝나지 않음")
    }


    companion object {
        private const val CATEGORY_NAME = "토익"
        private const val TITLE = "토익 빈출 동사"
        private var USER_ID = 1L
        private var QUIZ_SET_ID = 1L
    }
}
