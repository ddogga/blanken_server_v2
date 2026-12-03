package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.dto.common.QuizSetCreatedNotification
import io.github.ddogga.blanken.dto.common.SseEventType
import io.github.ddogga.blanken.repository.SseEmitterRepository
import io.jsonwebtoken.io.IOException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Service
class NotificationService(
    private val sseEmitterRepository: SseEmitterRepository,
) {


    fun subscribe(userId: Long): SseEmitter {

        val emitter = SseEmitter(SSE_TIMEOUT_MILLIS)
        sseEmitterRepository.save(userId, emitter)

        // onCompletion: 이 연결이 어떤 이유로든(정상 종료, 타임아웃, 오류) 끝났을 때 실행할 콜백 함수 설정. 스프링이 호출한다.
        emitter.onCompletion { sseEmitterRepository.remove(userId, emitter) }

        // onTimeout: 이 연결이 타임아웃 시간에 도달했을 때의 콜백 설정
        emitter.onTimeout { emitter.complete() }

        // onError: 이 연결에서 오류가 났을 때(클라이언트가 끊은 상태에서 전송 등) 콜백 함수 설정.
        emitter.onError { sseEmitterRepository.remove(userId, emitter) }

        /**
         * 연결 직후 connect 반환.
         *  아직 컨트롤러가 emitter 를 반환하기 전이지만, SseEmitter 는 이 데이터를 버퍼에 담아 두었다가
         *  emitter가 반환되어 응답이 준비되면 내보낸다.
         */
        emitter.send(
            SseEmitter.event()
                .name(SseEventType.CONNECT.name)
                .data("connected")
        )

        return emitter
    }


    fun sendQuizSetCreated(receiverIds: List<Long>, notification: QuizSetCreatedNotification) {
        receiverIds.forEach { receiverId ->
            sseEmitterRepository.findAllByUserId(receiverId).forEach { emitter ->
                try{
                    emitter.send(
                        SseEmitter.event()
                            // name: SSE 이벤트 이름. 클라이언트는 이 이름으로 알림 종류를 구분한다.
                            .name(SseEventType.QUIZ_SET_CREATED.name)
                            // data: SSE 이벤트 내용. 스프링이 QuizSetCreatedNotification 을 JSON 으로 변환해 담는다.
                            .data(notification)
                    )
                } catch (ex: IOException) {
                    // 특정 사용자의 SSE 연결이 끊기면 send event시 에러가 발생
                    // 다른 사용자에게 장애가 전파 되지 않게 try - catch 구문으로 처리
                    sseEmitterRepository.remove(receiverId, emitter)
                }

            }
        }
    }


    companion object {
        /** SSE 연결 하나가 유지되는 최대 시간. 30분이 지나면 서버가 연결을 끊고, 클라이언트는 다시 구독해야 한다. */
        private const val SSE_TIMEOUT_MILLIS = 30L * 60 * 1000
    }

}