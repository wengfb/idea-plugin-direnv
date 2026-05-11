package com.example.direnvproclone.util

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object DirenvJsonParser {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun parseEnvironment(output: String): Map<String, String> {
        val jsonObject = json.parseToJsonElement(output).jsonObject
        return LinkedHashMap<String, String>(jsonObject.size).apply {
            for ((key, value) in jsonObject) {
                put(key, value.jsonPrimitive.content)
            }
        }
    }
}
