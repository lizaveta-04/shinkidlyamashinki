package com.shinki.store

import android.content.Intent  // ЭТА СТРОКА НУЖНА!
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.shinki.store.data.User
import com.shinki.store.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch
import java.security.MessageDigest

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val db by lazy { (application as ShinkiApp).database }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun registerUser() {
        val fullName = binding.etFullName.text.toString().trim()
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        when {
            fullName.isEmpty() -> {
                binding.etFullName.error = "Введите ФИО"
                return
            }
            phoneNumber.isEmpty() -> {
                binding.etPhoneNumber.error = "Введите номер телефона"
                return
            }
            email.isEmpty() -> {
                binding.etEmail.error = "Введите email"
                return
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Введите пароль"
                return
            }
            password != confirmPassword -> {
                binding.etConfirmPassword.error = "Пароли не совпадают"
                return
            }
            password.length < 6 -> {
                binding.etPassword.error = "Пароль должен быть не менее 6 символов"
                return
            }
        }

        lifecycleScope.launch {
            try {
                val existingUser = db.userDao().getUserByPhone(phoneNumber)
                if (existingUser != null) {
                    Toast.makeText(this@RegisterActivity, "Пользователь с таким номером уже существует", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val user = User(
                    fullName = fullName,
                    phoneNumber = phoneNumber,
                    email = email,
                    passwordHash = hashPassword(password),
                    isLoggedIn = true
                )

                val userId = db.userDao().insert(user)

                if (userId > 0) {
                    Toast.makeText(this@RegisterActivity, "Регистрация успешна!", Toast.LENGTH_SHORT).show()
                    // ИСПРАВЛЕНО: добавлен импорт Intent
                    startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                    finishAffinity()
                } else {
                    Toast.makeText(this@RegisterActivity, "Ошибка регистрации", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}