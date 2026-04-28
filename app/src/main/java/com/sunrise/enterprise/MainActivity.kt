package com.sunrise.enterprise

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sunrise.enterprise.data.api.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin   = findViewById<Button>(R.id.btnLogin)
        val tvError    = findViewById<TextView>(R.id.tvError)

        // Auto-login if token saved
        val prefs = getSharedPreferences("sunrise", MODE_PRIVATE)
        val savedToken = prefs.getString("token", "")
        if (!savedToken.isNullOrEmpty()) {
            RetrofitClient.setToken(savedToken)
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                tvError.text = "Please enter username and password"
                tvError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Logging in..."

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.login(username, password)
                    if (response.isSuccessful) {
                        val body = response.body()!!
                        RetrofitClient.setToken(body.access_token)
                        prefs.edit()
                            .putString("token", body.access_token)
                            .putString("role", body.role)
                            .apply()
                        startActivity(Intent(this@MainActivity, DashboardActivity::class.java))
                        finish()
                    } else {
                        tvError.text = "Wrong username or password"
                        tvError.visibility = View.VISIBLE
                        btnLogin.isEnabled = true
                        btnLogin.text = "Login"
                    }
                } catch (e: Exception) {
                    tvError.text = "Cannot reach server. Check connection."
                    tvError.visibility = View.VISIBLE
                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"
                }
            }
        }
    }
}