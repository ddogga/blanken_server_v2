package io.github.ddogga.blanken.dto.common

import io.github.ddogga.blanken.event.QuizSetCreatedEvent

data class QuizSetCreatedNotification(
    val quizSetId: Long,
    val ownerId: Long,
    val ownerNickname: String?,
    val title: String,
) {
    companion object {
        /** 서버 내부에서 사용하는 이벤트객체와 클라이언트에 나가는 DTO를 분리*/
        fun from(event: QuizSetCreatedEvent) = QuizSetCreatedNotification(
            quizSetId = event.quizSetId,
            ownerId = event.ownerId,
            ownerNickname = event.ownerNickname,
            title = event.title,
        )
    }
}