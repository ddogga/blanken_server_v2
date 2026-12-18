package io.github.ddogga.blanken.event

import io.github.ddogga.blanken.dto.common.NotificationCreateRequest
import io.github.ddogga.blanken.dto.common.QuizSetCreatedNotification
import io.github.ddogga.blanken.service.FollowService
import io.github.ddogga.blanken.service.NotificationService
import io.github.ddogga.blanken.service.NotificationSseService
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class QuizSetCreatedEventListener(
    private val followService: FollowService,
    private val notificationSseService: NotificationSseService,
    private val notificationService: NotificationService
) {


    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handle(event: QuizSetCreatedEvent) {
        val receiverIds = followService.getQuizSetCreatedReceiverIds(event.ownerId)

        if (receiverIds.isEmpty()) return

        // 알림 저장
        notificationService.createNotifications(receiverIds, event)


        // 알림 전송 (트랜잭션 밖에서 실행)
        notificationSseService.sendQuizSetCreated(receiverIds, QuizSetCreatedNotification.from(event))
    }

}