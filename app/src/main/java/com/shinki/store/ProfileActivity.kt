package com.shinki.store

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Outline
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.shinki.store.data.User
import com.shinki.store.databinding.ActivityProfileBinding
import com.shinki.store.ui.FooterTab
import com.shinki.store.ui.setupFooter
import com.shinki.store.ui.setupHeader
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val db by lazy { (application as ShinkiApp).database }

    private val avatarFile: File by lazy { File(filesDir, "profile_avatar.jpg") }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(avatarFile).use { output -> input.copyTo(output) }
            }
            binding.profileAvatar.post { loadAvatarFromFile() }
        } catch (_: Exception) {
            Toast.makeText(this, "Не удалось сохранить фото", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.includeHeader.setupHeader(this)
        binding.includeFooter.setupFooter(this, FooterTab.PROFILE)

        binding.profileAvatar.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.profileAvatar.post {
            setupAvatarClip()
            if (avatarFile.exists() && avatarFile.length() > 0L) {
                loadAvatarFromFile()
            }
        }

        binding.btnMyOrders.setOnClickListener {
            Toast.makeText(this, "Мои заказы (демо)", Toast.LENGTH_SHORT).show()
        }

        binding.btnSettings.setOnClickListener {
            Toast.makeText(this, "Настройки (демо)", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    // ИСПРАВЛЕНО: используем setText() вместо .text =
    private fun loadUserData() {
        lifecycleScope.launch {
            val user = db.userDao().getCurrentUser()
            if (user != null) {
                // Правильный способ для AppCompatEditText
                binding.tvUserName.setText(user.fullName)
                binding.tvUserPhone.setText(user.phoneNumber)
                binding.tvUserEmail.setText(user.email)
            } else {
                startActivity(Intent(this@ProfileActivity, LoginActivity::class.java))
                finish()
            }
        }
    }

    // ИСПРАВЛЕНО: logout с правильным Toast
    private fun logout() {
        lifecycleScope.launch {
            db.userDao().logoutAllUsers()
            Toast.makeText(this@ProfileActivity, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@ProfileActivity, LoginActivity::class.java))
            finishAffinity()
        }
    }

    private fun setupAvatarClip() {
        val iv = binding.profileAvatar
        iv.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }
        iv.clipToOutline = true
    }

    private fun loadAvatarFromFile() {
        val w = binding.profileAvatar.width.coerceAtLeast(1)
        val h = binding.profileAvatar.height.coerceAtLeast(1)
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(avatarFile.absolutePath, opts)
        opts.inSampleSize = calculateInSampleSize(opts, w, h)
        opts.inJustDecodeBounds = false
        val bitmap = BitmapFactory.decodeFile(avatarFile.absolutePath, opts)
        if (bitmap == null) {
            applyDefaultAvatar()
            return
        }
        binding.profileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
        binding.profileAvatar.setImageBitmap(bitmap)
    }

    private fun applyDefaultAvatar() {
        binding.profileAvatar.scaleType = ImageView.ScaleType.FIT_CENTER
        binding.profileAvatar.setImageResource(R.drawable.profile_avatar_default)
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}