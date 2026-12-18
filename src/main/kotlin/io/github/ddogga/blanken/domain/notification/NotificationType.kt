package io.github.ddogga.blanken.domain.notification

enum class NotificationType {

    // 팔로우한 유저가 퀴즈셋을 생성 했을 때 발생
    QUIZ_SET_CREATED,

    // 퀴즈셋을 다른 유저가 좋아요를 눌렀을 때 알림
    LIKE_CREATED,
}