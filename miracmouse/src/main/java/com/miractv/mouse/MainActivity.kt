package com.miractv.mouse

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        val title = TextView(this).apply {
            text = "MIRAÇ MOUSE"
            textSize = 28f
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "PS3 kumandasını telefon genelinde fare gibi kullan.\n\nSol analog: İmleç\nX: Tıkla\nO: Geri\nÜçgen: Ana ekran\n\nİlk kullanımda aşağıdaki düğmeyle Erişilebilirlik ayarlarını aç ve Miraç Mouse hizmetini etkinleştir."
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val settings = Button(this).apply {
            text = "ERİŞİLEBİLİRLİĞİ ETKİNLEŞTİR"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val done = Button(this).apply {
            text = "TAMAM"
            setOnClickListener { finish() }
        }
        root.addView(title)
        root.addView(info)
        root.addView(settings)
        root.addView(done)
        setContentView(root)
    }
}
