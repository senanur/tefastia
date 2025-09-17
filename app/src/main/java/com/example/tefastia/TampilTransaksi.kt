package com.example.tefastia

import android.app.ProgressDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.registerForActivityResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import org.json.JSONObject

class TampilTransaksi : AppCompatActivity() {

    private lateinit var listView: ListView
    private val transaksiList = mutableListOf<Transaksi>()
    private lateinit var qrScanLauncher: ActivityResultLauncher<Void?>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tampil_transaksi)

        listView = findViewById(R.id.listView)
        val buttonScan: Button = findViewById(R.id.buttonScan)

        // async tast for data fetching
        GetData().execute()

        // init qr scanner
        qrScanLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            bitmap?.let { scanQRCode(InputImage.fromBitmap(it, 0))
            } ?: run {
                Toast.makeText(this, "Gagal mengambil gambar", Toast.LENGTH_SHORT).show()
            }
        }

        // tombol untuk scan qr code
        buttonScan.setOnClickListener {
            checkCameraPermission()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    inner class GetData : android.os.AsyncTask<Void, Void, String>() {
        private lateinit var loading: ProgressDialog
        override fun onPreExecute() {
            super.onPreExecute()
            loading = ProgressDialog.show(this@TampilTransaksi, "Mengambil Data...", "Tunggu Sebentar...", false, false)
        }
        override fun doInBackground(vararg params: Void?): String {
            val requestHandler = RequestHandler()
            return requestHandler.sendGetRequest(Konfigurasi.URL_GET_TRANSAKSI)
        }

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            loading.dismiss()

            try {
                val jsonObject = JSONObject(result)
                val jsonArray = jsonObject.getJSONArray("result")

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val idTransaksi = obj.optString("idtransaksi", "")
                    val idProduk = obj.optString("idproduk", "")
                    val jumlahBeli = obj.optString("jumlahbeli", "")
                    val total = obj.optString("total", "")
                    val bayar = obj.optString("bayar", "")

                    val kembalian = obj.optString("kembalian", "")
                    val tanggalTransaksi = obj.optString("tanggaltransaksi","")

                    transaksiList.add(Transaksi(idTransaksi, idProduk, jumlahBeli, total, bayar, kembalian, tanggalTransaksi))

                    val adapter = TransaksiAdapter(this@TampilTransaksi, transaksiList)
                    listView.adapter = adapter
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@TampilTransaksi, "Gagal mengambil data!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            isGranted ->
            if (isGranted) {
                qrScanLauncher.launch(null)
            } else {
                Toast.makeText(this, "Izin kamera diperlukan untuk memindai QR",Toast.LENGTH_SHORT).show()
            }
        }
    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            qrScanLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun scanQRCode(image: InputImage) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        val scanner = BarcodeScanning.getClient(options)
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    val qrData = barcode.rawValue
                    qrData?.let { findTransaksiById(it) }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memindai QR Code",
                    Toast.LENGTH_SHORT).show()
            }
    }

    private fun findTransaksiById(idTransaksi: String) {
        val transaksi = transaksiList.find { it.idTransaksi == idTransaksi }
        if (transaksi != null) {
            val filteredList = listOf(transaksi)
            val adapter = TransaksiAdapter(this, filteredList)
            listView.adapter = adapter
            Toast.makeText(this, "Data Ditemukan: ${transaksi.idTransaksi}",Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Data tidak ditemukan!", Toast.LENGTH_SHORT).show()
        }
    }
}