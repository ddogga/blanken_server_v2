package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.domain.notification.NotificationType
import io.github.ddogga.blanken.dto.common.NotificationEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component


@Component
class NotificationEventPublisher(
    private val eventPublisher: ApplicationEventPublisher,
    ) {

    fun publishQuizSetCreatedEvent(
        quizSetId : Long,
        quizSetTitle : String,
        ownerNickName : String,
        ownerId : Long,
    ) {

        val metadata = mutableMapOf<String, Any?>()
        metadata["quizSetId"] = quizSetId
        metadata["quizSetTitle"] = quizSetTitle
        metadata["ownerNickName"] = ownerNickName
        metadata["ownerId"] = ownerId

        val event = NotificationEvent.from(
            type = NotificationType.QUIZ_SET_CREATED,
            message = "팔로우한 유저가 퀴즈셋을 생성했습니다.",
            deepLink = "/quiz-sets",
            metadata = metadata,
        )

        eventPublisher.publishEvent(event)
    }

}