package com.reflectionplatform.domain

/** States shared by the client and backend contract; no Android dependency is allowed here. */
enum class SessionState {
    IN_PROGRESS,
    SUBMITTED,
    ANALYZING,
    COMPLETE,
    WITHHELD,
    FAILED,
}
