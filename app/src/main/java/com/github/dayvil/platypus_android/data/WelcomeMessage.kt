package com.github.dayvil.platypus_android.data

import kotlinx.serialization.Serializable

@Serializable
data class WelcomeMessage(val name: String = "Platypus")
