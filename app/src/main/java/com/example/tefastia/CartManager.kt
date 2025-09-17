package com.example.tefastia

data class CartItem(
    val idProduk: String,
    val namaProduk: String,
    val harga: Double,
    val jumlahBeli: Int,
    val total: Double
)
object CartManager {
    val cartItems = mutableListOf<CartItem>()
    fun addItem(item: CartItem) {
        cartItems.add(item)
    }
    fun clearCart() {
        cartItems.clear()
    }
}