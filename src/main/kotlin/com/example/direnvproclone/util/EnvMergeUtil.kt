package com.example.direnvproclone.util

object EnvMergeUtil {
    fun merge(
        existing: Map<String, String>,
        previousImported: Map<String, String>,
        imported: Map<String, String>,
    ): Map<String, String> {
        val merged = LinkedHashMap<String, String>(imported.size + existing.size)
        merged.putAll(imported)

        for ((key, value) in existing) {
            if (previousImported[key] != value) {
                merged[key] = value
            }
        }

        return merged
    }
}
