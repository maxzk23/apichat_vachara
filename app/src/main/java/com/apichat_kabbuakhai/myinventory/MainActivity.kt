package com.apichat_kabbuakhai.myinventory

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.apichat_kabbuakhai.myinventory.adapter.ProductAdapter
import com.apichat_kabbuakhai.myinventory.db.DatabaseHelper
import com.apichat_kabbuakhai.myinventory.model.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var productAdapter: ProductAdapter
    private lateinit var databaseHelper: DatabaseHelper
    private var productList: List<Product> = ArrayList()
    private lateinit var layoutEmptyState: android.view.View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        databaseHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initial empty adapter, will be updated in onResume
        productAdapter = ProductAdapter(productList,
            onEditClick = { product ->
                val intent = Intent(this, AddEditProductActivity::class.java)
                intent.putExtra("product_id", product.id)
                startActivity(intent)
            },
            onDeleteClick = { product ->
                showDeleteConfirmationDialog(product)
            }
        )
        recyclerView.adapter = productAdapter

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEditProductActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {
        productList = databaseHelper.getAllProducts()
        productAdapter.updateList(productList)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (productList.isEmpty()) {
            recyclerView.visibility = android.view.View.GONE
            layoutEmptyState.visibility = android.view.View.VISIBLE
        } else {
            recyclerView.visibility = android.view.View.VISIBLE
            layoutEmptyState.visibility = android.view.View.GONE
        }
    }

    private fun showDeleteConfirmationDialog(product: Product) {
        com.apichat_kabbuakhai.myinventory.utils.CustomDialogUtils.showConfirmationDialog(
            this,
            "Delete Product",
            "Are you sure you want to delete ${product.name}?"
        ) {
            databaseHelper.deleteProduct(product)
            loadProducts()
            com.apichat_kabbuakhai.myinventory.utils.CustomDialogUtils.showSuccessDialog(
                this,
                "Deleted",
                "${product.name} has been removed."
            )
        }
    }
}