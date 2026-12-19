package com.glowteddy.rootmanager

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val ink = 0xFF172033.toInt()
    private val muted = 0xFF65738A.toInt()
    private val teal = 0xFF087F73.toInt()
    private val page = 0xFFF3F6FA.toInt()
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildDashboard()
    }

    private fun buildDashboard() {
        val scroll = ScrollView(this).apply { setBackgroundColor(page) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)

        text("ROOT TEMPORAL MANAGER", 13, teal, true)
        text("Control y mantenimiento", 27, ink, true)
        text("Herramientas ADB, inventario de aplicaciones y diagnóstico. Las acciones avanzadas requieren autorización explícita.", 14, muted)
        section("Conexión ADB")
        text("Activa las Opciones de desarrollador y Depuración USB o Depuración inalámbrica en Android. Esta primera versión te guía; todavía no establece una sesión ADB por sí sola.", 14, muted)
        action("Abrir opciones de desarrollador") { openSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) }
        action("Abrir ajustes de Android") { openSettings(Settings.ACTION_SETTINGS) }

        section("Perfiles de rendimiento")
        text("Estos perfiles son informativos en esta versión. Android protege los controles internos de CPU y no se forzarán frecuencias ni gobernadores.", 14, muted)
        action("Ahorro de batería") { showMessage("Perfil Ahorro: prioriza autonomía. El módulo de ajustes autorizados se incorporará después.") }
        action("Equilibrado") { showMessage("Perfil Equilibrado: recomendado para uso diario.") }
        action("Performance") { showMessage("Perfil Performance: prioriza respuesta sin forzar hardware ni elevar temperatura.") }

        section("Aplicaciones instaladas")
        action("Analizar aplicaciones") { showApplications() }
        text("La eliminación para el usuario se añadirá mediante un servicio ADB autorizado. No se borrarán paquetes automáticamente.", 13, muted)
    }

    private fun showApplications() {
        content.removeAllViews()
        text("Inventario de aplicaciones", 24, ink, true)
        text("Pulsa una aplicación para abrir su ficha de Android. Las aplicaciones del sistema se identifican, pero no se desinstalan desde esta versión.", 14, muted)
        action("Volver al panel") { buildDashboard() }
        val apps = packageManager.getInstalledApplications(0)
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        text("Encontradas: ${apps.size}", 13, teal, true)
        apps.forEach { info ->
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = packageManager.getApplicationLabel(info).toString()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setBackgroundColor(0xFFFFFFFF.toInt())
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${info.packageName}")
                    }
                    startActivity(intent)
                }
            }
            row.addView(TextView(this).apply {
                text = label + if (isSystem) "  •  Sistema" else "  •  Usuario"
                textSize = 15f
                setTextColor(ink)
            })
            row.addView(TextView(this).apply {
                text = info.packageName
                textSize = 11f
                setTextColor(muted)
            })
            content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
        }
    }

    private fun section(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 19f
            setTextColor(ink)
            setPadding(0, dp(24), 0, dp(8))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) {
        content.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(6))
        })
    }

    private fun action(label: String, run: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            backgroundTintList = android.content.res.ColorStateList.valueOf(teal)
            setOnClickListener { run() }
        }
        content.addView(button, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(5)
            bottomMargin = dp(5)
        })
    }

    private fun openSettings(action: String) {
        try { startActivity(Intent(action)) }
        catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
