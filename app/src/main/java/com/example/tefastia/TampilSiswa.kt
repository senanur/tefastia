package com.example.tefastia

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject

class TampilSiswa : AppCompatActivity() {
    private lateinit var tableLayout: TableLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tampil_siswa)
        tableLayout = findViewById(R.id.tabelSiswa)
        val etSearch = findViewById<EditText>(R.id.etSearch)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val keyword = s.toString().lowercase()
                Caridatasiswa(keyword)
            }
        })



        GetAllSiswa().execute()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }

    inner class GetAllSiswa : AsyncTask<Void, Void, String>() {
        override fun doInBackground(vararg params: Void?): String {
            val rh = RequestHandler()
            return rh.sendGetRequest(Konfigurasi.URL_GET_ALL)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            try {
                val jsonObject = JSONObject(result)
                val siswaArray = jsonObject.getJSONArray(Konfigurasi.TAG_JSON_ARRAY)

                dataSiswa.clear() // Kosongkan dulu
                for (i in 0 until siswaArray.length()) {
                    val obj = siswaArray.getJSONObject(i)
                    dataSiswa.add(obj) // simpan semua data ke list
                }

                Caridatasiswa("") // tampilkan semua data awal tanpa filter

            } catch (e: Exception) {
                Toast.makeText(this@TampilSiswa, "Error parsing JSON", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

    }

    private var dataSiswa = mutableListOf<JSONObject>()

    private fun Caridatasiswa(keyword: String) {
        tableLayout.removeViews(1, tableLayout.childCount - 1) // hapus semua baris kecuali header
        for (obj in dataSiswa) {
            val nis = obj.getString(Konfigurasi.TAG_ID)
            val nama = obj.getString(Konfigurasi.TAG_NAMA)
            if (nis.lowercase().contains(keyword) || nama.lowercase().contains(keyword)) {
                val jk = obj.getString(Konfigurasi.TAG_KELAMIN)
                val alamat = obj.getString(Konfigurasi.TAG_ALAMAT)
                val tgllahir = obj.getString(Konfigurasi.TAG_TANGGALLAHIR)
                val fotoBase64 = obj.getString(Konfigurasi.TAG_FOTO)

                val imageBytes = Base64.decode(fotoBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                val row = TableRow(this@TampilSiswa).apply {
                    setPadding(0, 8, 0, 8)
                }

                listOf(
                    TextView(this).apply { text = nis },
                    TextView(this).apply { text = nama },
                    TextView(this).apply { text = jk },
                    TextView(this).apply { text = alamat },
                    TextView(this).apply { text = tgllahir }
                ).forEach {
                    it.setPadding(8, 4, 8, 4)
                       row.addView(it)
                }

                val img = ImageView(this@TampilSiswa).apply {
                    setImageBitmap(bitmap)
                    layoutParams = TableRow.LayoutParams(100, 100)
                }
                row.addView(img)
                // Tombol Edit

                val btnEdit = Button(this).apply {
                    text = "Edit"
                    setPadding(12, 8, 12, 8)
                    setTextColor(resources.getColor(android.R.color.holo_red_dark))


                    setOnClickListener {
                        val intent = Intent(this@TampilSiswa, EditSiswa::class.java)
                        intent.putExtra("nis", nis)
                        intent.putExtra("nama", nama)
                        intent.putExtra("jk", jk)
                        intent.putExtra("alamat", alamat)
                        intent.putExtra("tgllahir", tgllahir)
                        // intent.putExtra("foto", fotoBase64)
                        startActivity(intent)
                        Toast.makeText(this@TampilSiswa, "Edit NIS: $nis", Toast.LENGTH_SHORT)
                            .show()

                    }
                }

                val btnHapus = Button(this).apply {
                    text = "Hapus"
                    setPadding(12, 8, 12, 8)
                    setTextColor(resources.getColor(android.R.color.holo_red_dark))
                    setOnClickListener {
                        AlertDialog.Builder(this@TampilSiswa)
                            .setTitle("Konfirmasi")
                            .setMessage("Yakin ingin menghapus data $nama?")
                            .setPositiveButton("Ya") { _, _ ->
                                object : AsyncTask<Void, Void, String>() {
                                    override fun doInBackground(vararg params: Void?): String {
                                        val params = HashMap<String, String>()
                                        params["nis"] = nis
                                        return RequestHandler().sendPostRequest(
                                            Konfigurasi.URL_DELETE_EMP,
                                            params
                                        )
                                    }

                                    override fun onPostExecute(result: String) {
                                        super.onPostExecute(result)
                                        Toast.makeText(
                                            this@TampilSiswa,
                                            result,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        recreate() // Refresh tampilan setelah hapus
                                    }
                                }.execute()
                            }
                            .setNegativeButton("Tidak", null)
                            .show()
                    }
                }

// Tambahkan tombol ke dalam layout horizontal
                val aksiLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    addView(btnEdit)
                    addView(btnHapus)
                }
                row.addView(aksiLayout)


                tableLayout.addView(row)
            }
        }
    }


}

