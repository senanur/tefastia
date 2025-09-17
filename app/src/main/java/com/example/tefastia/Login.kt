package com.example.tefastia

import android.app.ProgressDialog
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class Login : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailEditText = findViewById(R.id.etLoginEmail)
        passwordEditText = findViewById(R.id.etLoginPassword)
        loginButton = findViewById(R.id.bLogin)
        registerTextView = findViewById(R.id.tvBuatAkun2)

        registerTextView.setOnClickListener {
            val intent = Intent(this, Registrasi::class.java)
            startActivity(intent)
        }

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                LoginUser(email, password).execute()
            }
        }
    }

    inner class LoginUser(private val email: String, private val password: String) : AsyncTask<Void, Void, String>() {

        private lateinit var progressDialog: ProgressDialog

        override fun onPreExecute() {
            super.onPreExecute()
            progressDialog = ProgressDialog.show(this@Login, "Login", "Memeriksa akun...", false, false)
        }

        override fun doInBackground(vararg params: Void?): String {
            val data = HashMap<String, String>()
            data["email"] = email
            data["password"] = password

            val requestHandler = RequestHandler()
            return requestHandler.sendPostRequest("http://192.168.123.151/tefastia/login.php", data)
        }

        override fun onPostExecute(result: String) {
            super.onPostExecute(result)
            progressDialog.dismiss()

            try {
                Log.d("LOGIN_RESPONSE", result)  // Tambahkan untuk debug

                val jsonObject = JSONObject(result)
                val status = jsonObject.getString("status")
                val message = jsonObject.getString("message")

                if (status == "success") {
                    // val otp = jsonObject.getString("otp")
                    val intent = Intent(this@Login, MainActivity::class.java)
                    //intent.putExtra("email", email)
                    // intent.putExtra("otp", otp)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@Login, message, Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                Toast.makeText(this@Login, "Terjadi kesalahan saat parsing JSON", Toast.LENGTH_LONG).show()
                Log.e("LOGIN_ERROR", "Error parsing response: ${e.message}")
            }
        }


    }
}

