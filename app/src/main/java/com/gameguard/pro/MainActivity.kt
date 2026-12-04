```kotlin
package com.gameguard.pro

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.VpnService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.app.ActivityManager

/**
 * ============================================================================
 * GAMEGUARD PRO - ÉDITION ROG / GAME SPACE (100% KOTLIN - ~3 Mo compilé)
 * ============================================================================
 */

data class AppItem(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : AppCompatActivity() {

    companion object {
        var allowedGamePackage: String = "com.netease.newspike"
        var isFocusModeActive: Boolean = false
        private const val VPN_REQUEST_CODE = 1001
    }

    private lateinit var statusBadge: TextView
    private lateinit var radarRing: View
    private lateinit var radarCenterTitle: TextView
    private lateinit var radarCenterSub: TextView
    private lateinit var ramValueText: TextView
    private lateinit var ramProgressBar: View
    private lateinit var whatsappStatusBadge: TextView
    private lateinit var whatsappIconView: ImageView
    private lateinit var actionButton: Button
    private lateinit var appSpinner: Spinner

    private var installedApps: List<AppItem> = emptyList()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Barre de statut noire immersive
        window.statusBarColor = Color.parseColor("#070709")
        window.navigationBarColor = Color.parseColor("#070709")

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#070709"))
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(44, 48, 44, 60)
        }

        // ====================================================================
        // 1. EN-TÊTE STYLE E-SPORT
        // ====================================================================
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 32)
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val titleView = TextView(this).apply {
            text = "GAMEGUARD // OS"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.1f
        }

        val subtitleView = TextView(this).apply {
            text = "HYPER-ISOLATION & ANTI-PING"
            textSize = 10f
            setTextColor(Color.parseColor("#EF4444"))
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.15f
        }

        titleCol.addView(titleView)
        titleCol.addView(subtitleView)

        statusBadge = TextView(this).apply {
            text = "● STANDBY"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#A1A1AA"))
            setPadding(28, 12, 28, 12)
            background = createGradientCard("#141419", "#141419", "#27272A", 50f, 3)
        }

        headerRow.addView(titleCol)
        headerRow.addView(statusBadge)
        rootLayout.addView(headerRow)

        // ====================================================================
        // 2. RADAR HUD CIRCULAIRE CENTRAL (ESTHÉTIQUE GAME TURBO)
        // ====================================================================
        val hudContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                420
            ).apply { bottomMargin = 28 }
            background = createGradientCard("#121218", "#0A0A0E", "#27272A", 36f, 3)
        }

        // Anneau néon pulsant
        radarRing = View(this).apply {
            layoutParams = FrameLayout.LayoutParams(300, 300).apply {
                gravity = Gravity.CENTER
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#18EF4444"))
                setStroke(6, Color.parseColor("#EF4444"))
            }
        }
        startPulseAnimation(radarRing)

        // Texte au centre du radar
        val radarTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER }
        }

        radarCenterTitle = TextView(this).apply {
            text = "PRÊT"
            textSize = 26f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
        }

        radarCenterSub = TextView(this).apply {
            text = "AUCUNE RESTRICTION"
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#A1A1AA"))
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }

        radarTextCol.addView(radarCenterTitle)
        radarTextCol.addView(radarCenterSub)

        hudContainer.addView(radarRing)
        hudContainer.addView(radarTextCol)
        rootLayout.addView(hudContainer)

        // ====================================================================
        // 3. MONITEUR RAM RÉEL EN DIRECT
        // ====================================================================
        val ramCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 28)
            background = createGradientCard("#121217", "#0E0E12", "#27272A", 28f, 2)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val ramHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val ramTitle = TextView(this).apply {
            text = "MÉMOIRE VIVE (RAM) DISPONIBLE"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#A1A1AA"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        ramValueText = TextView(this).apply {
            text = "Calcul..."
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#10B981"))
        }

        ramHeader.addView(ramTitle)
        ramHeader.addView(ramValueText)

        // Barre de progression RAM
        val progressBg = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 14).apply {
                topMargin = 16
            }
            background = createGradientCard("#1F1F26", "#1F1F26", "#1F1F26", 20f, 0)
        }

        ramProgressBar = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(250, LinearLayout.LayoutParams.MATCH_PARENT)
            background = createGradientCard("#10B981", "#059669", "#10B981", 20f, 0)
        }
        progressBg.addView(ramProgressBar)

        ramCard.addView(ramHeader)
        ramCard.addView(progressBg)
        rootLayout.addView(ramCard)

        // ====================================================================
        // 4. SÉLECTEUR DE JEU AVEC VRAIES ICÔNES ANDROID
        // ====================================================================
        val gameCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 32, 36, 32)
            background = createGradientCard("#14141A", "#0F0F14", "#3F3F46", 28f, 3)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
        }

        val gameLabel = TextView(this).apply {
            text = "CIBLE UNIQUE AUTORISÉE (WHITELIST)"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#EF4444"))
            letterSpacing = 0.08f
            setPadding(0, 0, 0, 16)
        }

        appSpinner = Spinner(this).apply {
            background = createGradientCard("#1C1C24", "#18181F", "#3F3F46", 22f, 2)
            setPadding(20, 16, 20, 16)
        }

        gameCard.addView(gameLabel)
        gameCard.addView(appSpinner)
        rootLayout.addView(gameCard)

        loadInstalledGamesWithIcons()

        // ====================================================================
        // 5. STATUT PARE-FEU WHATSAPP & SYSTÈME (AVEC VRAIE ICÔNE WHATSAPP)
        // ====================================================================
        val rulesCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 32, 36, 32)
            background = createGradientCard("#121217", "#0E0E12", "#27272A", 28f, 2)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 36 }
        }

        // Ligne WhatsApp
        val waRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        whatsappIconView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(68, 68).apply { rightMargin = 24 }
            setImageDrawable(getAppIconOrDefault("com.whatsapp"))
        }

        val waTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val waTitle = TextView(this).apply {
            text = "WhatsApp & Apps Fond"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }

        val waSub = TextView(this).apply {
            text = "Blocage paquets réseau entrants"
            textSize = 11f
            setTextColor(Color.parseColor("#71717A"))
        }

        waTextCol.addView(waTitle)
        waTextCol.addView(waSub)

        whatsappStatusBadge = TextView(this).apply {
            text = "LIBRE"
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F59E0B"))
            setPadding(22, 10, 22, 10)
            background = createGradientCard("#27272A", "#1F1F23", "#3F3F46", 16f, 2)
        }

        waRow.addView(whatsappIconView)
        waRow.addView(waTextCol)
        waRow.addView(whatsappStatusBadge)
        rulesCard.addView(waRow)

        rootLayout.addView(rulesCard)

        // ====================================================================
        // 6. BOUTON D'ACTION DÉGRADÉ GAMING
        // ====================================================================
        actionButton = Button(this).apply {
            text = "⚡ ACTIVER ISOLATION & JOUER"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.06f
            setPadding(32, 42, 32, 42)
            elevation = 16f
            background = createGradientCard("#EF4444", "#B91C1C", "#FCA5A5", 30f, 3)
            setOnClickListener { toggleGameFocusMode() }
        }
        rootLayout.addView(actionButton)

        // ====================================================================
        // 7. BOUTON PERMISSIONS DISCRET
        // ====================================================================
        val permButton = TextView(this).apply {
            text = "⚙ Autoriser le contrôle d'arrière-plan Android"
            textSize = 12f
            setTextColor(Color.parseColor("#71717A"))
            gravity = Gravity.CENTER
            setPadding(0, 36, 0, 12)
            setOnClickListener {
                if (!hasUsageStatsPermission()) {
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                } else {
                    Toast.makeText(this@MainActivity, "Système déjà configuré !", Toast.LENGTH_SHORT).show()
                }
            }
        }
        rootLayout.addView(permButton)

        scrollView.addView(rootLayout)
        setContentView(scrollView)

        startRamMonitor()
    }

    /**
     * Crée un fond avec dégradé diagonal et bordure lumineuse
     */
    private fun createGradientCard(
        topColor: String,
        bottomColor: String,
        strokeColor: String,
        radius: Float,
        strokeWidth: Int
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor(topColor), Color.parseColor(bottomColor))
        ).apply {
            cornerRadius = radius
            if (strokeWidth > 0) {
                setStroke(strokeWidth, Color.parseColor(strokeColor))
            }
        }
    }

    /**
     * Animation de pulsation douce pour le radar central
     */
    private fun startPulseAnimation(view: View) {
        val pulse = AlphaAnimation(1.0f, 0.35f).apply {
            duration = 1200
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
        view.startAnimation(pulse)
    }

    /**
     * Lit la vraie RAM libre du téléphone toutes les 2 secondes
     */
    private fun startRamMonitor() {
        val runnable = object : Runnable {
            override fun run() {
                val actManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val memInfo = ActivityManager.MemoryInfo()
                actManager.getMemoryInfo(memInfo)

                val availMB = memInfo.availMem / (1024 * 1024)
                val totalMB = memInfo.totalMem / (1024 * 1024)
                ramValueText.text = "$availMB Mo / $totalMB Mo"

                val ratio = (availMB.toFloat() / totalMB.toFloat()).coerceIn(0.1f, 1.0f)
                val params = ramProgressBar.layoutParams
                params.width = (700 * ratio).toInt()
                ramProgressBar.layoutParams = params

                handler.postDelayed(this, 2000)
            }
        }
        handler.post(runnable)
    }

    private fun getAppIconOrDefault(pkg: String): Drawable {
        return try {
            packageManager.getApplicationIcon(pkg)
        } catch (e: Exception) {
            packageManager.defaultActivityIcon
        }
    }

    /**
     * Charge les jeux installés avec leurs vraies icônes dans le menu déroulant
     */
    private fun loadInstalledGamesWithIcons() {
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val appList = mutableListOf<AppItem>()

        for (appInfo in packages) {
            if (pm.getLaunchIntentForPackage(appInfo.packageName) != null && appInfo.packageName != packageName) {
                val appName = pm.getApplicationLabel(appInfo).toString()
                val appIcon = pm.getApplicationIcon(appInfo)
                appList.add(AppItem(appName, appInfo.packageName, appIcon))
            }
        }

        appList.sortBy { it.name }
        val bsIndex = appList.indexOfFirst {
            it.packageName.contains("newspike") || it.name.contains("Blood Strike", true)
        }
        if (bsIndex > 0) {
            val bs = appList.removeAt(bsIndex)
            appList.add(0, bs)
        }

        installedApps = appList

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = installedApps.size
            override fun getItem(position: Int): Any = installedApps[position]
            override fun getItemId(position: Int): Long = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val item = installedApps[position]
                val row = LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(16, 14, 16, 14)
                    setBackgroundColor(Color.parseColor("#18181F"))
                }

                val iconView = ImageView(this@MainActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(72, 72).apply { rightMargin = 24 }
                    setImageDrawable(item.icon)
                }

                val nameView = TextView(this@MainActivity).apply {
                    text = item.name
                    textSize = 15f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.WHITE)
                }

                row.addView(iconView)
                row.addView(nameView)
                return row
            }
        }
        appSpinner.adapter = adapter
    }

    private fun toggleGameFocusMode() {
        if (!isFocusModeActive) {
            if (installedApps.isEmpty()) return
            val selectedApp = installedApps[appSpinner.selectedItemPosition]
            allowedGamePackage = selectedApp.packageName

            val vpnIntent = VpnService.prepare(this)
            if (vpnIntent != null) {
                startActivityForResult(vpnIntent, VPN_REQUEST_CODE)
            } else {
                onActivityResult(VPN_REQUEST_CODE, RESULT_OK, null)
            }
        } else {
            val stopIntent = Intent(this, GameFirewallVpnService::class.java).apply {
                action = "STOP_VPN"
            }
            startService(stopIntent)
            isFocusModeActive = false
            updateUI()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == VPN_REQUEST_CODE && resultCode == RESULT_OK) {
            val vpnServiceIntent = Intent(this, GameFirewallVpnService::class.java).apply {
                action = "START_VPN"
                putExtra("ALLOWED_PACKAGE", allowedGamePackage)
            }
            startService(vpnServiceIntent)

            isFocusModeActive = true
            updateUI()

            val launchIntent = packageManager.getLaunchIntentForPackage(allowedGamePackage)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(laun
