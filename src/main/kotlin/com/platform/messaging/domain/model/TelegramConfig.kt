package com.platform.messaging.domain.model

/**
 * MTProto credentials for a Telegram instance.
 *
 * Obtain api_id and api_hash from https://my.telegram.org/apps
 * The phoneNumber identifies the user account (or leave blank for bot-only mode).
 * The session string is the serialized MTProto session (TDLib / Pyrogram / telethon format).
 */
data class TelegramConfig(
    val apiId: Int,
    val apiHash: String,
    val phoneNumber: String? = null,   // null → bot-only mode
    val botToken: String? = null,      // null → user account mode
    val sessionString: String? = null, // Base64-encoded MTProto session
    val datacenter: Int = 2,           // Default DC (2 = Europe)
    val useTestDc: Boolean = false
) {
    init {
        require(phoneNumber != null || botToken != null) {
            "Either phoneNumber (user account) or botToken (bot) must be provided"
        }
    }

    fun isBotMode(): Boolean = botToken != null && phoneNumber == null
}
