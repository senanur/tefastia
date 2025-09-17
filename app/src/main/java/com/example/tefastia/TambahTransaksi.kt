package com.example.tefastia

import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import org.json.JSONObject

class TambahTransaksi : AppCompatActivity() {

    private lateinit var etTxIdProduk: EditText
    private lateinit var etTxJumlahBeli: EditText
    private lateinit var bScanQR: Button
    private lateinit var bMasukKeranjang: Button
    private lateinit var bLihatKeranjang: Button

    // var used for storing data from server?
    private var productMap: Map<String, Pair<String, Double>> = emptyMap()

    // ZXing QR scanner launcher
    private val qrLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            etTxIdProduk.setText(result.contents)
        } else {
            Toast.makeText(this, "Scan dibatalkan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tambah_transaksi)

        etTxIdProduk = findViewById(R.id.etTxIdProduk)
        etTxJumlahBeli = findViewById(R.id.etTxJumlahBeli)
        bScanQR = findViewById(R.id.bScanQR)
        bMasukKeranjang = findViewById(R.id.bMasukKeranjang)
        bLihatKeranjang = findViewById(R.id.bLihatKeranjang)

        // fetch products data from server
        FetchProducts().execute()

        bScanQR.setOnClickListener {
            startQRCodeScanner()
        }

        bMasukKeranjang.setOnClickListener {
            // check whether inputs are empty
            val idProduk = etTxIdProduk.text.toString().trim()
            val jumlahStr = etTxJumlahBeli.text.toString().trim()
            if (idProduk.isEmpty() || jumlahStr.isEmpty()) {
                Toast.makeText(this, "ID Produk dan jumlah tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // check if product with idproduk exist
            val jumlah = jumlahStr.toInt()
            val productData = productMap[idProduk]
            if (productData == null) {
                Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val namaProduk = productData.first
            val harga = productData.second
            val total = harga * jumlah

            // add selected product to cart
            CartManager.addItem(CartItem(idProduk, namaProduk, harga, jumlah, total))
            Toast.makeText(this, "Produk ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()

            // clear input fields
            etTxIdProduk.text.clear()
            etTxJumlahBeli.text.clear()
        }

        bLihatKeranjang.setOnClickListener {
            startActivity(Intent(this, KeranjangActivity::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun startQRCodeScanner() {
        val options = ScanOptions().apply {
            setPrompt("Arahkan kamera ke QR Code Produk")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setBarcodeImageEnabled(true)
        }
        qrLauncher.launch(options)
    }

    private inner class FetchProducts : AsyncTask<Void, Void, String>() {
        override fun doInBackground(vararg params: Void?): String? {
            val requestHandler = RequestHandler()
            return requestHandler.sendGetRequest(Konfigurasi.URL_GET_PRODUK)
        }

        override fun onPostExecute(result: String?) {
            try {
                val jsonObject = JSONObject(result)
                val jsonArray = jsonObject.getJSONArray("result")
                val map = mutableMapOf<String, Pair<String, Double>>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val idProduk = obj.getString("idproduk")
                    val namaProduk = obj.getString("namaproduk")
                    val hargaStr = obj.getString("harga")
                    val harga = hargaStr.toDoubleOrNull() ?: 0.0
                    map[idProduk] = Pair(namaProduk, harga)
                }
                productMap = map
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@TambahTransaksi, "Gagal mengambil data produk", Toast.LENGTH_SHORT).show()
            }
        }
    }
}