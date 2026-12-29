package com.example.minishop.model

class Product (
    val id: Int,
    val title: String,
    val price: Double,
    val thumbnail: String = "",
    val description: String = "",
    val category: String = ""
    )