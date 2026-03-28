package com.platform.messaging.infrastructure.messaging.telegram

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages Telegram session strings on disk.
 *
 * Session strings are Base64-encoded serialized MTProto sessions
 * (compatible with Pyrogram/TDLib session format).
 *
 * In production, replace disk storage with encrypted MongoDB/Vault storage.
 */
@Component
class TelegramSessionManager(
    @Value("\${messaging.telegram.session-storage-path}") private val sessionPath: String
) {

    private val log = LoggerFactory.getLogger(TelegramSessionManager::class.java)

    /** In-memory cache to avoid disk reads on every message */
    private val sessionCache = ConcurrentHashMap<String, String>()

    fun saveSession(instanceId: String, sessionString: String) {
        sessionCache[instanceId] = sessionString
        runCatching {
            val dir = Path.of(sessionPath)
            if (!Files.exists(dir)) Files.createDirectories(dir)
            Files.writeString(dir.resolve("$instanceId.session"), sessionString)
        }.onFailure {
            log.warn("Could not persist session for instance {} to disk: {}", instanceId, it.message)
        }
        log.debug("Session saved for instance {}", instanceId)
    }

    fun loadSession(instanceId: String): String? {
        sessionCache[instanceId]?.let { return it }
        return runCatching {
            val path = Path.of(sessionPath, "$instanceId.session")
            if (Files.exists(path)) Files.readString(path).also { sessionCache[instanceId] = it }
            else null
        }.getOrNull()
    }

    fun deleteSession(instanceId: String) {
        sessionCache.remove(instanceId)
        runCatching {
            Files.deleteIfExists(Path.of(sessionPath, "$instanceId.session"))
        }
        log.debug("Session deleted for instance {}", instanceId)
    }
}
