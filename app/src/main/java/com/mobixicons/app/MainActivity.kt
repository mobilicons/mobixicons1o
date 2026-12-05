package com.mobixicons.app

import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

data class InstalledApp(
    val name: String,
    val packageName: String,
    val icon: Drawable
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

        val storage = remember { IconStorage(this@MainActivity) }

        var page by remember { mutableStateOf("خانه") }
        var apps by remember { mutableStateOf(emptyList<InstalledApp>()) }
        var savedIcons by remember { mutableStateOf(storage.getIcons()) }

        var selectedApp by remember { mutableStateOf<InstalledApp?>(null) }
        var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
        var customName by remember { mutableStateOf("") }
        var searchText by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }

        val blue = Color(0xFF287BB8)
        val background = Color(0xFFEAF6FF)

        fun loadApps() {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            apps = packageManager.queryIntentActivities(intent, 0)
                .map {
                    InstalledApp(
                        it.loadLabel(packageManager).toString(),
                        it.activityInfo.packageName,
                        it.loadIcon(packageManager)
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { it.name.lowercase() }
        }

        fun refreshIcons() {
            savedIcons = storage.getIcons()
        }

        fun showMessage(message: String) {
            Toast.makeText(
                this@MainActivity,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }

        val imagePicker = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            if (uri != null) {
                try {
                    selectedBitmap =
                        contentResolver.openInputStream(uri).use {
                            BitmapFactory.decodeStream(it)
                        }
                        if (selectedBitmap == null) {
                        showMessage("تصویر قابل خواندن نیست")
                    }
                } catch (e: Exception) {
                    showMessage("خطا در باز کردن تصویر")
                }
            }
        }

        fun createCustomShortcut() {
            val app = selectedApp ?: return

            try {
                if (Build.VERSION.SDK_INT < 26) {
                    showMessage("این قابلیت به اندروید ۸ یا بالاتر نیاز دارد")
                    return
                }

                val manager =
                    getSystemService(ShortcutManager::class.java)

                if (!manager.isRequestPinShortcutSupported) {
                    showMessage("لانچر دستگاه از ساخت میانبر پشتیبانی نمی‌کند")
                    return
                }

                val launchIntent =
                    packageManager.getLaunchIntentForPackage(app.packageName)

                if (launchIntent == null) {
                    showMessage("برنامه قابل اجرا نیست")
                    return
                }

                val bitmap = selectedBitmap

                if (bitmap != null) {
                    storage.saveIcon(
                        bitmap,
                        app.name,
                        app.packageName
                    )
                    refreshIcons()
                }

                val shortcutIcon = if (bitmap != null) {
                    Icon.createWithBitmap(bitmap)
                } else {
                    Icon.createWithDrawable(app.icon)
                }

                val shortcut = ShortcutInfo.Builder(
                    this@MainActivity,
                    "mobix_${app.packageName}_${System.currentTimeMillis()}"
                )
                    .setShortLabel(customName.take(40))
                    .setIcon(shortcutIcon)
                    .setIntent(launchIntent)
                    .build()

                val accepted = manager.requestPinShortcut(
                    shortcut,
                    null
                )

                if (accepted) {
                    showMessage("درخواست ساخت میانبر ارسال شد؛ آن را در لانچر تأیید کن")
                } else {
                    showMessage("ساخت میانبر توسط لانچر پشتیبانی نمی‌شود")
                }

                selectedApp = null
                selectedBitmap = null

            } catch (e: Exception) {
                showMessage("خطا در ساخت میانبر")
            }
        }

        MaterialTheme {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = background
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF7FCFF),
                                    Color(0xFFDCEFFF),
                                    Color(0xFFEAF6FF)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {

                    Text(
                        "✦ Mobixicons",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF246FA7)
                    )

                    Text(
                        "دنیای آیکون‌های اختصاصی تو",
                        color = Color(0xFF6289A8),
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    when (page) {

                        "خانه" -> {

                            GlassCard {
                                Text(
                                    "آیکون برنامه‌هات رو به سلیقه خودت بساز!",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = blue
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "سفارشی‌سازی سریع و آسان",
                                    color = Color(0xFF6689A5)
                                )

                                Spacer(Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        loadApps()
                                        page = "برنامه‌ها"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("＋ ساخت آیکون جدید")
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            val homeItems = listOf(
                                "آیکون‌های من",
                                "برنامه‌های نصب‌شده",
                                "دسته‌بندی برنامه‌ها",
                                "جست‌وجو",
                                "تنظیمات",
                                "راهنمای استفاده"
                            )

                            homeItems.forEach { item ->

                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            page = item
                                            if (
                                                item == "برنامه‌های نصب‌شده" ||
                                                item == "جست‌وجو" ||
                                                item == "دسته‌بندی برنامه‌ها"
                                            ) {
                                                loadApps()
                                            }
                                        }
                                ) {
                                    Text(
                                        "✧  $item",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = blue
                                    )
                                }
                            }
                        }

                        "برنامه‌ها" -> {

                            Text(
                                "برنامه‌های نصب‌شده",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = blue
                            )

                            Spacer(Modifier.height(10.dp))

                            LazyColumn {
                                items(apps, key = { it.packageName }) { app ->

                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                selectedApp = app
                                                customName = app.name
                                                selectedBitmap = null
                                                }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    app.name,
                                                    color = blue,
                                                    fontWeight = FontWeight.Bold
                                                )

                                                Text(
                                                    app.packageName,
                                                    fontSize = 10.sp,
                                                    color = Color.Gray
                                                )
                                            }

                                            Text(
                                                "انتخاب ←",
                                                color = blue
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "جست‌وجو" -> {

                            Text(
                                "جست‌وجوی برنامه",
                                fontSize = 21.sp,
                                color = blue
                            )

                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("نام برنامه یا Package Name")
                                },
                                singleLine = true
                            )

                            LazyColumn {
                                items(
                                    apps.filter {
                                        it.name.contains(searchText, true) ||
                                        it.packageName.contains(searchText, true)
                                    },
                                    key = { it.packageName }
                                ) { app ->

                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                selectedApp = app
                                                customName = app.name
                                            }
                                    ) {
                                        Text(
                                            app.name,
                                            color = blue
                                        )
                                    }
                                }
                            }
                        }

                        "دسته‌بندی برنامه‌ها" -> {

                            Text(
                                "دسته‌بندی برنامه‌ها",
                                fontSize = 21.sp,
                                color = blue
                            )

                            LazyColumn {
                                items(AppCategories.all()) { category ->
                                    GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                selectedCategory = category
                                            }
                                    ) {
                                        Text(
                                            category.title,
                                            color = blue
                                        )
                                    }
                                }

                                if (selectedCategory != null) {
                                    item {
                                        Text(
                                            "برنامه‌های این دسته:",
                                            color = blue
                                        )
                                    }

                                    items(
                                        apps.filter {
                                            AppCategories.detect(it) == selectedCategory
                                        }
                                    ) { app ->
                                        Text(
                                            app.name,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedApp = app
                                                    customName = app.name
                                                }
                                                .padding(12.dp),
                                            color = blue
                                        )
                                    }
                                }
                            }
                        }

                        "آیکون‌های من" -> {

                            Text(
                                "آیکون‌های ذخیره‌شده",
                                fontSize = 21.sp,
                                color = blue
                            )

                            if (savedIcons.isEmpty()) {
                                Text(
                                    "هنوز آیکونی ذخیره نکرده‌ای.",
                                    modifier = Modifier.padding(16.dp),
                                    color = Color.Gray
                                )
                            } else {

                                LazyColumn {
                                    items(
                                        savedIcons,
                                        key = { it.id }
                                    ) { icon ->

                                        GlassCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Text(
                                                icon.appName,
                                                color = blue,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                icon.packageName,
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                            GlassCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable {
                                                selectedCategory = category
                                            }
                                    ) {
                                        Text(
                                            category.title,
                                            color = blue
                                        )
                                    }
                                }

                                if (selectedCategory != null) {
                                    item {
                                        Text(
                                            "برنامه‌های این دسته:",
                                            color = blue
                                        )
                                    }

                                    items(
                                        apps.filter {
                                            AppCategories.detect(it) == selectedCategory
                                        }
                                    ) { app ->
                                        Text(
                                            app.name,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedApp = app
                                                    customName = app.name
                                                }
                                                .padding(12.dp),
                                            color = blue
                                        )
                                    }
                                }
                            }
                        }

                        "آیکون‌های من" -> {

                            Text(
                                "آیکون‌های ذخیره‌شده",
                                fontSize = 21.sp,
                                color = blue
                            )

                            if (savedIcons.isEmpty()) {
                                Text(
                                    "هنوز آیکونی ذخیره نکرده‌ای.",
                                    modifier = Modifier.padding(16.dp),
                                    color = Color.Gray
                                )
                            } else {

                                LazyColumn {
                                    items(
                                        savedIcons,
                                        key = { it.id }
                                    ) { icon ->

                                        GlassCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Text(
                                                icon.appName,
                                                color = blue,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                icon.packageName,
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                            TextButton(
                                                onClick = {
                                                    storage.deleteIcon(icon.id)
                                                    refreshIcons()
                                                    showMessage("آیکون ذخیره‌شده حذف شد")
                                                }
                                            ) {
                                                Text("حذف از آیکون‌های من")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "تنظیمات" -> {

                            Text(
                                "تنظیمات Mobixicons",
                                fontSize = 21.sp,
                                color = blue
                            )

                            listOf(
                                "زبان: فارسی",
                                "تم: آبی یخی",
                                "ظاهر: شیشه‌ای",
                                "نسخه: 1.0"
                            ).forEach {
                                GlassCard {
                                    Text(it, color = blue)
                                }
                            }
                        }

                        "راهنمای استفاده" -> {

                            Text(
                                "راهنمای استفاده",
                                fontSize = 21.sp,
                                color = blue
                            )

                            GlassCard {
                                Text(
                                    "۱. برنامه موردنظر را انتخاب کن.\n\n" +
                                    "۲. نام دلخواه را وارد کن.\n\n" +
                                    "۳. تصویر دلخواه را انتخاب کن.\n\n" +
                                    "۴. درخواست ساخت میانبر را تأیید کن.",
                                    color = blue
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White.copy(alpha = 0.65f),
                                RoundedCornerShape(22.dp)
                            )
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {

                        listOf(
                            "خانه",
                            "برنامه‌ها",
                            "آیکون‌های من",
                            "تنظیمات"
                        ).forEach { item ->

                            Text(
                                item,
                                modifier = Modifier
                                    .clickable {
                                        page = item
                                        if (item == "برنامه‌ها") loadApps()
                                    }
                                    .padding(7.dp),
                                color = blue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (selectedApp != null) {

            Dialog(
                onDismissRequest = {
                    selectedApp = null
                    selectedBitmap = null
                }
            ) {

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {Text(
                        "ساخت آیکون اختصاصی",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF287BB8)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        selectedApp!!.name,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("نام میانبر") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            imagePicker.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (selectedBitmap == null)
                                "انتخاب تصویر از گالری"
                            else
                                "تصویر انتخاب شد ✓"
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (customName.isBlank()) {
                                showMessage("نام میانبر را وارد کن")
                            } else {
                                createCustomShortcut()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ساخت میانبر")
                    }

                    TextButton(
                        onClick = {
                            selectedApp = null
                            selectedBitmap = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("انصراف")
                    }
                }
            }
        }
    }

    @Composable
    fun GlassCard(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
    ) {
        Column(
            modifier = modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color(0xFFD9EDFF).copy(alpha = 0.72f)
                        )
                    ),
                    RoundedCornerShape(22.dp)
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.95f),
                    RoundedCornerShape(22.dp)
                )
                .padding(16.dp),
            content = content
        )
    }
}
                    
                    
                                            
