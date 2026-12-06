package io.github.ddogga.blanken.domain.notification

import io.github.ddogga.blanken.domain.BaseTimeEntity
import io.github.ddogga.blanken.domain.user.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant


@Entity
@Table(name = "notifications")
class Notification(

    /** 알림을 받는 유저 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "receiver_id",
        nullable = false,
        foreignKey = ForeignKey(name = "fk_notifications_receiver")
    )
    val receiver: User,

    /** 알림 유형 — 서버가 무슨 일이 있어서 이 알림을 만들었는지 */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    val type: NotificationType,

    /** 서버가 만들어 저장한 알림 문구. 모든 클라이언트가 이 문구를 그대로 보여 준다 */
    @Column(name = "message", nullable = false, length = 255)
    val message: String,

    /** 알림이 가리키는 대상의 종류. 이동할 대상이 없는 알림(공지 등)이면 null */
    @Column(name = "target_type", length = 50)
    val targetType: String? = null,

    /** 알림이 가리키는 대상의 id. 어떤 테이블의 id 인지는 targetType 이 정한다. targetType 이 null 이면 이 값도 null */
    @Column(name = "target_id")
    val targetId: Long? = null,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    ) : BaseTimeEntity() {

    /** 수신자가 이 알림을 읽었는지. markAsRead() 로만 바뀐다 */
    @Column(name = "is_read", nullable = false)
    var isRead: Boolean = false
        protected set

    /** 수신자가 이 알림을 처음 읽은 시각. 읽지 않았으면 null. markAsRead() 로만 바뀐다 */
    @Column(name = "read_at")
    var readAt: Instant? = null
        protected set

    init {
        // targetType 과 targetId 는 둘 다 있거나 둘 다 없어야 한다.
        // 하나만 있으면 클라이언트가 "무엇을 열지"나 "몇 번을 열지" 중 하나를 알 수 없다.
        require((targetType == null) == (targetId == null)) {
            "targetType 과 targetId 는 함께 지정하거나 함께 비워야 합니다. (targetType=$targetType, targetId=$targetId)"
        }
    }

    /**
     * 이 알림을 읽음 상태로 바꾼다. isRead 와 readAt 을 항상 함께 바꿔, 두 값이 어긋난 상태가 생기지 않게 한다.
     * 이미 읽은 알림이면 아무것도 바꾸지 않는다 — 처음 읽은 시각을 유지하고, 같은 요청이 두 번 와도 결과가 같다(멱등).
     */
    fun markAsRead(readAt: Instant = Instant.now()) {
        if (isRead) return
        this.isRead = true
        this.readAt = readAt
    }
}