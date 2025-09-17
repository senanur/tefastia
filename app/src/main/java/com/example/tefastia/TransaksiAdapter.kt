package com.example.tefastia

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

// Data Class untuk Menyimpan Data Transaksi
data class Transaksi(
    val idTransaksi: String,
    val idProduk: String,
    val jumlahBeli: String,
    val total: String,
    val bayar: String,
    val kembalian: String,
    val tanggalTransaksi: String
)

class TransaksiAdapter(context: Context, private val transaksiList: List<Transaksi>) : ArrayAdapter<Transaksi>(context, R.layout.row_item_transaksi, transaksiList) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.row_item_transaksi, parent, false)
        val field1Text = view.findViewById<TextView>(R.id.field1Text)

        return view
    }
}