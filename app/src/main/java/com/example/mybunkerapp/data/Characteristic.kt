package com.example.mybunkerapp.data

data class Characteristic(
    val id: Int,
    val title: String,
    val value: String,
    val category: Category,
    var isRevealed: Boolean = false
)

enum class Category {
    BIO,          // Биология
    PROFESSION,   // Профессия
    HEALTH,       // Здоровье
    PSYCHOLOGY,   // Психология
    SOCIAL,       // Социальное
    BAGGAGE       // Багаж
}