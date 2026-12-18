package io.github.ddogga.blanken.service

import io.github.ddogga.blanken.domain.notification.Notification
import io.github.ddogga.blanken.dto.common.NotificationEvent
import io.github.ddogga.blanken.dto.common.NotificationResponse
import io.github.ddogga.blanken.repository.NotificationRepository
import io.github.ddogga.blanken.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
@Transactional(readOnly = true)
class NotificationService (
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository,
) {


    @Transactional
    fun saveNotifications(receiverIds: List<Long>, event: NotificationEvent): List<NotificationResponse> {

        val notifications = receiverIds.map { receiverId ->
            Notification(
                receiver = userRepository.findById(receiverId).get(),
                type = event.type,
                message = event.message,
                deepLink = event.deepLink,
                metadata = event.metadata,
            )
        }

        return notificationRepository.saveAll(notifications)
            .map(NotificationResponse::from)
    }



}