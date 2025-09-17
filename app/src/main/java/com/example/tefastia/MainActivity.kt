package com.example.tefastia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.denzcoskun.imageslider.ImageSlider
import com.denzcoskun.imageslider.models.SlideModel
import com.denzcoskun.imageslider.constants.ScaleTypes

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // image slideshow / carousel
        val imageSlider = findViewById<ImageSlider>(R.id.imageSlider)
        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(R.drawable.bg_smr, "Kota Samarinda"))
        imageList.add(SlideModel(R.drawable.bg_stia, "SMK TI Airlangga"))
        imageSlider.setImageList(imageList, ScaleTypes.CENTER_CROP)

        // Menu 1: website sekolah
        val tblLaman = findViewById<CardView>(R.id.card1)
        tblLaman.setOnClickListener {
            val urlSekolah = "https://smkti.net"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlSekolah))
            startActivity(intent)
        }

        // Menu 2: helpdesk / support
        val tblBantuan = findViewById<CardView>(R.id.card2)
        tblBantuan.setOnClickListener {
            val nomor = "6281347182486"
            val pesan = "Halo, saya ingin bertanya ..."
            val urlWA = "https://wa.me/$nomor?text=${Uri.encode(pesan)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlWA))
            startActivity(intent)
        }

        // Menu 3: keluar / exit
        val tblKeluar = findViewById<CardView>(R.id.card3)
        tblKeluar.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder
                .setCancelable(false)
                .setTitle("Keluar dari Aplikasi")
                .setIcon(R.drawable.exitright)
                .setMessage("Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya"){_,_->
                    finishAffinity()
                    Toast.makeText(applicationContext,"Keluar dari TEFA STIA", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal"){dialog,_->
                    dialog.cancel()
                }

            val alert = builder.create()
            alert.show()
        }

        // Menu 4: buka katalog dalam format PDF
        val tblKatalog = findViewById<CardView>(R.id.card4)
        tblKatalog.setOnClickListener {
            startActivity(Intent(this, LoadPdf::class.java))
            Toast.makeText(this, "Membuka Katalog", Toast.LENGTH_SHORT).show()
        }

        // Menu 5: Tambah Data Siswa
        val tblDataSiswa = findViewById<CardView>(R.id.card5)
        tblDataSiswa.setOnClickListener {
            startActivity(Intent(this, DataSiswa::class.java))
        }

        // Menu 6 : Produk
        val tblProduk = findViewById<CardView>(R.id.card6)
        tblProduk.setOnClickListener {
            startActivity(Intent(this, DataProduk::class.java) )
        }

        val tblTransaksi = findViewById<CardView>(R.id.card7)
        tblTransaksi.setOnClickListener {
            startActivity(Intent(this, TambahTransaksi::class.java))
        }

        // Menu 8: buka video profil
        val tblProfil = findViewById<CardView>(R.id.card8)
        tblProfil.setOnClickListener {
            startActivity(Intent(this, LoadVideo::class.java))
            Toast.makeText(this, "Membuka Video Profil", Toast.LENGTH_SHORT).show()
        }
        // Menu 9 : User
        val tblUser = findViewById<CardView>(R.id.card9)
        tblUser.setOnClickListener {

        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }


}