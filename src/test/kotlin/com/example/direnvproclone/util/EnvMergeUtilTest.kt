package com.example.direnvproclone.util

import kotlin.test.Test
import kotlin.test.assertEquals

class EnvMergeUtilTest {
    @Test
    fun keepsUserOverridesAndRefreshesImportedValues() {
        val existing = mapOf(
            "A" to "old-imported",
            "B" to "user-value",
            "D" to "manual-only",
        )
        val previousImported = mapOf(
            "A" to "old-imported",
            "B" to "old-imported-b",
        )
        val imported = mapOf(
            "A" to "new-imported",
            "B" to "new-imported-b",
            "C" to "fresh-imported",
        )

        assertEquals(
            mapOf(
                "A" to "new-imported",
                "B" to "user-value",
                "C" to "fresh-imported",
                "D" to "manual-only",
            ),
            EnvMergeUtil.merge(existing, previousImported, imported),
        )
    }
}
