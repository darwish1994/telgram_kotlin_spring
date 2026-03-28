package com.platform.messaging.domain.model.enums

enum class MessageDirection {
    INBOUND,   // Received from external platform (Telegram → our system)
    OUTBOUND   // Sent by our system (our system → Telegram)
}
