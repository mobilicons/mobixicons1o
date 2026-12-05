package com.mobixicons.app

import android.content.Context
import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class CustomIcon(
    val id: String,
    val appName: String,
    val packageName: String,
    val imageFile: String,
    val createdAt: Long
)

class IconStorage(context: Context) {

    private val appContext = context.applicationContext

    private val iconFolder = File(
        appContext.filesDir,
        "custom_icons"
    )

    private val dataFile = File(
        appContext.filesDir,
        "icons_data.json"
    )

    init {
        if (!iconFolder.exists()) {
            iconFolder.mkdirs()
        }
    }

    fun saveIcon(
        bitmap: Bitmap,
        appName: String,
        packageName: String
    ): CustomIcon? {
        return try {
            val id = System.currentTimeMillis().toString()
            val imageName = "$id.png"
            val image = File(iconFolder, imageName)

            image.outputStream().use {
                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    it
                )
            }

            val icon = CustomIcon(
                id = id,
                appName = appName,
                packageName = packageName,
                imageFile = imageName,
                createdAt = System.currentTimeMillis()
            )

            val icons = getIcons().toMutableList()
            icons.add(icon)
            writeIcons(icons)

            icon
        } catch (e: Exception) {
            null
        }
    }

    fun getIcons(): List<CustomIcon> {
        return try {
            if (!dataFile.exists()) return emptyList()

            val json = JSONArray(dataFile.readText())

            List(json.length()) { index ->
                val item = json.getJSONObject(index)

                CustomIcon(
                    id = item.getString("id"),
                    appName = item.getString("appName"),
                    packageName = item.getString("packageName"),
                    imageFile = item.getString("imageFile"),
                    createdAt = item.getLong("createdAt")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getBitmap(icon: CustomIcon): Bitmap? {
        return try {
            val file = File(iconFolder, icon.imageFile)

            if (file.exists()) {
                android.graphics.BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun deleteIcon(id: String): Boolean {
        return try {
            val icons = getIcons().toMutableList()
            val icon = icons.find { it.id == id } ?: return false

            File(iconFolder, icon.imageFile).delete()

            icons.removeAll { it.id == id }
            writeIcons(icons)

            true
        } catch (e: Exception) {
            false
        }
    }

    private fun writeIcons(icons: List<CustomIcon>) {
        val json = JSONArray()

        icons.forEach { icon ->
            val item = JSONObject().apply {
                put("id", icon.id)
                put("appName", icon.appName)
                put("packageName", icon.packageName)
                put("imageFile", icon.imageFile)
                put("createdAt", icon.createdAt)
            }

            json.put(item)
        }

        dataFile.writeText(json.toString())
    }
}
