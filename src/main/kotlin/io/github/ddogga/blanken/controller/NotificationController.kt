package io.github.ddogga.blanken.controller

import io.github.ddogga.blanken.dto.auth.AuthUser
import io.github.ddogga.blanken.service.NotificationSseService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter

@Tag(name = "Notification", description = "알림 API")
@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationSseService: NotificationSseService,
) {


    /**
     * produces = text/event-stream: 이 API 의 응답 형식이 SSE 라는 것을 선언한다.
     * 클라이언트가 Accept: text/event-stream 으로 요청하면 이 메서드와 매칭된다.
     */
    @Operation(summary = "알림 구독", description = "알림을 받기 위한 SSE 연결을 연다.")
    @GetMapping("/subscribe", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun subscribe(@AuthenticationPrincipal authUser: AuthUser): SseEmitter =
        notificationSseService.subscribe(authUser.userId)

}