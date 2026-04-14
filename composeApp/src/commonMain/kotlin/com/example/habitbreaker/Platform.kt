package com.example.habitbreaker

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform