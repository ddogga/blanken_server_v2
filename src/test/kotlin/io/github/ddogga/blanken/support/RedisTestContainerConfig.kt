package io.github.ddogga.blanken.support

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.containers.GenericContainer
import org.testcontainers.utility.DockerImageName


/**
 * Lua 스크립트의 원자성은 실제 Redis 에서만 검증할 수 있으므로 컨테이너를 띄운다.
 *
 * Redis 전용 Testcontainers 모듈 없이 GenericContainer 를 쓴다.
 * `@ServiceConnection(name = "redis")` 로 이름을 주면 부트가 Redis 컨테이너로 인식해
 * `spring.data.redis.host/port` 를 자동으로 연결한다.
 */
@TestConfiguration(proxyBeanMethods = false)
class RedisTestContainerConfig {

    @Bean
    @ServiceConnection(name = "redis")
    fun redisContainer(): GenericContainer<*> = CONTAINER

    companion object {
        private const val IMAGE = "redis:7-alpine"
        private const val REDIS_PORT = 6379

        private val CONTAINER: GenericContainer<*> = GenericContainer(DockerImageName.parse(IMAGE))
            .withExposedPorts(REDIS_PORT)
            .apply { start() }
    }
}
