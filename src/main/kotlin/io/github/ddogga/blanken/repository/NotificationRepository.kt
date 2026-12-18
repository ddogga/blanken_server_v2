package io.github.ddogga.blanken.repository

import io.github.ddogga.blanken.domain.notification.Notification
import org.springframework.data.jpa.repository.JpaRepository

interface NotificationRepository : JpaRepository<Notification, Long> {

}