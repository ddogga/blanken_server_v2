package io.github.ddogga.blanken.dto.common

import io.github.ddogga.blanken.domain.notification.Notification
import io.github.ddogga.blanken.domain.notification.NotificationType
import io.github.ddogga.blanken.domain.user.User
import io.github.ddogga.blanken.event.QuizSetCreatedEvent
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant



@Schema(description = "알림 정보")
data class NotificationResponse(

    @field:Schema(description = "알림 ID. 클라이언트는 이 값으로 읽음 처리를 요청한다", example = "1")
    val id: Long,

    @field:Schema(description = "알림을 받는 유저 ID", example = "1")
    val receiverId: Long,

    @field:Schema(description = "알림 유형", example = "QUIZ_SET_CREATED")
    val type: NotificationType,

    @field:Schema(description = "알림 문구", example = "blanken님이 새 퀴즈셋 '토익 빈출 동사'를 만들었어요.")
    val message: String,

    @field:Schema(description = "알림을 눌렀을 때 이동할 클라이언트 경로", example = "/quiz-sets/12")
    val deepLink: String,

    @field:Schema(
        description = "알림 유형별 부가 정보. 키 구성은 notification type 에 따라 다르다",
    )
    val metadata: Map<String, Any?>,

    @field:Schema(description = "수신자가 이 알림을 읽었는지", example = "false")
    val isRead: Boolean,

    @field:Schema(description = "수신자가 이 알림을 처음 읽은 시각. 읽지 않았으면 null")
    val readAt: Instant?,

    @field:Schema(description = "알림이 만들어진 시각")
    val createdAt: Instant,
) {
    companion object {

        fun from(notification: Notification): NotificationResponse = NotificationResponse(
            id = requireNotNull(notification.id) { "저장되지 않은 Notification 은 응답으로 변환할 수 없습니다." },
            receiverId = requireNotNull(notification.receiver.id) { "저장되지 않은 User 는 수신자로 변환할 수 없습니다." },
            type = notification.type,
            message = notification.message,
            deepLink = notification.deepLink,
            metadata = notification.metadata,
            isRead = notification.isRead,
            readAt = notification.readAt,
            createdAt = notification.createdAt,
        )
    }
}


data class NotificationEvent (
    val type: NotificationType,
    val message: String,
    val deepLink: String,
    val metadata: Map<String, Any?>,
) {
    companion object {
        fun from(
            type: NotificationType,
            message: String,
            deepLink: String,
            metadata: Map<String, Any?>,
        ): NotificationEvent = NotificationEvent(
            type = type,
            message = message,
            deepLink = deepLink,
            metadata = metadata
        )
    }
}

