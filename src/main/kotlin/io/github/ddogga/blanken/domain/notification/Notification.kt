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
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant


@Entity
@Table(name = "notifications")
class Notification(

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "receiver_id",
        nullable = false,
        foreignKey = ForeignKey(name = "fk_notifications_receiver")
    )
    val receiver: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    val type: NotificationType,

    @Column(name = "message", nullable = false, length = 255)
    val message: String,

    @Column(name = "deep_link", nullable = false, length = 255)
    val deepLink: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", nullable = false, columnDefinition = "jsonb")
    val metadata: Map<String, Any?> = emptyMap(),

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long? = null,

    ) : BaseTimeEntity() {

    @Column(name = "is_read", nullable = false)
    var isRead: Boolean = false
        protected set

    @Column(name = "read_at")
    var readAt: Instant? = null
        protected set

    /**
     * 알림을 읽었을 때 한번만 바뀐다.
     */
    fun updateReadStatus(readAt: Instant = Instant.now()) {
        if (isRead) return
        this.isRead = true
        this.readAt = readAt
    }


}