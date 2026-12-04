package com.mobixicons.app

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import android.content.pm.ShortcutInfo
import android.graphics.drawable.Icon
import android.content.pm.ShortcutManager
import android.widget.Toast
import android.os.Build

data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MobixiconsApp()
        }
    }

    @Composable
    fun MobixiconsApp() {
        var selectedPage by remember { mutableStateOf("خانه") }
        var apps by remember { mutableStateOf(emptyList<InstalledApp>()) }
        var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }
        var iconUri by remember { mutableStateOf<Uri?>(null) }
        var customName by remember { mutableStateOf("") }
        var showEditor by remember { mutableStateOf(false) }

        val imagePicker = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            iconUri = uri
        }

        fun loadApps() {
            val intent = Intent(Intent.ACTION_MAIN, null)
            intent.addCategory(Intent.CATEGORY_LAUNCHER)
            val results = packageManager.queryIntentActivities(intent, 0)
            apps = results.map {
                InstalledApp(
                    it.loadLabel(packageManager).toString(),
                    it.activityInfo.packageName,
                    it.loadIcon(packageManager)
                )
            }.distinctBy { it.packageName }.sortedBy { it.name }
        }

        LaunchedEffect(Unit) { loadApps() }

        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFEAF5FF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        "Mobixicons",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1766A5)
                    )

                    Spacer(Modifier.height(16.dp))

                    when (selectedPage) {
                        "خانه" -> {
                            Text("آیکون برنامه‌هات رو به دلخواه تغییر بده!",
                                fontSize = 20.sp,
                                color = Color(0xFF174B75))
                            Spacer(Modifier.height(18.dp))
                            Button(onClick = {
                                selectedPage = "برنامه‌ها"
                                loadApps()
                            }) { Text("ساخت آیکون جدید") }

                            Button(onClick = { selectedPage = "آیکون‌های من" }) {
                                Text("آیکون‌های من")
                            }
