package com.example.tefastia

import android.app.ProgressDialog
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date


class KeranjangActivity : AppCompatActivity() {

    private lateinit var listViewCart: ListView
    private lateinit var tvTotal: TextView
    private lateinit var etBayar: EditText
    private lateinit var btnSimpanTransaksi: Button
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keranjang)

        listViewCart = findViewById(R.id.listViewCart)
        tvTotal = findViewById(R.id.tvTotalHarga)
        etBayar = findViewById(R.id.etBayar)
        btnSimpanTransaksi = findViewById(R.id.btnSimpanTransaksi)

        adapter = CartAdapter(this, CartManager.cartItems)
        listViewCart.adapter = adapter

        updateTotalHarga()

        btnSimpanTransaksi.setOnClickListener {
            val bayarStr = etBayar.text.toString().trim()
            if (bayarStr.isEmpty()) {
                Toast.makeText(this, "Masukkan jumlah bayar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bayar = bayarStr.toDouble()
            val totalHarga = CartManager.cartItems.sumOf { it.total }
            if (bayar < totalHarga) {
                Toast.makeText(this, "Jumlah bayar kurang", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val kembalian = bayar - totalHarga
            SaveTransaksi(totalHarga, bayar, kembalian).execute()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun updateTotalHarga() {
        val totalHarga = CartManager.cartItems.sumOf { it.total }
        tvTotal.text = "Total Harga: Rp. $totalHarga"
    }

    inner class SaveTransaksi (
        private val total: Double,
        private val bayar: Double,
        private val kembalian: Double
    ) : AsyncTask<Void, Void, String>() {
        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(
                this@KeranjangActivity, "Menyimpan Transaksi. . .", "Tunggu. . .", false, false
            )
        }

        override fun doInBackground(vararg p0: Void?): String? {
            val tanggalTransaksi = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
                Date()
            )

            val paramMap = hashMapOf(
                Konfigurasi.KEY_TRANSAKSI_TOTAL to total.toString(),
                Konfigurasi.KEY_TRANSAKSI_BAYAR to bayar.toString(),
                Konfigurasi.KEY_TRANSAKSI_KEMBALIAN to kembalian.toString(),
                Konfigurasi.KEY_TRANSAKSI_TANGGAL to tanggalTransaksi
            )

            // **Tambahkan ID produk dan jumlah beli dari keranjang**
            for (item in CartManager.cartItems) {
                paramMap["idproduk"] = item.idProduk.toString()
                paramMap["jumlahbeli"] = item.jumlahBeli.toString()
            }

            // **Log untuk melihat data sebelum dikirim**
            Log.d("SaveTransaksi", "Data yang dikirim: $paramMap")
            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(Konfigurasi.URL_ADD_TRANSAKSI, paramMap)
        }

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            loading.dismiss()
            Log.d("SaveTransaksi", "Respon dari server: $result")
            Toast.makeText(this@KeranjangActivity, result, Toast.LENGTH_LONG).show()
            if (result != null) {
                if (result.contains("Berhasil")) {
                    CartManager.clearCart()
                    finish()
                }
            }
        }
    }
}