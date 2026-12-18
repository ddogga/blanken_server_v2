package io.github.ddogga.blanken.dto.common

import io.github.ddogga.blanken.domain.notification.Notification
import io.github.ddogga.blanken.domain.notification.NotificationType
import io.github.ddogga.blanken.domain.user.User
import io.github.ddogga.blanken.event.QuizSetCreatedEvent
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant


data class NotificationCreateRequest(

    /** 알림을 받는 유저의 id */
    val receiverId: Long,

    /** 알림 유형 — 서버가 무슨 일이 있어서 이 알림을 만들었는지 */
    val type: NotificationType,

    /** 클라이언트에 그대로 보여 줄 알림 문구 */
    val message: String,

    /** 알림이 가리키는 대상의 종류 (예: QUIZ_SET). 이동할 대상이 없는 알림이면 null */
    val targetType: String? = null,

    /** 알림이 가리키는 대상의 id. targetType 이 null 이면 이 값도 null */
    val targetId: Long? = null,
) {

    fun toEntity(receiver: User): Notification = Notification(
        receiver = receiver,
        type = type,
        message = message
    )

}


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

    @field:Schema(description = "알림을 눌렀을 때 이동할 대상의 종류. 이동할 대상이 없으면 null", example = "QUIZ_SET")
    val targetType: String?,

    @field:Schema(description = "알림을 눌렀을 때 이동할 대상의 ID. 이동할 대상이 없으면 null", example = "12")
    val targetId: Long?,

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
            targetType = notification.targetType,
            targetId = notification.targetId,
            isRead = notification.isRead,
            readAt = notification.readAt,
            createdAt = notification.createdAt,
        )
    }
}

data class NotificationEvent(
    val receiverId: Long,
    val type: NotificationType,
    val message: String,

) {
    companion object {
        /** 서버 내부에서 사용하는 이벤트객체와 클라이언트에 나가는 DTO를 분리*/
        fun from(event: QuizSetCreatedEvent) = NotificationEvent(
            receiverId = event.quizSetId,
            ownerId = event.ownerId,
            ownerNickname = event.ownerNickname,
            title = event.title,
        )
    }
}