// LoginActivity.kt
package com.shinki.store

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.shinki.store.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import java.security.MessageDigest

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val db by lazy { (application as ShinkiApp).database }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Проверка, есть ли уже авторизованный пользователь
        lifecycleScope.launch {
            val currentUser = db.userDao().getCurrentUser()
            if (currentUser != null) {
                goToMain()
            }
        }

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser() {
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (phoneNumber.isEmpty()) {
            binding.etPhoneNumber.error = "Введите номер телефона"
            return
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Введите пароль"
            return
        }

        lifecycleScope.launch {
            val user = db.userDao().getUserByPhone(phoneNumber)

            if (user != null && user.passwordHash == hashPassword(password)) {
                // Обновляем статус входа
                db.userDao().logoutAllUsers()
                db.userDao().setLoggedIn(user.id)

                Toast.makeText(this@LoginActivity, "Добро пожаловать, ${user.fullName}!", Toast.LENGTH_SHORT).show()
                goToMain()
            } else {
                Toast.makeText(this@LoginActivity, "Неверный номер телефона или пароль", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}