package io.github.ddogga.blanken.dto.common

/**
 * 서버가 SSE 연결로 보내는 이벤트의 종류.
 */
enum class SseEventType(
    val eventName: String,
) {

    /** 클라이언트가 구독한 직후 서버가 보내는 이벤트. 클라이언트는 이 이벤트로 연결이 성립했음을 확인한다. */
    CONNECT("connect"),

    /** 클라이언트 유저가 팔로우한 유저가 공개 퀴즈셋을 만들었을 때 서버가 보내는 이벤트. data 는 QuizSetCreatedNotification. */
    QUIZ_SET_CREATED("quiz-set-created"),
}