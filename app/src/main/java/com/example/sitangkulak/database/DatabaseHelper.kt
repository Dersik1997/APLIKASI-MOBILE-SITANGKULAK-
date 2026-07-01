package com.example.sitangkulak.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sitangkulak.model.CartItem
import com.example.sitangkulak.model.Order
import com.example.sitangkulak.model.Product

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SiTangkulakLocal.db"
        // 2. Naikkan versi ke 4 agar kolom baru otomatis dieksekusi oleh Android
        private const val DATABASE_VERSION = 4

        const val TABLE_PRODUCTS = "products"
        const val KEY_ID = "id"
        const val KEY_NAME = "name"
        const val KEY_PRICE = "price"
        const val KEY_STOCK = "stock"
        const val KEY_FARMER = "farmer_name"
        const val KEY_LOCATION = "location"
        const val KEY_DESC = "description" // Kolom Baru
        const val KEY_COORDINATES = "coordinates"
        const val KEY_IMAGE_URL = "image_url"

        const val TABLE_ORDERS = "orders"
        const val KEY_ORDER_ID = "order_id"
        const val KEY_BUYER_NAME = "buyer_name"
        const val KEY_BUYER_PHONE = "buyer_phone"
        const val KEY_BUYER_ADDRESS = "buyer_address"
        const val KEY_ORDER_ITEMS = "order_items"
        const val KEY_ORDER_TOTAL = "order_total"
        const val KEY_PAYMENT_METHOD = "payment_method"
        const val KEY_LAT = "latitude"
        const val KEY_LNG = "longitude"
        const val KEY_ORDER_STATUS = "order_status"

        const val TABLE_CART = "cart"
        const val KEY_CART_PRODUCT_ID = "cart_product_id"
        const val KEY_CART_QTY = "cart_qty"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createProductsTable = ("CREATE TABLE $TABLE_PRODUCTS ("
                + "$KEY_ID TEXT PRIMARY KEY,"
                + "$KEY_NAME TEXT,"
                + "$KEY_PRICE TEXT,"
                + "$KEY_STOCK TEXT,"
                + "$KEY_FARMER TEXT,"
                + "$KEY_LOCATION TEXT,"
                + "$KEY_DESC TEXT," // Memasukkan kolom deskripsi ke tabel
                + "$KEY_COORDINATES TEXT,"
                + "$KEY_IMAGE_URL TEXT)")
        db.execSQL(createProductsTable)

        val createOrdersTable = ("CREATE TABLE $TABLE_ORDERS ("
                + "$KEY_ORDER_ID TEXT PRIMARY KEY,"
                + "$KEY_BUYER_NAME TEXT,"
                + "$KEY_BUYER_PHONE TEXT,"
                + "$KEY_BUYER_ADDRESS TEXT,"
                + "$KEY_ORDER_ITEMS TEXT,"
                + "$KEY_ORDER_TOTAL TEXT,"
                + "$KEY_PAYMENT_METHOD TEXT,"
                + "$KEY_LAT REAL,"
                + "$KEY_LNG REAL,"
                + "$KEY_ORDER_STATUS TEXT)")
        db.execSQL(createOrdersTable)

        val createCartTable = ("CREATE TABLE $TABLE_CART ("
                + "$KEY_CART_PRODUCT_ID TEXT PRIMARY KEY,"
                + "$KEY_CART_QTY INTEGER)")
        db.execSQL(createCartTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ORDERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        onCreate(db)
    }

    fun addProduct(id: String, name: String, price: String, stock: String, farmerName: String, location: String, description: String, coordinates: String, imageUrl: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_ID, id)
        values.put(KEY_NAME, name)
        values.put(KEY_PRICE, price)
        values.put(KEY_STOCK, stock)
        values.put(KEY_FARMER, farmerName)
        values.put(KEY_LOCATION, location)
        values.put(KEY_DESC, description) // Simpan deskripsi
        values.put(KEY_COORDINATES, coordinates)
        values.put(KEY_IMAGE_URL, imageUrl)
        return db.insert(TABLE_PRODUCTS, null, values)
    }

    fun getAllProducts(): MutableList<Product> {
        val productList = mutableListOf<Product>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS", null)
        if (cursor.moveToFirst()) {
            do {
                val product = Product(
                    id = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                    price = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PRICE)),
                    stock = cursor.getString(cursor.getColumnIndexOrThrow(KEY_STOCK)),
                    farmerName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FARMER)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESC)), // Ambil deskripsi
                    coordinates = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COORDINATES)),
                    imageRes = 0,
                    imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_URL))
                )
                productList.add(product)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return productList
    }

    fun updateProduct(id: String, name: String, price: String, stock: String, farmerName: String, location: String, description: String, imageUrl: String): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_NAME, name)
        values.put(KEY_PRICE, price)
        values.put(KEY_STOCK, stock)
        values.put(KEY_FARMER, farmerName)
        values.put(KEY_LOCATION, location)
        values.put(KEY_DESC, description)
        values.put(KEY_IMAGE_URL, imageUrl)
        return db.update(TABLE_PRODUCTS, values, "$KEY_ID=?", arrayOf(id))
    }

    fun deleteProduct(id: String): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_PRODUCTS, "$KEY_ID=?", arrayOf(id))
    }

    fun addOrder(orderId: String, name: String, phone: String, address: String, items: String, total: String, method: String, lat: Double, lng: Double, status: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_ORDER_ID, orderId)
        values.put(KEY_BUYER_NAME, name)
        values.put(KEY_BUYER_PHONE, phone)
        values.put(KEY_BUYER_ADDRESS, address)
        values.put(KEY_ORDER_ITEMS, items)
        values.put(KEY_ORDER_TOTAL, total)
        values.put(KEY_PAYMENT_METHOD, method)
        values.put(KEY_LAT, lat)
        values.put(KEY_LNG, lng)
        values.put(KEY_ORDER_STATUS, status)
        return db.insert(TABLE_ORDERS, null, values)
    }

    fun updateOrderStatus(orderId: String, newStatus: String): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(KEY_ORDER_STATUS, newStatus)
        return db.update(TABLE_ORDERS, values, "$KEY_ORDER_ID=?", arrayOf(orderId))
    }

    fun getOrderById(orderId: String): Cursor? {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_ORDERS WHERE $KEY_ORDER_ID=?", arrayOf(orderId))
    }

    fun getActiveOrders(): MutableList<Order> {
        val list = mutableListOf<Order>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDERS WHERE $KEY_ORDER_STATUS != 'Selesai'", null)
        if (cursor.moveToFirst()) {
            do { list.add(parseOrder(cursor)) } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getCompletedOrders(): MutableList<Order> {
        val list = mutableListOf<Order>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDERS WHERE $KEY_ORDER_STATUS = 'Selesai'", null)
        if (cursor.moveToFirst()) {
            do { list.add(parseOrder(cursor)) } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllBuyerOrders(): MutableList<Order> {
        val list = mutableListOf<Order>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_ORDERS ORDER BY $KEY_ORDER_ID DESC", null)
        if (cursor.moveToFirst()) {
            do { list.add(parseOrder(cursor)) } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    private fun parseOrder(cursor: Cursor): Order {
        return Order(
            orderId = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORDER_ID)),
            buyerName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BUYER_NAME)),
            buyerPhone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BUYER_PHONE)),
            buyerAddress = cursor.getString(cursor.getColumnIndexOrThrow(KEY_BUYER_ADDRESS)),
            items = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORDER_ITEMS)),
            total = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORDER_TOTAL)),
            method = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PAYMENT_METHOD)),
            lat = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_LAT)),
            lng = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_LNG)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ORDER_STATUS))
        )
    }

    fun syncCart(items: List<CartItem>) {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM $TABLE_CART")
        items.forEach {
            val values = ContentValues()
            values.put(KEY_CART_PRODUCT_ID, it.product.id)
            values.put(KEY_CART_QTY, it.quantity)
            db.insert(TABLE_CART, null, values)
        }
    }

    fun getSavedCart(): MutableList<CartItem> {
        val list = mutableListOf<CartItem>()
        val db = this.readableDatabase
        val query = "SELECT c.$KEY_CART_QTY, p.* FROM $TABLE_CART c INNER JOIN $TABLE_PRODUCTS p ON c.$KEY_CART_PRODUCT_ID = p.$KEY_ID"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val qty = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_CART_QTY))
                val product = Product(
                    id = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                    price = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PRICE)),
                    stock = cursor.getString(cursor.getColumnIndexOrThrow(KEY_STOCK)),
                    farmerName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_FARMER)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESC)), // Ambil deskripsi keranjang
                    coordinates = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COORDINATES)),
                    imageRes = 0,
                    imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_URL))
                )
                list.add(CartItem(product, qty))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}