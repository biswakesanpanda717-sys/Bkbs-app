package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.ApprovedGreenBg
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.WarmBorder
import java.io.File

@Composable
fun DigitalSignaturePad(
    savedSignaturePath: String,
    onSaveBitmap: (Bitmap) -> Unit,
    onClearSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 240)) }
    var strokeRevision by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Draw,
                    contentDescription = null,
                    tint = DeepMaroon,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ଡିଜିଟାଲ୍ ସ୍ୱାକ୍ଷର ପ୍ୟାଡ୍ / Draw Signature Pad",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
            }
            if (savedSignaturePath.isNotBlank() && File(savedSignaturePath).exists()) {
                Surface(
                    color = ApprovedGreenBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "✓ Saved",
                        color = ApprovedGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(BorderStroke(1.5.dp, DeepMaroon.copy(alpha = 0.45f)), RoundedCornerShape(14.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            activeStroke = listOf(offset)
                            strokeRevision++
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            activeStroke = activeStroke + change.position
                            strokeRevision++
                        },
                        onDragEnd = {
                            if (activeStroke.isNotEmpty()) {
                                strokes.add(activeStroke)
                                activeStroke = emptyList()
                                strokeRevision++
                                val bmp = renderStrokesToBitmap(strokes.toList(), canvasSize.width, canvasSize.height)
                                onSaveBitmap(bmp)
                            }
                        },
                        onDragCancel = {
                            activeStroke = emptyList()
                        }
                    )
                }
                .testTag("digital_signature_pad")
        ) {
            // Show previously saved signature underneath if user hasn't drawn new strokes yet
            if (strokes.isEmpty() && activeStroke.isEmpty() && savedSignaturePath.isNotBlank() && File(savedSignaturePath).exists()) {
                AsyncImage(
                    model = File(savedSignaturePath),
                    contentDescription = "Saved Digital Signature",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                )
            }

            if (strokes.isEmpty() && activeStroke.isEmpty() && savedSignaturePath.isBlank()) {
                Text(
                    text = "ଆଙ୍ଗୁଠିରେ ଏଠାରେ ସ୍ୱାକ୍ଷର କରନ୍ତୁ / Sign here with your finger",
                    fontFamily = OdiaFontFamily,
                    fontSize = 12.5.sp,
                    color = Color.Gray.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Baseline guide
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 28.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(WarmBorder)
            )

            // Live strokes canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val allStrokes = strokes + listOf(activeStroke)
                allStrokes.forEach { pts ->
                    if (pts.size >= 2) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF1A1552),
                            style = Stroke(
                                width = 6f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    } else if (pts.size == 1) {
                        drawCircle(
                            color = Color(0xFF1A1552),
                            radius = 3f,
                            center = pts.first()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    strokes.clear()
                    activeStroke = emptyList()
                    onClearSaved()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("clear_signature_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ସଫା କରନ୍ତୁ / Clear", fontSize = 12.5.sp)
            }

            Button(
                onClick = {
                    if (strokes.isNotEmpty()) {
                        val bmp = renderStrokesToBitmap(strokes.toList(), canvasSize.width, canvasSize.height)
                        onSaveBitmap(bmp)
                    }
                },
                enabled = strokes.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("confirm_signature_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("ସ୍ୱାକ୍ଷର ସଂରକ୍ଷଣ / Save Sign", fontSize = 12.5.sp)
            }
        }
    }
}

private fun renderStrokesToBitmap(
    strokes: List<List<Offset>>,
    sourceWidth: Int,
    sourceHeight: Int
): Bitmap {
    val w = sourceWidth.coerceAtLeast(400)
    val h = sourceHeight.coerceAtLeast(180)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    canvas.drawColor(AndroidColor.TRANSPARENT)

    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#1A1552")
        style = AndroidPaint.Style.STROKE
        strokeWidth = 6.5f
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }

    strokes.forEach { pts ->
        if (pts.size >= 2) {
            val path = AndroidPath().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].x, pts[i].y)
                }
            }
            canvas.drawPath(path, paint)
        } else if (pts.size == 1) {
            paint.style = AndroidPaint.Style.FILL
            canvas.drawCircle(pts.first().x, pts.first().y, 3.5f, paint)
            paint.style = AndroidPaint.Style.STROKE
        }
    }
    return bmp
}
