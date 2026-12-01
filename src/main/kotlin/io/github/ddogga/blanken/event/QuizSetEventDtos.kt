package io.github.ddogga.blanken.event

import io.github.ddogga.blanken.domain.quiz.QuizSet
import io.swagger.v3.oas.annotations.media.Schema


@Schema(description = "퀴즈셋 생성 이벤트")
data class QuizSetCreatedEvent(
    val quizSetId: Long,
    val ownerId: Long,
    val ownerNickname: String?,
    val title: String,
) {
    companion object {
        fun from(quizSet: QuizSet): QuizSetCreatedEvent = QuizSetCreatedEvent(
            quizSetId = requireNotNull(quizSet.id) { "저장되지 않은 QuizSet 으로 이벤트를 만들 수 없습니다." },
            ownerId = requireNotNull(quizSet.owner.id) { "저장되지 않은 User 로 이벤트를 만들 수 없습니다." },
            ownerNickname = quizSet.owner.nickname,
            title = quizSet.title,
        )
    }
}