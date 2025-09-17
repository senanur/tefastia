package com.example.tefastia

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.AsyncTask
import android.os.Bundle
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Calendar

class EditSiswa : AppCompatActivity() {
    private lateinit var edNis: EditText
    private lateinit var edNama: EditText
    private lateinit var sdJenisKelamin: Spinner
    private lateinit var edAlamat: EditText
    private lateinit var edTanggalLahir: EditText
    private lateinit var ivdFoto: ImageView
    private lateinit var bdPilihFoto: Button
    private lateinit var bdUpdate: Button

    private var bitmap: Bitmap? = null
    private var selectedDate: String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_siswa)
        edNis = findViewById(R.id.edNis)
        edNama = findViewById(R.id.edNama)
        sdJenisKelamin = findViewById(R.id.sdJenisKelamin)
        edAlamat = findViewById(R.id.edAlamat)
        edTanggalLahir = findViewById(R.id.edTanggalLahir)
        ivdFoto = findViewById(R.id.ivdFoto)
        bdPilihFoto = findViewById(R.id.bdPilihFoto)
        bdUpdate = findViewById(R.id.bdUpdate)

        // Isi spinner
        val jkOptions = arrayOf("Laki-laki", "Perempuan")
        sdJenisKelamin.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jkOptions)

        // Ambil data dari intent
        val nis = intent.getStringExtra("nis") ?: ""
        val nama = intent.getStringExtra("nama") ?: ""
        val jk = intent.getStringExtra("jk") ?: ""
        val alamat = intent.getStringExtra("alamat") ?: ""
        val tgllahir = intent.getStringExtra("tgllahir") ?: ""
        val fotoBase64 = intent.getStringExtra("foto") ?: ""

        edNis.setText(nis)
        edNama.setText(nama)
        edAlamat.setText(alamat)
        edTanggalLahir.setText(tgllahir)
        selectedDate = tgllahir

        val indexJK = jkOptions.indexOfFirst { it.equals(jk, ignoreCase = true) }
        if (indexJK != -1) sdJenisKelamin.setSelection(indexJK)
        // Ambil ulang foto dari server
        loadFotoDariServer(nis)

        // Tampilkan foto
        val imageBytes = Base64.decode(fotoBase64, Base64.DEFAULT)
        bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        ivdFoto.setImageBitmap(bitmap)

        edTanggalLahir.setOnClickListener {
            showDatePicker()
        }

        bdPilihFoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        bdUpdate.setOnClickListener {
            updateData()
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                edTanggalLahir.setText(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            val uri = data.data
            val inputStream = contentResolver.openInputStream(uri!!)
            bitmap = BitmapFactory.decodeStream(inputStream)
            ivdFoto.setImageBitmap(bitmap)
        }
    }

    private fun loadFotoDariServer(nis: String) {
        object : AsyncTask<Void, Void, String>() {
            override fun doInBackground(vararg params: Void?): String {
                val url = "http://10.10.57.162/tefastia/getsiswanis.php?nis=$nis"
                return RequestHandler().sendGetRequest(url)
            }

            override fun onPostExecute(result: String) {
                try {
                    val obj = JSONObject(result)
                    val fotoBase64 = obj.getString("foto")
                    val imageBytes = Base64.decode(fotoBase64, Base64.DEFAULT)
                    bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    ivdFoto.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    Toast.makeText(applicationContext, "Gagal memuat foto", Toast.LENGTH_SHORT).show()
                }
            }
        }.execute()
    }

    private fun updateData() {
        val nis = edNis.text.toString()
        val nama = edNama.text.toString()
        val jk = sdJenisKelamin.selectedItem.toString()
        val alamat = edAlamat.text.toString()
        val tgllahir = selectedDate

        val fotoString = bitmap?.let { encodeImage(it) } ?: ""

        class UpdateSiswa : AsyncTask<Void, Void, String>() {
            override fun doInBackground(vararg params: Void?): String {
                val map = HashMap<String, String>()
                map["nis"] = nis
                map["nama"] = nama
                map["jk"] = jk
                map["alamat"] = alamat
                map["tgllahir"] = tgllahir
                map["foto"] = fotoString

                return RequestHandler().sendPostRequest(Konfigurasi.URL_UPDATE_EMP, map)
            }

            override fun onPostExecute(result: String) {
                super.onPostExecute(result)
                Toast.makeText(applicationContext, result, Toast.LENGTH_LONG).show()
                finish() // balik ke activity sebelumnya setelah update sukses
            }



        }

        UpdateSiswa().execute()
    }

    private fun encodeImage(bm: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bm.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val imageBytes = baos.toByteArray()
        return Base64.encodeToString(imageBytes, Base64.DEFAULT)
    }
}

