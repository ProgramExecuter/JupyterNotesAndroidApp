package com.amitsinghrana.dsarevisionnotes.domain.util

sealed interface AppResult<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : AppResult<T>
    data class Error(val message: String) : AppResult<Nothing>
}
