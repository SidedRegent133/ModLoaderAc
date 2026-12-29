// language: Kotlin | file: MainActivity.kt | runtime: Android 8+ arm64, root via su (Magisk) | target: runs bundled injector as root on a user-selected .so
package com.example.soinjector

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.io.File

class MainActivity : Activity() {
    private lateinit var pidField: EditText
    private lateinit var modSpinner: Spinner
    private lateinit var status: TextView
    private var modFiles: List<File> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        pidField = EditText(this).apply {
            hint = "target pid"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        modSpinner = Spinner(this)
        val refresh = Button(this).apply {
            text = "rescan mods"
            setOnClickListener { refreshMods() }
        }
        val go = Button(this).apply {
            text = "inject selected"
            setOnClickListener { inject() }
        }
        status = TextView(this).apply { gravity = Gravity.START }
        listOf(pidField, modSpinner, refresh, go, status).forEach { root.addView(it) }
        setContentView(root)
        refreshMods()
    }

    private fun refreshMods() {
        modFiles = File(MODS_DIR).listFiles { f -> f.isFile && f.name.endsWith(".so") }
            ?.sortedBy { it.name }
            ?: emptyList()
        val labels = if (modFiles.isEmpty()) {
            listOf("no .so in $MODS_DIR")
        } else {
            modFiles.map { "${it.name} (${it.length() / 1024 / 1024} MB)" }
        }
        modSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        status.text = if (modFiles.isEmpty()) "push .so files to $MODS_DIR" else "${modFiles.size} mod(s) found"
    }

    private fun injectorBinary(): File {
        val out = File(filesDir, "injector")
        if (!out.exists() || out.length() == 0L) {
            assets.open("injector").use { input ->
                out.outputStream().use { input.copyTo(it) }
            }
            out.setExecutable(true, false)
        }
        return out
    }

    private fun inject() {
        val pid = pidField.text.toString().trim()
        val index = modSpinner.selectedItemPosition
        if (!pid.matches(Regex("\\d{1,7}"))) {
            status.text = "bad pid"
            return
        }
        if (modFiles.isEmpty() || index !in modFiles.indices) {
            status.text = "no mod selected"
            return
        }
        val path = modFiles[index].absolutePath
        if (path.any { it == '"' || it == ' ' }) {
            status.text = "path has spaces or quotes, rename the file"
            return
        }
        val bin = injectorBinary().absolutePath
        status.text = "injecting ${modFiles[index].name} into $pid..."
        Thread {
            val proc = ProcessBuilder("su", "-c", "\"$bin\" $pid \"$path\"")
                .redirectErrorStream(true)
                .start()
            val out = proc.inputStream.bufferedReader().readText()
            val code = proc.waitFor()
            runOnUiThread { status.text = "exit $code\n$out" }
        }.start()
    }

    private companion object {
        const val MODS_DIR = "/data/local/tmp/mods"
    }
}
