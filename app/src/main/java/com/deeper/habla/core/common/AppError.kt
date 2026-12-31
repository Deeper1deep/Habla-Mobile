package com.deeper.habla.core.common

sealed interface AppError {
    data object Storage : AppError
    data object ContentMissing : AppError
    data class Unknown(val cause: Throwable) : AppError
}

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}
