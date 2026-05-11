package com.example.direnvproclone.model

sealed class DirenvLoadResult {
    data class Success(
        val environment: Map<String, String>,
        val sourceLabel: String,
    ) : DirenvLoadResult()

    data class Failure(
        val message: String,
        val details: String? = null,
        val blocked: Boolean = false,
    ) : DirenvLoadResult()
}
