package com.example.tefastia

import android.app.ComponentCaller
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.icu.util.Calendar
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.ByteArrayOutputStream
import java.io.InputStream

class DataSiswa : AppCompatActivity() {

    // deklarasi variabel
    private lateinit var etNis: EditText
    private lateinit var etNama: EditText
    private lateinit var sJenisKelamin: Spinner
    private lateinit var etAlamat: EditText
    private lateinit var etTanggalLahir: EditText
    private lateinit var bPilihFoto: Button
    private lateinit var ivFoto: ImageView
    private lateinit var bSimpan: Button
    private lateinit var bTampil: Button

    private var bitmap: Bitmap? = null
    private val PICK_IMAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_data_siswa)

        // memanggil vvijet
        etNis = findViewById(R.id.etNis)
        etNama = findViewById(R.id.etNama)
        sJenisKelamin = findViewById(R.id.sJenisKelamin)
        etAlamat = findViewById(R.id.etAlamat)
        etTanggalLahir = findViewById(R.id.etTanggalLahir)
        ivFoto = findViewById(R.id.ivFoto)
        bPilihFoto = findViewById(R.id.bPilihFoto)
        bSimpan = findViewById(R.id.bSimpan)
        bTampil = findViewById(R.id.bTampilSiswa)

        // set jenis kelamin untuk spinner sJenisKelamin
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Laki-laki", "Perempuan")
        )
        sJenisKelamin.adapter = adapter

        // datetime picker untuk isian tanggallahir
        etTanggalLahir.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, y, m, d ->
                val tanggal = String.format("%04d-%02d-%02d", y, m + 1, d)
                etTanggalLahir.setText(tanggal)
            }, year, month, day)
            datePicker.show()
        }

        // pilih foto
        bPilihFoto.setOnClickListener {
            val intent = Intent()
            intent.type = "image/*"
            intent.action = Intent.ACTION_GET_CONTENT

            startActivityForResult(
                Intent.createChooser(intent, "Pilih Foto"),
                PICK_IMAGE_REQUEST
            )
        }

        // tombol simpan data siswa
        bSimpan.setOnClickListener {
            simpanData()
        }

        // tombol tampil
        bTampil.setOnClickListener {
            startActivity(Intent(this, TampilSiswa::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST &&
            resultCode == RESULT_OK && data != null && data.data != null) {
            val uri: Uri ?= data.data
            val inputStream: InputStream ?= contentResolver.openInputStream(uri!!)
            bitmap = BitmapFactory.decodeStream(inputStream)
            ivFoto.setImageBitmap(bitmap)
        }
    }

    private fun simpanData() {
        val nis = etNis.text.toString().trim()
        val nama = etNama.text.toString().trim()
        val jenisKelamin = sJenisKelamin.selectedItem.toString()
        val alamat = etAlamat.text.toString().trim()
        val tanggalLahir = etTanggalLahir.text.toString().trim()

        // validasi input empty
        val cek: Boolean = nis.isEmpty() || nama.isEmpty() ||
                            alamat.isEmpty() || tanggalLahir.isEmpty() || (bitmap == null)
        if (cek) {
            Toast.makeText(this, "Semua data harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val fotoString = encodeImage(bitmap!!)
        val progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Menyimpan data...")
        progressDialog.show()

        val params = HashMap<String, String>()
        params[Konfigurasi.KEY_EMP_ID] = nis
        params[Konfigurasi.KEY_EMP_NAMA] = nama
        params[Konfigurasi.KEY_EMP_KELAMIN] = jenisKelamin
        params[Konfigurasi.KEY_EMP_ALAMAT] = alamat
        params[Konfigurasi.KEY_EMP_TGLLAHIR] = tanggalLahir
        params[Konfigurasi.KEY_EMP_FOTO] = fotoString

        Thread {
            val rh = RequestHandler()
            val res = rh.sendPostRequest(Konfigurasi.URL_ADD, params)
            runOnUiThread {
                progressDialog.dismiss()
                Toast.makeText(applicationContext, res, Toast.LENGTH_SHORT).show()

            }
        }.start()
    }

    private fun  encodeImage(bm: Bitmap): String {
        val baca = ByteArrayOutputStream()
        bm.compress(Bitmap.CompressFormat.JPEG, 100, baca)
        val imageBytes = baca.toByteArray()

        // return Base64.encode(imageBytes, DEFAULT_BUFFER_SIZE)
        return Base64.encodeToString(imageBytes, Base64.DEFAULT)
    }
}