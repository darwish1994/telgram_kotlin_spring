package com.platform.messaging.domain.model.enums

enum class MessageStatus {
    PENDING,      // Created, not yet queued
    QUEUED,       // Pushed to RabbitMQ
    SENDING,      // Worker picked up, sending in progress
    SENT,         // Acknowledged by messaging provider
    DELIVERED,    // Delivered to recipient
    READ,         // Read by recipient (where supported)
    FAILED,       // Permanent failure after retries
    CANCELLED     // Cancelled before processing
}
