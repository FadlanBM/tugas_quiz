package com.example.studi_kasus

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val runner = findViewById<EditText>(R.id.runner)
        val target = findViewById<EditText>(R.id.target)
        findViewById<Button>(R.id.open_map).setOnClickListener {
            val name = runner.text.toString().trim().ifEmpty { getString(R.string.default_runner) }
            val distance = target.text.toString().toDoubleOrNull()?.takeIf { it > 0 } ?: 1.0
            startActivity(Intent(this, MapActivity::class.java).apply {
                putExtra(MapActivity.EXTRA_RUNNER, name)
                putExtra(MapActivity.EXTRA_TARGET_KM, distance)
            })
        }
    }
}