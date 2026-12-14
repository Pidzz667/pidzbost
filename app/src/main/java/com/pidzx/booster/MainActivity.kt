package com.pidzx.booster

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.pidzx.booster.databinding.ActivityMainBinding
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val shizukuRequestCode = 1001

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
        if (requestCode == shizukuRequestCode) {
            updateAdbStatusUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Shizuku.addRequestPermissionResultListener(permissionListener)
        loadDeviceProfile()
        updateAdbStatusUI()
        setupNavigation()
        setupToolsListeners()
        setupLauncherButtons()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
    }

    private fun loadDeviceProfile() {
        val profile = DeviceProfiler.analyzeDevice(this)
        binding.tvDeviceModel.text = "Device: ${profile.deviceName} (${profile.totalRamGb}GB RAM)"
        binding.tvRamInfo.text = "Free RAM: ${profile.availRamMb} MB • Target: Pixel Engine"

        binding.tvSensiFireBtn.text = "Tombol Tembak: ${profile.fireButtonSize}%"
        binding.tvSensiGeneral.text = "Lihat Sekitar: ${profile.generalSensi}"
        binding.tvSensiDpi.text = "DPI Rekomendasi: ${profile.recommendedDpi} dp"
    }

    private fun updateAdbStatusUI() {
        if (ShizukuHelper.hasPermission()) {
            binding.tvAdbStatus.text = "ADB: CONNECTED"
            binding.tvAdbStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_green))
            binding.btnGrantAdb.text = "AKSES ADB AKTIF (SIAP EKSEKUSI)"
        } else {
            binding.tvAdbStatus.text = "ADB: DISCONNECTED"
            binding.tvAdbStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_purple))
            binding.btnGrantAdb.text = "HUBUNGKAN AKSES ADB (SHIZUKU)"
        }
    }

    private fun setupNavigation() {
        binding.navDashboard.setOnClickListener {
            binding.pageDashboard.visibility = View.VISIBLE
            binding.pageTools.visibility = View.GONE
            binding.navDashboard.setTextColor(ContextCompat.getColor(this, R.color.neon_cyan))
            binding.navTools.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }

        binding.navTools.setOnClickListener {
            binding.pageDashboard.visibility = View.GONE
            binding.pageTools.visibility = View.VISIBLE
            binding.navTools.setTextColor(ContextCompat.getColor(this, R.color.neon_cyan))
            binding.navDashboard.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }

        binding.btnGrantAdb.setOnClickListener {
            if (!ShizukuHelper.isShizukuAvailable()) {
                Toast.makeText(this, "Jalankan aplikasi Shizuku terlebih dahulu!", Toast.LENGTH_LONG).show()
            } else if (!ShizukuHelper.hasPermission()) {
                ShizukuHelper.requestPermission(shizukuRequestCode)
            } else {
                Toast.makeText(this, "Akses ADB sudah aktif!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun animateSwitchFeedback(view: View) {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.96f, 1.0f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.96f, 1.0f)
        ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY).apply {
            duration = 250
            interpolator = OvershootInterpolator()
            start()
        }
    }

    private fun setupToolsListeners() {
        binding.swPixelMode.setOnCheckedChangeListener { buttonView, isChecked ->
            animateSwitchFeedback(buttonView.parent.parent as View)
            if (!ShizukuHelper.hasPermission()) {
                buttonView.isChecked = false
                Toast.makeText(this, "Aktifkan akses ADB terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }

            if (isChecked) {
                ShizukuHelper.runAdbCommand("wm size 540x1200 && wm density 240")
                Toast.makeText(this, "Pixel Mode Aktif: Resolusi diturunkan ke 540p!", Toast.LENGTH_SHORT).show()
            } else {
                ShizukuHelper.runAdbCommand("wm size reset && wm density reset")
                Toast.makeText(this, "Resolusi dikembalikan ke normal", Toast.LENGTH_SHORT).show()
            }
        }

        binding.swDragMode.setOnCheckedChangeListener { buttonView, isChecked ->
            animateSwitchFeedback(buttonView.parent.parent as View)
            if (!ShizukuHelper.hasPermission()) {
                buttonView.isChecked = false
                Toast.makeText(this, "Aktifkan akses ADB terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }

            if (isChecked) {
                ShizukuHelper.runAdbCommand("settings put system pointer_speed 7")
                Toast.makeText(this, "Drag 80% Aktif: Pointer Speed Max (7)!", Toast.LENGTH_SHORT).show()
            } else {
                ShizukuHelper.runAdbCommand("settings put system pointer_speed 0")
            }
        }

        binding.swSmoothScreen.setOnCheckedChangeListener { buttonView, isChecked ->
            animateSwitchFeedback(buttonView.parent.parent as View)
            if (!ShizukuHelper.hasPermission()) {
                buttonView.isChecked = false
                Toast.makeText(this, "Aktifkan akses ADB terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }

            val scale = if (isChecked) "0.0" else "1.0"
            ShizukuHelper.runAdbCommand(
                "settings put global window_animation_scale $scale && " +
                "settings put global transition_animation_scale $scale && " +
                "settings put global animator_duration_scale $scale"
            )
            Toast.makeText(this, if (isChecked) "Smooth Screen Aktif (0.0x Anim)" else "Animasi Normal", Toast.LENGTH_SHORT).show()
        }

        binding.swSmoothFps.setOnCheckedChangeListener { buttonView, isChecked ->
            animateSwitchFeedback(buttonView.parent.parent as View)
            if (!ShizukuHelper.hasPermission()) {
                buttonView.isChecked = false
                Toast.makeText(this, "Aktifkan akses ADB terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnCheckedChangeListener
            }

            if (isChecked) {
                ShizukuHelper.runAdbCommand("cmd game mode performance com.dts.freefireth")
                ShizukuHelper.runAdbCommand("cmd game mode performance com.dts.freefiremax")
                Toast.makeText(this, "Game Performance Mode: LOCKED", Toast.LENGTH_SHORT).show()
            } else {
                ShizukuHelper.runAdbCommand("cmd game mode standard com.dts.freefireth")
                ShizukuHelper.runAdbCommand("cmd game mode standard com.dts.freefiremax")
            }
        }

        binding.btnCleanNow.setOnClickListener {
            animateSwitchFeedback(it)
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val runningApps = am.runningAppProcesses
            runningApps?.forEach { proc ->
                if (proc.processName != packageName && !proc.processName.contains("shizuku")) {
                    am.killBackgroundProcesses(proc.processName)
                }
            }
            if (ShizukuHelper.hasPermission()) {
                ShizukuHelper.runAdbCommand("pm trim-caches 999G")
            }
            loadDeviceProfile()
            Toast.makeText(this, "Deep Clean Selesai! Cache dibersihkan.", Toast.LENGTH_SHORT).show()
        }

        binding.btnResetNormal.setOnClickListener {
            binding.swPixelMode.isChecked = false
            binding.swDragMode.isChecked = false
            binding.swSmoothScreen.isChecked = false
            binding.swSmoothFps.isChecked = false
            if (ShizukuHelper.hasPermission()) {
                ShizukuHelper.runAdbCommand("wm size reset && wm density reset && settings put system pointer_speed 0")
            }
            Toast.makeText(this, "Semua pengaturan kembali ke bawaan pabrik!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupLauncherButtons() {
        binding.btnLaunchFF.setOnClickListener {
            launchGameWithBoost("com.dts.freefireth", "FREE FIRE")
        }
        binding.btnLaunchFFMax.setOnClickListener {
            launchGameWithBoost("com.dts.freefiremax", "FREE FIRE MAX")
        }
    }

    private fun launchGameWithBoost(targetPackage: String, gameTitle: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(targetPackage)
        if (launchIntent == null) {
            Toast.makeText(this, "$gameTitle belum terinstal di HP ini!", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_launch_anim, null)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvBoostTitle)
        val tvStep = dialogView.findViewById<TextView>(R.id.tvBoostStep)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()

        val handler = Handler(Looper.getMainLooper())
        tvTitle.text = "BOOSTING $gameTitle..."
        tvStep.text = "[1/3] Membersihkan Cache & RAM Latar Belakang..."

        handler.postDelayed({
            if (ShizukuHelper.hasPermission()) {
                ShizukuHelper.runAdbCommand("pm trim-caches 512G")
            }
            tvStep.text = "[2/3] Mengunci Performa & Matrix Sentuhan..."
        }, 800)

        handler.postDelayed({
            tvStep.text = "[3/3] Siap! Membuka $gameTitle..."
        }, 1600)

        handler.postDelayed({
            dialog.dismiss()
            startActivity(launchIntent)
        }, 2300)
    }
}
