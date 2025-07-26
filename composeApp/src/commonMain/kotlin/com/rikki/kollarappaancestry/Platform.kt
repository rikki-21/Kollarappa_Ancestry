package com.rikki.kollarappaancestry

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform