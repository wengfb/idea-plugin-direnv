package com.example.direnvproclone.util

import kotlin.test.Test
import kotlin.test.assertEquals

class DirenvJsonParserTest {
    @Test
    fun parsesStringEnvironmentMap() {
        val raw = """
            {
              "FOO": "bar",
              "PORT": "8080",
              "EMPTY": ""
            }
        """.trimIndent()

        assertEquals(
            mapOf(
                "FOO" to "bar",
                "PORT" to "8080",
                "EMPTY" to "",
            ),
            DirenvJsonParser.parseEnvironment(raw),
        )
    }
}
