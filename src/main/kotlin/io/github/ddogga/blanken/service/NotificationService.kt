package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.domain.notification.Notification
import io.github.ddogga.blanken.dto.common.NotificationCreateRequest
import io.github.ddogga.blanken.dto.common.NotificationResponse
import io.github.ddogga.blanken.event.QuizSetCreatedEvent
import io.github.ddogga.blanken.repository.NotificationRepository
import io.github.ddogga.blanken.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
@Transactional(readOnly = true)
class NotificationService (
    private val notificationRepository: NotificationRepository,
) {


    @Transactional
    fun createNotifications(receiverIds:List<Long>, event : QuizSetCreatedEvent): List<NotificationResponse> {







    }


}