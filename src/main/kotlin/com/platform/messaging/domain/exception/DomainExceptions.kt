package com.platform.messaging.domain.exception

sealed class DomainException(message: String, cause: Throwable? = null) :
    RuntimeException(message, cause)

class EntityNotFoundException(entityName: String, id: String) :
    DomainException("$entityName with id '$id' not found")

class DuplicateEntityException(entityName: String, field: String, value: String) :
    DomainException("$entityName with $field '$value' already exists")

class InvalidInstanceConfigException(message: String) :
    DomainException(message)

class InstanceNotActiveException(instanceId: String) :
    DomainException("Instance '$instanceId' is not active. Current status prevents message processing.")

class MessageSendException(instanceId: String, cause: Throwable) :
    DomainException("Failed to send message via instance '$instanceId': ${cause.message}", cause)

class UnauthorizedException(message: String = "Unauthorized") :
    DomainException(message)

class BusinessRuleViolationException(message: String) :
    DomainException(message)
