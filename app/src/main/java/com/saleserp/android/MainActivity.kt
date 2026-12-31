package com.saleserp.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.saleserp.android.data.local.AppDatabase
import com.saleserp.android.data.prefs.MasterIpSettingsStore
import com.saleserp.android.sync.LanSyncWorker
import com.saleserp.android.ui.MasterIpSettingsScreen
import com.saleserp.android.ui.PosOfflineScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanSyncWorker.schedulePeriodic(applicationContext)

        val db = AppDatabase.getInstance(applicationContext)
        val settingsStore = MasterIpSettingsStore(applicationContext)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    var tab by remember { mutableIntStateOf(0) }
                    val pendingCount by db.syncOutboxDao().observePendingCount().collectAsState(initial = 0)

                    Scaffold(
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = tab == 0,
                                    onClick = { tab = 0 },
                                    icon = { Text("POS") },
                                    label = { Text("نقطة البيع") }
                                )
                                NavigationBarItem(
                                    selected = tab == 1,
                                    onClick = { tab = 1 },
                                    icon = { Text("IP") },
                                    label = { Text("إعدادات الماستر ($pendingCount)") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            if (tab == 0) {
                                PosOfflineScreen(db = db)
                            } else {
                                MasterIpSettingsScreen(
                                    pendingCount = pendingCount,
                                    settingsStore = settingsStore
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}