package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.domain.notification.NotificationType
import io.github.ddogga.blanken.dto.common.NotificationEvent
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener


@Component
class NotificationEventListener(
    private val followService: FollowService,
    private val notificationSseService: NotificationSseService,
    private val notificationService: NotificationService
) {


    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handle(event: NotificationEvent) {

        val receiverIds = findReceivers(event)

        if (receiverIds.isEmpty()) return

        // 알림 저장
        val notifications = notificationService.saveNotifications(receiverIds, event)

        // 알림 전송 (트랜잭션 밖에서 실행)
        notificationSseService.sendNotification(notifications)
    }


    fun findReceivers(event: NotificationEvent): List<Long> {

        if (event.type == NotificationType.QUIZ_SET_CREATED) {
            return followService.getQuizSetCreatedReceiverIds(event.metadata["ownerId"] as Long)
        }

        return emptyList()
    }

}