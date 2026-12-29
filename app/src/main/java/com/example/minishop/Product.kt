package com.example.minishop.model

data class Product(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val thumbnail: String = ""
)