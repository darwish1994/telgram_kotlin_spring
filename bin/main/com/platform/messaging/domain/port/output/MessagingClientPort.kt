package com.platform.messaging.domain.port.output

import com.platform.messaging.domain.model.Instance
import com.platform.messaging.domain.model.Message

/**
 * Driven port — abstraction over the actual messaging provider (Telegram MTProto, etc.).
 * Implementations live in infrastructure and are selected at runtime based on Instance.type.
 */
interface MessagingClientPort {
    /**
     * Send a message via the provider.
     * @return provider-assigned message ID
     */
    fun sendMessage(instance: Instance, message: Message): String

    /** Connect / authenticate the instance. May involve OTP for user accounts. */
    fun connect(instance: Instance): ConnectResult

    /** Gracefully disconnect the instance. */
    fun disconnect(instance: Instance)

    /** Start listening for updates from the provider. Non-blocking — returns immediately. */
    fun startUpdateListener(instance: Instance, handler: (Message) -> Unit)

    /** Stop the update listener for the instance. */
    fun stopUpdateListener(instanceId: String)
}

sealed class ConnectResult {
    data class Success(val sessionString: String?) : ConnectResult()
    data class NeedsPhoneCode(val phoneCodeHash: String) : ConnectResult()
    data class NeedsPassword(val hint: String?) : ConnectResult()
    data class Failure(val reason: String, val cause: Throwable? = null) : ConnectResult()
}
