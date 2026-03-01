package com.aeinae.dummyproductscoroutines.repository

import com.aeinae.dummyproductscoroutines.data.Product
import com.aeinae.dummyproductscoroutines.database.ProductDao
import com.aeinae.dummyproductscoroutines.network.ProductApi

class ProductRepository(private val api: ProductApi, private val dao: ProductDao) {

    suspend fun getProducts(connected: Boolean): List<Product> {
        return if (connected) {
            val response = api.getProducts()
            if (response.isSuccessful) {
                val products = response.body()?.products ?: emptyList()
                dao.insertAll(products)
                products
            } else {
                dao.getAll()
            }
        } else {
            dao.getAll()
        }
    }
}