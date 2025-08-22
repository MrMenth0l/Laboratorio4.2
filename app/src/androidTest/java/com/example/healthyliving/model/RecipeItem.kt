package com.example.healthyliving.model

data class RecipeItem(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val imageUrl: String
)