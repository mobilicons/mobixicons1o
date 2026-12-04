package com.mobixicons.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun IconEditor(
    bitmap: Bitmap,
    onSave: (Bitmap) -> Unit,
    onCancel: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var corner by remember { mutableFloatStateOf(0.25f) }
    var frame by remember { mutableStateOf(Color(0xFFB8DCFA)) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("ویرایش آیکون", style = MaterialTheme.typography.titleLarge)

        ComposeCanvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        offset += drag
                    }
                }
        ) {
            val size = min(this.size.width, this.size.height)
            val image = bitmap.asImageBitmap()
            drawImage(
                image,
                dstSize = androidx.compose.ui.unit.IntSize(
                    (size * scale).toInt(),
                    (size * scale).toInt()
                ),
                dstOffset = androidx.compose.ui.unit.IntOffset(
                    ((this.size.width - size * scale) / 2 + offset.x).toInt(),
                    ((this.size.height - size * scale) / 2 + offset.y).toInt()
                )
            )
        }

        Text("اندازه آیکون")
        Slider(
            value = scale,
            onValueChange = { scale = it },
            valueRange = 0.5f..1.5f
        )

        Text("گردی گوشه‌ها")
        Slider(
            value = corner,
            onValueChange = { corner = it },
            valueRange = 0f..0.5f
        )

        Text("رنگ قاب")
        Row {
            listOf(
                Color(0xFFB8DCFA),
                Color(0xFF7CB9EE),
                Color.White,
                Color(0xFF222222)
            ).forEach { color ->
                Button(
                    onClick = { frame = color },
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text("●", color = color)
                }
            }
        }

        Row {
            Button(onClick = {
                val output = Bitmap.createBitmap(
                    bitmap.width,
                    bitmap.height,
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(output)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                val rect = RectF(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
                paint.color = android.graphics.Color.TRANSPARENT
                canvas.drawRoundRect(
                    rect,
                    bitmap.width * corner,
                    bitmap.height * corner,
                    paint
                )
                canvas.drawBitmap(bitmap, null, rect, paint)
                onSave(output)
            }) {
                Text("ذخیره")
            }

            OutlinedButton(onClick = onCancel) {
                Text("انصراف")
            }
        }
    }
}
