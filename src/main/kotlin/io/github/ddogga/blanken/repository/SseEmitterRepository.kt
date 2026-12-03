package io.github.ddogga.blanken.repository

import org.springframework.stereotype.Repository
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList


/**
 * 유저 별로 할당됭 SseEmitter를 메모리에 보관하는 저장소.
 *
 * 한 유저가 여러 연결을 가질 수 있도록 허용. "유저ID -> SseEmitter 목록" 구조
 * 앱, 웹 동시 접속 고려
 *
 */

@Repository
class SseEmitterRepository {


    /**
     * 키 : 유저 id 값 : SSE 연결 목록
     * ConcurrentHashMap 을 쓰는 이유: 구독 요청을 처리하는 요청 스레드는 연결을 추가하고,
     *      * 알림을 보내는 스레드풀 스레드는 연결을 조회하므로, 여러 스레드가 이 맵에 동시에 접근한다.
     *
     * CopyOnWriteArrayList 를 쓰는 이유: 알림 스레드가 목록을 순회하는 동안 다른 스레드가 연결을 추가·삭제해도
     * ConcurrentModificationException 이 나지 않는다.
     */
    private val emitters = ConcurrentHashMap<Long, CopyOnWriteArrayList<SseEmitter>>()

    fun save(userId: Long, emitter: SseEmitter) {
        emitters.computeIfAbsent(userId) { CopyOnWriteArrayList() }.add(emitter)
    }

    fun findAllByUserId(userId: Long): List<SseEmitter> =
        emitters[userId] ?: emptyList()

    fun remove(userId: Long, emitter: SseEmitter) {
        emitters.computeIfPresent(userId) { _, userEmitters ->
            userEmitters.remove(emitter)
            userEmitters.ifEmpty { null }
        }
    }

}