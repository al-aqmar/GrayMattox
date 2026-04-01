package com.projectOne.grayMattox

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.provider.Settings

class BlockListActivity : AppCompatActivity() {

    private lateinit var adapter: BlockListAdapter
    private lateinit var btnToggleService: Button
    private var serviceRunning = false

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_block_list)

        btnToggleService = findViewById(R.id.btnToggleService)
        val rvApps = findViewById<RecyclerView>(R.id.rvApps)

        val apps = getInstalledApps()

        adapter = BlockListAdapter(apps) { app, isChecked ->
            if (isChecked) {
                BlockedAppsManager.blockApp(this, app.packageName)
            } else {
                BlockedAppsManager.unblockApp(this, app.packageName)
            }
        }

        adapter.setBlockedPackages(BlockedAppsManager.getBlockedApps(this))

        rvApps.layoutManager = LinearLayoutManager(this)
        rvApps.adapter = adapter

        btnToggleService.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                toggleService()
            }
        }
    }

    private fun toggleService() {
        if (serviceRunning) {
            stopService(Intent(this, AppBlockerService::class.java))
            serviceRunning = false
            btnToggleService.text = "Start Blocker Service"
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(Intent(this, AppBlockerService::class.java))
            }
            serviceRunning = true
            btnToggleService.text = "Stop Blocker Service"
        }
    }

    private fun getInstalledApps(): List<AppInfo> {
        val pm = packageManager
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { app ->
                pm.getLaunchIntentForPackage(app.packageName) != null &&
                        app.packageName != packageName
            }
            .map { app ->
                AppInfo(
                    packageName = app.packageName,
                    appName = pm.getApplicationLabel(app).toString(),
                    icon = pm.getApplicationIcon(app.packageName)
                )
            }
            .sortedBy { it.appName }
    }
}