package com.aeinae.dummyproductscoroutines

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.content.MediaType.Companion.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import com.aeinae.dummyproductscoroutines.data.Product
import com.aeinae.dummyproductscoroutines.database.ProductDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val productId = intent.getIntExtra("PRODUCT_ID", -1)

        val db = ProductDatabase.getInstance(this)
        lifecycleScope.launch(Dispatchers.IO) {
            val product = db.productDao().getAll().find { it.id == productId }
            withContext(Dispatchers.Main) {
                setContent {
                    product?.let { ProductDetailsScreen(it) }
                }
            }
        }
    }
}

@Composable
fun ProductDetailsScreen(product: Product) {
    Column(modifier = Modifier.padding(16.dp)) {
        AsyncImage(model = product.thumbnail, contentDescription = product.title,
            modifier = Modifier.fillMaxWidth().height(200.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(product.title, style = MaterialTheme.typography.titleLarge)
        Text("Brand: ${product.brand?:"Generic"}")
        Text("Category: ${product.category?:product.title}")
        Text("Price: $${product.price}")
        Text(product.description?:product.title)
    }
}