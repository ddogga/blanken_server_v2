package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.dto.common.QuizSetCreatedNotification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class NotificationService {

    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * TODO: SSE 단계에서 각 유저의 SseEmitter 로 전송하도록 교체
     */
    fun sendQuizSetCreated(receiverIds: List<Long>, notification: QuizSetCreatedNotification) {
        log.info("퀴즈셋 생성 알림 전송 대상 {}명: quizSetId={}, receiverIds={}",
            receiverIds.size, notification.quizSetId, receiverIds)
    }
}