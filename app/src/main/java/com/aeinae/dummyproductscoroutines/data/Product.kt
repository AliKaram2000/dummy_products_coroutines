package com.aeinae.dummyproductscoroutines.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String?,
    val price: Double,
    val brand: String?,
    val category: String?,
    val thumbnail: String
)

