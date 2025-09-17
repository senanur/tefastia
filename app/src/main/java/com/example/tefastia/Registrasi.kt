package com.example.tefastia

import android.app.ProgressDialog
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Registrasi : AppCompatActivity() {
    private lateinit var etUsername: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var loginTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registrasi)

        etUsername = findViewById(R.id.etRegUsername)
        etEmail = findViewById(R.id.etRegEmail)
        etPassword = findViewById(R.id.etRegPassword)
        btnRegister = findViewById(R.id.bRegister)
        loginTextView = findViewById(R.id.tvKeLogin)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua data harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                RegisterUser(username, email, password).execute()
            }
        }

        loginTextView.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    inner class RegisterUser(
        private val username: String,
        private val email: String,
        private val password: String
    ) : AsyncTask<Void, Void, String>() {

        private lateinit var progressDialog: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            progressDialog = ProgressDialog.show(this@Registrasi, "Register", "Mendaftarkan akun...", false, false)
        }

        override fun doInBackground(vararg params: Void?): String {
            val data = HashMap<String, String>()
            data["username"] = username
            data["email"] = email
            data["password"] = password

            val requestHandler = RequestHandler()

            // LAB-RPL
            // return requestHandler.sendPostRequest("http://10.10.57.162/tefastia/register.php", data)

            // BsT
            return requestHandler.sendPostRequest("http://192.168.123.151/tefastia/register.php", data)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            progressDialog.dismiss()
            Toast.makeText(this@Registrasi, result, Toast.LENGTH_LONG).show()
            startActivity(Intent(this@Registrasi, Login::class.java))
            //finish()
        }
    }
}

