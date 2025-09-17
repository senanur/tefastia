package com.example.tefastia

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class CartAdapter(context: Context, private val cartItems: List<CartItem>) :
    ArrayAdapter<CartItem>(context, R.layout.row_item_cart, cartItems) {
    override fun getView(position: Int, convertView: View?, parent:
    ViewGroup): View {
        val view = convertView ?:
        LayoutInflater.from(context).inflate(R.layout.row_item_cart, parent, false)
        val tvNamaProduk = view.findViewById<TextView>(R.id.tvNamaProduk)
        val tvJumlah = view.findViewById<TextView>(R.id.tvJumlah)
        val tvHarga = view.findViewById<TextView>(R.id.tvHarga)
        val tvTotal = view.findViewById<TextView>(R.id.tvTotal)
        val item = cartItems[position]
        tvNamaProduk.text = item.namaProduk
        tvJumlah.text = "Qty: ${item.jumlahBeli}"
        tvHarga.text = "Rp. ${item.harga}"
        tvTotal.text = "Rp. ${item.total}"
        return view
    }
}