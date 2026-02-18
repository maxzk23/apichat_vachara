package com.apichat_kabbuakhai.myinventory

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.apichat_kabbuakhai.myinventory.db.DatabaseHelper
import com.apichat_kabbuakhai.myinventory.model.Product
import com.apichat_kabbuakhai.myinventory.utils.CustomDialogUtils

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var editTextName: EditText
    private lateinit var editTextPrice: EditText
    private lateinit var editTextQuantity: EditText
    private lateinit var btnSave: Button
    private lateinit var databaseHelper: DatabaseHelper
    private var productId: Int = -1 // -1 means adding new product

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_product)

        databaseHelper = DatabaseHelper(this)

        editTextName = findViewById(R.id.editTextName)
        editTextPrice = findViewById(R.id.editTextPrice)
        editTextQuantity = findViewById(R.id.editTextQuantity)
        btnSave = findViewById(R.id.btnSave)

        if (intent.hasExtra("product_id")) {
            productId = intent.getIntExtra("product_id", -1)
            if (productId != -1) {
                loadProductData(productId)
            }
        }

        btnSave.setOnClickListener {
            saveProduct()
        }
    }

    private fun loadProductData(id: Int) {
        val product = databaseHelper.getProduct(id)
        if (product != null) {
            editTextName.setText(product.name)
            editTextPrice.setText(product.price.toString())
            editTextQuantity.setText(product.quantity.toString())
        }
    }

    private fun saveProduct() {
        val name = editTextName.text.toString().trim()
        val priceStr = editTextPrice.text.toString().trim()
        val quantityStr = editTextQuantity.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull()
        val quantity = quantityStr.toIntOrNull()

        if (price == null || quantity == null) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show()
            return
        }

        if (productId == -1) {
            // Add new product
            val newProduct = Product(name = name, price = price, quantity = quantity)
            val result = databaseHelper.addProduct(newProduct)
            if (result > -1) {
                com.apichat_kabbuakhai.myinventory.utils.CustomDialogUtils.showSuccessDialog(this, "Success!", "Product added successfully.") {
                    finish()
                }
            } else {
                Toast.makeText(this, "Error Adding Product", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Update existing product
            val updatedProduct = Product(id = productId, name = name, price = price, quantity = quantity)
            val result = databaseHelper.updateProduct(updatedProduct)
            if (result > 0) {
              com.apichat_kabbuakhai.myinventory.utils.CustomDialogUtils.showSuccessDialog(this, "Updated!", "Product details updated.") {
                    finish()
                }
            } else {
                Toast.makeText(this, "Error Updating Product", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
