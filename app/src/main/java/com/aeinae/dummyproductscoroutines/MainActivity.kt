package com.aeinae.dummyproductscoroutines

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.net.ConnectivityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.aeinae.dummyproductscoroutines.data.Product
import com.aeinae.dummyproductscoroutines.database.ProductDatabase
import com.aeinae.dummyproductscoroutines.repository.ProductRepository
import com.aeinae.dummyproductscoroutines.network.ProductApi

class MainActivity : ComponentActivity() {
    private lateinit var repository: ProductRepository

    @SuppressLint("CoroutineCreationDuringComposition", "MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(ProductApi::class.java)

        val db = ProductDatabase.getInstance(this)
        repository = ProductRepository(api, db.productDao())

        setContent {
            var products by remember { mutableStateOf(listOf<Product>()) }

            lifecycleScope.launch(Dispatchers.IO) {
                val connected = isNetworkAvailable()
                val list = repository.getProducts(connected)
                withContext(Dispatchers.Main) {
                    products = list
                }
            }

            ProductsScreen(products) { selected ->
                startActivity(Intent(this, DetailsActivity::class.java).apply {
                    putExtra("PRODUCT_ID", selected.id)
                })
            }
        }
    }

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo?.isConnected == true
    }
}

@Composable
fun ProductsScreen(products: List<Product>, onSelect: (Product) -> Unit) {
    LazyColumn {
        items(products) { product ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(product) }
                    .padding(8.dp)
            ) {
                AsyncImage(
                    model = product.thumbnail,
                    contentDescription = product.title,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(product.title, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}