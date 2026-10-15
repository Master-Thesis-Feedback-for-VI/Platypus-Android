package com.github.dayvil.platypus_android.data

import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Test

class AppJsonTest {
    @Test
    fun welcomeMessageRoundTrips() {
        val message = WelcomeMessage(name = "Platypus")
        val encoded = AppJson.encodeToString(message)

        assertEquals("""{"name":"Platypus"}""", encoded)
        assertEquals(message, AppJson.decodeFromString<WelcomeMessage>(encoded))
    }

    @Test
    fun unknownFieldsAreIgnored() {
        val decoded = AppJson.decodeFromString<WelcomeMessage>(
            """{"name":"Platypus","futureField":true}""",
        )
        assertEquals(WelcomeMessage("Platypus"), decoded)
    }

    @Test
    fun missingFieldsUseDefaults() {
        assertEquals(WelcomeMessage(), AppJson.decodeFromString<WelcomeMessage>("{}"))
        assertEquals("""{"name":"Platypus"}""", AppJson.encodeToString(WelcomeMessage()))
    }
}
