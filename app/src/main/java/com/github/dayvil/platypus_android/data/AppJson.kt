package com.github.dayvil.platypus_android.data

import kotlinx.serialization.json.Json

/** Shared JSON configuration for models annotated with @Serializable. */
val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
