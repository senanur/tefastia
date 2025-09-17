package com.example.tefastia

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.AsyncTask
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import com.example.tefastia.Konfigurasi
import com.example.tefastia.RequestHandler



class DataProduk : AppCompatActivity() {
    lateinit var etIdProduk: EditText
    lateinit var etNamaProduk: EditText
    lateinit var etJumlah: EditText
    lateinit var etHarga: EditText
    lateinit var etTanggal: EditText
    lateinit var bGenerateQR: Button
    lateinit var ivQRCode: ImageView
    lateinit var bTambahProduk: Button
    lateinit var bTampilProduk: Button
    var qrBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_produk)

        // memanggil widget
        etIdProduk = findViewById(R.id.etIdProduk)
        etNamaProduk = findViewById(R.id.etNamaProduk)
        etJumlah = findViewById(R.id.etJumlah)
        etHarga = findViewById(R.id.etHarga)
        bGenerateQR = findViewById(R.id.bGenerateQR)
        ivQRCode = findViewById(R.id.ivQRCode)
        bTambahProduk = findViewById(R.id.bTambahProduk)
        bTampilProduk = findViewById(R.id.bTampilProduk)

        // Tombol Generate QR Code
        bGenerateQR.setOnClickListener {
            val idProduk = etIdProduk.text.toString().trim()
            if (idProduk.isNotEmpty()) {
                qrBitmap = generateQRCode(idProduk)
                ivQRCode.setImageBitmap(qrBitmap)
                Toast.makeText(this, "QR Code Berhasil Dibuat", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "ID Produk tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol Tambah Produk
        bTambahProduk.setOnClickListener {
            val idProduk = etIdProduk.text.toString().trim()
            val namaProduk = etNamaProduk.text.toString().trim()
            val jumlah = etJumlah.text.toString().trim()
            val harga = etHarga.text.toString().trim()

            if (idProduk.isNotEmpty() && namaProduk.isNotEmpty() && jumlah.isNotEmpty()
                && harga.isNotEmpty() && qrBitmap != null
            ) {
                val qrImageBase64 = bitmapToBase64(qrBitmap!!)
                AddProduk(idProduk, namaProduk, jumlah, harga, qrImageBase64).execute()
            } else {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol Lihat Data Produk
        bTampilProduk.setOnClickListener {
            startActivity(Intent(this, TampilProduk::class.java))
        }




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // Fungsi Generate QR Code
    private fun generateQRCode(data: String): Bitmap? {
        val writer = QRCodeWriter()
        return try {
            val bitMatrix: BitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 500, 500)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: WriterException) {
            e.printStackTrace()
            null
        }
    }

    // Fungsi Convert Bitmap ke Base64
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
    }

    // Kelas AsyncTask untuk Tambah Produk
    inner class AddProduk(
        private val idProduk: String,
        private val namaProduk: String,
        private val jumlah: String,
        private val harga: String,
        private val QRCode: String
    ) : AsyncTask<Void, Void, String>() {

        private lateinit var loading: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            loading =
                ProgressDialog.show(this@DataProduk, "Menambahkan...", "Tunggu...", false, false)
        }

        override fun doInBackground(vararg params: Void?): String {
            val paramMap = hashMapOf(
                Konfigurasi.KEY_PRODUK_ID to idProduk,
                Konfigurasi.KEY_PRODUK_NAMA to namaProduk,
                Konfigurasi.KEY_PRODUK_JUMLAH to jumlah,
                Konfigurasi.KEY_PRODUK_HARGA to harga,
                Konfigurasi.KEY_PRODUK_BARCODE to QRCode
            )

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest(Konfigurasi.URL_ADD_PRODUK, paramMap)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            loading.dismiss()
            Toast.makeText(this@DataProduk, result, Toast.LENGTH_LONG).show()
        }
    }
}