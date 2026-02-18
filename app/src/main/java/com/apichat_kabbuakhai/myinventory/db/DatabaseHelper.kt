package com.apichat_kabbuakhai.myinventory.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.apichat_kabbuakhai.myinventory.model.Product

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Inventory.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_PRICE + " REAL,"
                + COLUMN_QUANTITY + " INTEGER" + ")")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    // Create
    fun addProduct(product: Product): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_NAME, product.name)
        values.put(COLUMN_PRICE, product.price)
        values.put(COLUMN_QUANTITY, product.quantity)

        val id = db.insert(TABLE_PRODUCTS, null, values)
        db.close()
        return id
    }

    // Read
    fun getAllProducts(): List<Product> {
        val productList = ArrayList<Product>()
        val selectQuery = "SELECT * FROM $TABLE_PRODUCTS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val idIndex = cursor.getColumnIndex(COLUMN_ID)
                val nameIndex = cursor.getColumnIndex(COLUMN_NAME)
                val priceIndex = cursor.getColumnIndex(COLUMN_PRICE)
                val quantityIndex = cursor.getColumnIndex(COLUMN_QUANTITY)

                if (idIndex != -1 && nameIndex != -1 && priceIndex != -1 && quantityIndex != -1) {
                    val id = cursor.getInt(idIndex)
                    val name = cursor.getString(nameIndex)
                    val price = cursor.getDouble(priceIndex)
                    val quantity = cursor.getInt(quantityIndex)
                    val product = Product(id, name, price, quantity)
                    productList.add(product)
                }
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }

    fun getProduct(id: Int): Product? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_PRODUCTS, arrayOf(COLUMN_ID, COLUMN_NAME, COLUMN_PRICE, COLUMN_QUANTITY),
            "$COLUMN_ID=?", arrayOf(id.toString()), null, null, null, null)

        var product: Product? = null
        if (cursor != null && cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndex(COLUMN_ID)
            val nameIndex = cursor.getColumnIndex(COLUMN_NAME)
            val priceIndex = cursor.getColumnIndex(COLUMN_PRICE)
            val quantityIndex = cursor.getColumnIndex(COLUMN_QUANTITY)

             if (idIndex != -1 && nameIndex != -1 && priceIndex != -1 && quantityIndex != -1) {
                product = Product(
                    cursor.getInt(idIndex),
                    cursor.getString(nameIndex),
                    cursor.getDouble(priceIndex),
                    cursor.getInt(quantityIndex)
                )
             }
            cursor.close()
        }
        db.close()
        return product
    }

    // Update
    fun updateProduct(product: Product): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_NAME, product.name)
        values.put(COLUMN_PRICE, product.price)
        values.put(COLUMN_QUANTITY, product.quantity)

        val success = db.update(TABLE_PRODUCTS, values, "$COLUMN_ID = ?", arrayOf(product.id.toString()))
        db.close()
        return success
    }

    // Delete
    fun deleteProduct(product: Product) {
        val db = this.writableDatabase
        db.delete(TABLE_PRODUCTS, "$COLUMN_ID = ?", arrayOf(product.id.toString()))
        db.close()
    }
}
