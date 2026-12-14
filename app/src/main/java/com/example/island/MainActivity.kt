package com.example.island

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.statusText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)

        findViewById<Button>(R.id.overlayPermissionButton).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        findViewById<Button>(R.id.notificationPermissionButton).setOnClickListener {
            if (!notificationAccessEnabled()) {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        startButton.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                status.text = "Сначала разреши отображение поверх других приложений."
                return@setOnClickListener
            }
            if (!notificationAccessEnabled()) {
                status.text = "Сначала включи доступ к уведомлениям."
                return@setOnClickListener
            }
            IslandPrefs.setActive(this, true)
            status.text = "Island запущен и ждёт уведомления."
            updateButtons()
        }

        stopButton.setOnClickListener {
            IslandPrefs.setActive(this, false)
            IslandController.hide(this)
            status.text = "Island остановлен."
            updateButtons()
        }

        findViewById<Button>(R.id.modeIslandButton).setOnClickListener {
            IslandPrefs.setMode(this, "island")
            updateModeButtons()
        }
        findViewById<Button>(R.id.modeCardButton).setOnClickListener {
            IslandPrefs.setMode(this, "card")
            updateModeButtons()
        }

        val widthSeek = findViewById<SeekBar>(R.id.widthSeek)
        widthSeek.progress = IslandPrefs.width(this) - 220
        widthSeek.setOnSeekBarChangeListener(seekListener { value ->
            IslandPrefs.setWidth(this, value + 220)
        })

        val heightSeek = findViewById<SeekBar>(R.id.heightSeek)
        heightSeek.progress = IslandPrefs.height(this) - 64
        heightSeek.setOnSeekBarChangeListener(seekListener { value ->
            IslandPrefs.setHeight(this, value + 64)
        })

        val durationSeek = findViewById<SeekBar>(R.id.durationSeek)
        durationSeek.progress = IslandPrefs.duration(this) - 2
        durationSeek.setOnSeekBarChangeListener(seekListener { value ->
            IslandPrefs.setDuration(this, value + 2)
        })

        findViewById<Switch>(R.id.animationSwitch).apply {
            isChecked = IslandPrefs.animation(this@MainActivity)
            setOnCheckedChangeListener { _, checked ->
                IslandPrefs.setAnimation(this@MainActivity, checked)
            }
        }

        findViewById<Button>(R.id.hideButton).setOnClickListener {
            IslandController.hide(this)
            status.text = "Островок скрыт. Новое уведомление снова покажет его."
        }
        findViewById<Button>(R.id.previewButton).setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                IslandController.show(
                    this, "Пример приложения", "Алексей",
                    "Привет! Как дела? Пойдём сегодня играть?",
                    packageName, null
                )
            } else {
                status.text = "Разреши отображение поверх приложений для предпросмотра."
            }
        }

        updateModeButtons()
        updateButtons()
        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        updateButtons()
    }

    private fun notificationAccessEnabled(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)

    private fun updateStatus() {
        val overlay = Settings.canDrawOverlays(this)
        val notifications = notificationAccessEnabled()
        status.text = "Поверх приложений: ${if (overlay) "ВКЛ" else "ВЫКЛ"}\n" +
            "Доступ к уведомлениям: ${if (notifications) "ВКЛ" else "ВЫКЛ"}"
    }

    private fun updateButtons() {
        val active = IslandPrefs.active(this)
        startButton.isEnabled = !active
        stopButton.isEnabled = active
        startButton.alpha = if (active) 0.5f else 1f
        stopButton.alpha = if (active) 1f else 0.5f
    }

    private fun updateModeButtons() {
        val island = IslandPrefs.mode(this) == "island"
        findViewById<Button>(R.id.modeIslandButton).alpha = if (island) 1f else 0.55f
        findViewById<Button>(R.id.modeCardButton).alpha = if (!island) 1f else 0.55f
    }

    private fun seekListener(onValue: (Int) -> Unit) =
        object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) onValue(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
}
