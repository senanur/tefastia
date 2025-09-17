package com.example.tefastia

// Konfigurasi URL dan Key untuk berkomunikasi dengan skrip PHP
object Konfigurasi {

    // Base URL (sesuaikan dengan alamat IP server Anda)
    // private const val BASE_URL = "http://10.10.57.162/tefastia/"

    // wisma kangguru
    private const val BASE_URL = "http://192.168.123.151/tefastia/"

    // Endpoint URL
    const val URL_ADD = BASE_URL + "tambahsiswa.php"
    const val URL_GET_ALL = BASE_URL + "tampilsiswa.php"
    const val URL_GET_EMP = BASE_URL + "tampilsiswa.php?id="
    const val URL_UPDATE_EMP = BASE_URL + "updatesiswa.php"
    const val URL_DELETE_EMP = BASE_URL + "hapussiswa.php?id="
    const val URL_ADD_PRODUK = BASE_URL + "tambahproduk.php"
    const val URL_GET_PRODUK = BASE_URL + "tampilproduk.php"
    const val URL_ADD_TRANSAKSI = BASE_URL + "tambahtransaksi.php"
    const val URL_GET_TRANSAKSI = BASE_URL + "tampiltransaksi.php"

    // Parameter Keys (untuk request ke PHP)
    // Data siswa
    const val KEY_EMP_ID = "nis"
    const val KEY_EMP_NAMA = "namasiswa"
    const val KEY_EMP_KELAMIN = "jk"
    const val KEY_EMP_ALAMAT = "alamat"
    const val KEY_EMP_TGLLAHIR = "tanggallahir"
    const val KEY_EMP_FOTO = "foto"

    // JSON Tags (untuk parsing response dari PHP)
    const val TAG_JSON_ARRAY = "result"
    const val TAG_ID = "nis"
    const val TAG_NAMA = "namasiswa"
    const val TAG_KELAMIN = "jk"
    const val TAG_ALAMAT = "alamat"
    const val TAG_TANGGALLAHIR = "tanggallahir"
    const val TAG_FOTO = "foto"

    // ID (digunakan untuk identifikasi entitas)
    const val EMP_ID = "emp_id"
    
    // Produk
    const val KEY_PRODUK_ID = "idproduk"
    const val KEY_PRODUK_NAMA = "namaproduk"
    const val KEY_PRODUK_JUMLAH = "jumlah"
    const val KEY_PRODUK_HARGA = "harga"
    const val KEY_PRODUK_BARCODE = "barcode"

    // Transaksi
    const val KEY_TRANSAKSI_TOTAL = "total"
    const val KEY_TRANSAKSI_BAYAR = "bayar"
    const val KEY_TRANSAKSI_KEMBALIAN = "kembalian"
    const val KEY_TRANSAKSI_TANGGAL = "tanggaltransaksi"
    const val KEY_TRANSAKSI_JUMLAH = "jumlahbeli"
}
