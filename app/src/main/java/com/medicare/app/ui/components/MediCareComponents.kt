package com.medicare.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medicare.app.R
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.ui.theme.BoxAYellowBg
import com.medicare.app.ui.theme.BoxAYellowBorder
import com.medicare.app.ui.theme.BoxAYellowText
import com.medicare.app.ui.theme.BoxBPinkBg
import com.medicare.app.ui.theme.BoxBPinkBorder
import com.medicare.app.ui.theme.BoxBPinkText
import com.medicare.app.ui.theme.BoxCBlueBg
import com.medicare.app.ui.theme.BoxCBlueBorder
import com.medicare.app.ui.theme.BoxCBlueText
import com.medicare.app.ui.theme.BoxDPurpleBg
import com.medicare.app.ui.theme.BoxDPurpleBorder
import com.medicare.app.ui.theme.BoxDPurpleText
import com.medicare.app.ui.theme.MediCareAmber
import com.medicare.app.ui.theme.MediCareAmberContainer
import com.medicare.app.ui.theme.MediCareBlueLight
import com.medicare.app.ui.theme.MediCareBluePrimary
import com.medicare.app.ui.theme.MediCareGreenContainer
import com.medicare.app.ui.theme.MediCareGreenSuccess
import com.medicare.app.ui.theme.MediCareOutline
import com.medicare.app.ui.theme.MediCareTextSecondary
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BoxPalette(
    val background: Color,
    val border: Color,
    val text: Color
)

fun boxPaletteFor(compartment: BoxCompartment): BoxPalette = when (compartment) {
    BoxCompartment.A -> BoxPalette(BoxAYellowBg, BoxAYellowBorder, BoxAYellowText)
    BoxCompartment.B -> BoxPalette(BoxBPinkBg, BoxBPinkBorder, BoxBPinkText)
    BoxCompartment.C -> BoxPalette(BoxCBlueBg, BoxCBlueBorder, BoxCBlueText)
    BoxCompartment.D -> BoxPalette(BoxDPurpleBg, BoxDPurpleBorder, BoxDPurpleText)
}

fun saveBitmapToInternalStorage(
    context: Context,
    bitmap: Bitmap,
    prefix: String
): String? {
    return try {
        val outFile = File(context.filesDir, "$prefix-${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, stream)
        }
        Uri.fromFile(outFile).toString()
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediCareTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = false,
    showBrandLogo: Boolean = false,
    onBack: () -> Unit = {},
    onSpeakPage: (() -> Unit)? = null
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (showBrandLogo) {
                        Image(
                            painter = painterResource(id = R.drawable.medimitra_logo),
                            contentDescription = "MediMitra Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MediCareTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        actions = {
            if (onSpeakPage != null) {
                IconButton(
                    onClick = onSpeakPage,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MediCareBlueLight)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear instructions",
                        tint = MediCareBluePrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun TimeOfDayIllustration(
    compartment: BoxCompartment,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.clip(RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height

        when (compartment) {
            BoxCompartment.A -> {
                // Morning: Sunrise behind green hills
                drawRect(color = Color(0xFFFEF3C7))
                val sunCenter = Offset(w * 0.5f, h * 0.64f)
                val sunRadius = minOf(w, h) * 0.25f
                for (i in 0..6) {
                    val angle = (-160 + i * 26.6) * PI / 180.0
                    val start = Offset(
                        x = sunCenter.x + (sunRadius * 1.15f) * cos(angle).toFloat(),
                        y = sunCenter.y + (sunRadius * 1.15f) * sin(angle).toFloat()
                    )
                    val end = Offset(
                        x = sunCenter.x + (sunRadius * 1.55f) * cos(angle).toFloat(),
                        y = sunCenter.y + (sunRadius * 1.55f) * sin(angle).toFloat()
                    )
                    drawLine(
                        color = Color(0xFFF59E0B),
                        start = start,
                        end = end,
                        strokeWidth = w * 0.04f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = Color(0xFFFBBF24),
                    radius = sunRadius,
                    center = sunCenter
                )
                val hill = Path().apply {
                    moveTo(0f, h * 0.68f)
                    quadraticTo(w * 0.35f, h * 0.58f, w * 0.68f, h * 0.68f)
                    quadraticTo(w * 0.85f, h * 0.72f, w, h * 0.64f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = hill, color = Color(0xFF65A30D))
            }

            BoxCompartment.B -> {
                // Afternoon: Overhead bright sun with fluffy clouds
                drawRect(color = Color(0xFFFCE7F3))
                val sunCenter = Offset(w * 0.5f, h * 0.36f)
                val sunRadius = minOf(w, h) * 0.21f
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * PI / 180.0
                    drawLine(
                        color = Color(0xFFF97316),
                        start = Offset(
                            sunCenter.x + (sunRadius * 1.2f) * cos(angle).toFloat(),
                            sunCenter.y + (sunRadius * 1.2f) * sin(angle).toFloat()
                        ),
                        end = Offset(
                            sunCenter.x + (sunRadius * 1.62f) * cos(angle).toFloat(),
                            sunCenter.y + (sunRadius * 1.62f) * sin(angle).toFloat()
                        ),
                        strokeWidth = w * 0.04f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(color = Color(0xFFFACC15), radius = sunRadius, center = sunCenter)
                drawCircle(color = Color.White, radius = w * 0.14f, center = Offset(w * 0.26f, h * 0.76f))
                drawCircle(color = Color.White, radius = w * 0.16f, center = Offset(w * 0.42f, h * 0.74f))
                drawCircle(color = Color.White, radius = w * 0.13f, center = Offset(w * 0.74f, h * 0.78f))
            }

            BoxCompartment.C -> {
                // Evening: Sunset over calm twilight horizon
                drawRect(color = Color(0xFFDBEAFE))
                drawRect(
                    color = Color(0xFFBFDBFE),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h * 0.55f)
                )
                val sunCenter = Offset(w * 0.5f, h * 0.62f)
                val sunRadius = minOf(w, h) * 0.24f
                drawCircle(color = Color(0xFFEA580C), radius = sunRadius, center = sunCenter)
                drawCircle(color = Color(0xFFFB923C), radius = sunRadius * 0.68f, center = sunCenter)
                drawRect(
                    color = Color(0xFF1D4ED8),
                    topLeft = Offset(0f, h * 0.65f),
                    size = Size(w, h * 0.35f)
                )
                drawLine(
                    color = Color(0xFFFDBA74),
                    start = Offset(w * 0.28f, h * 0.76f),
                    end = Offset(w * 0.72f, h * 0.76f),
                    strokeWidth = h * 0.045f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFFDBA74),
                    start = Offset(w * 0.38f, h * 0.87f),
                    end = Offset(w * 0.62f, h * 0.87f),
                    strokeWidth = h * 0.035f,
                    cap = StrokeCap.Round
                )
            }

            BoxCompartment.D -> {
                // Night: Moon and stars
                drawRect(color = Color(0xFF312E81))
                val moonCenter = Offset(w * 0.44f, h * 0.48f)
                val moonRadius = minOf(w, h) * 0.24f
                drawCircle(color = Color(0xFFFDE68A), radius = moonRadius, center = moonCenter)
                drawCircle(
                    color = Color(0xFF312E81),
                    radius = moonRadius * 0.85f,
                    center = Offset(moonCenter.x + moonRadius * 0.45f, moonCenter.y - moonRadius * 0.22f)
                )
                // Twinkling stars
                val stars = listOf(
                    Offset(w * 0.75f, h * 0.25f) to w * 0.045f,
                    Offset(w * 0.82f, h * 0.56f) to w * 0.035f,
                    Offset(w * 0.22f, h * 0.26f) to w * 0.035f,
                    Offset(w * 0.65f, h * 0.76f) to w * 0.03f
                )
                stars.forEach { (pt, r) ->
                    drawCircle(color = Color(0xFFFEF08A), radius = r, center = pt)
                }
            }
        }
    }
}

@Composable
fun MedicinePhotoCard(
    medicineName: String,
    dosage: String,
    compartment: BoxCompartment,
    imageUri: String?,
    visualStyle: MedicineVisualStyle,
    modifier: Modifier = Modifier,
    showSectionCornerBadge: Boolean = true
) {
    val context = LocalContext.current
    val loadedBitmap by produceState<Bitmap?>(initialValue = null, imageUri) {
        value = if (imageUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(Uri.parse(imageUri))?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    val boxPalette = boxPaletteFor(compartment)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.5.dp, boxPalette.border, RoundedCornerShape(16.dp))
    ) {
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap!!.asImageBitmap(),
                contentDescription = "$medicineName photograph",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            MedicineVisualCanvas(
                visualStyle = visualStyle,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showSectionCornerBadge) {
            Surface(
                color = boxPalette.background,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, boxPalette.border),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "Box ${compartment.code}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = boxPalette.text,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun MedicineVisualCanvas(
    visualStyle: MedicineVisualStyle,
    modifier: Modifier = Modifier
) {
    val (stripBg, pillFill, pillStroke, isBottle) = when (visualStyle) {
        MedicineVisualStyle.WHITE_STRIP -> Quad(Color(0xFFE2E8F0), Color.White, Color(0xFF64748B), false)
        MedicineVisualStyle.PEACH_STRIP -> Quad(Color(0xFFFFEDD5), Color(0xFFFB923C), Color(0xFFC2410C), false)
        MedicineVisualStyle.OVAL_STRIP -> Quad(Color(0xFFDBEAFE), Color.White, Color(0xFF2563EB), false)
        MedicineVisualStyle.YELLOW_STRIP -> Quad(Color(0xFFFEF9C3), Color(0xFFFACC15), Color(0xFFA16207), false)
        MedicineVisualStyle.CALCIUM_BOTTLE -> Quad(Color(0xFFEEF2FF), Color.White, Color(0xFF1D4ED8), true)
        MedicineVisualStyle.PINK_STRIP -> Quad(Color(0xFFFCE7F3), Color(0xFFF472B6), Color(0xFFBE185D), false)
        MedicineVisualStyle.CAPSULE_STRIP -> Quad(Color(0xFFF3E8FF), Color(0xFFA855F7), Color(0xFF6B21A8), false)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(color = Color(0xFFF8FAFC))

        if (isBottle) {
            // Bottle cap + body + two pills beside bottle
            drawRoundRect(
                color = pillStroke,
                topLeft = Offset(w * 0.34f, h * 0.10f),
                size = Size(w * 0.32f, h * 0.14f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.28f, h * 0.23f),
                size = Size(w * 0.44f, h * 0.66f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = pillStroke,
                topLeft = Offset(w * 0.28f, h * 0.23f),
                size = Size(w * 0.44f, h * 0.66f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 4f)
            )
            drawRoundRect(
                color = Color(0xFFDBEAFE),
                topLeft = Offset(w * 0.32f, h * 0.38f),
                size = Size(w * 0.36f, h * 0.34f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.16f, h * 0.74f))
            drawCircle(
                color = pillStroke,
                radius = w * 0.055f,
                center = Offset(w * 0.16f, h * 0.74f),
                style = Stroke(width = 3f)
            )
            drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.84f, h * 0.74f))
            drawCircle(
                color = pillStroke,
                radius = w * 0.055f,
                center = Offset(w * 0.84f, h * 0.74f),
                style = Stroke(width = 3f)
            )
        } else {
            // Blister strip with 2 rows x 3 cols of pills
            val padX = w * 0.10f
            val padY = h * 0.14f
            val stripW = w - padX * 2
            val stripH = h - padY * 2
            drawRoundRect(
                color = stripBg,
                topLeft = Offset(padX, padY),
                size = Size(stripW, stripH),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = Color(0xFF94A3B8),
                topLeft = Offset(padX, padY),
                size = Size(stripW, stripH),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 3f)
            )
            val cols = 3
            val rows = 2
            val cellW = stripW / cols
            val cellH = stripH / rows
            val pillRadius = minOf(cellW, cellH) * 0.28f
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val cx = padX + cellW * (c + 0.5f)
                    val cy = padY + cellH * (r + 0.5f)
                    drawCircle(color = pillFill, radius = pillRadius, center = Offset(cx, cy))
                    drawCircle(
                        color = pillStroke,
                        radius = pillRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun CompartmentBadge(
    compartment: BoxCompartment,
    large: Boolean = false
) {
    val palette = boxPaletteFor(compartment)
    Box(
        modifier = Modifier
            .size(if (large) 56.dp else 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.background)
            .border(1.5.dp, palette.border, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = compartment.code,
            style = if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = palette.text
        )
    }
}

@Composable
fun FoodInstructionTag(foodInstruction: FoodInstruction) {
    val (bg, fg) = when (foodInstruction) {
        FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH ->
            MediCareAmberContainer to MediCareAmber
        FoodInstruction.AFTER_FOOD, FoodInstruction.WITH_FOOD ->
            MediCareGreenContainer to MediCareGreenSuccess
        FoodInstruction.NO_RESTRICTION ->
            MediCareBlueLight to MediCareBluePrimary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Restaurant,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = foodInstruction.label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FoodTimingIllustration(
    foodInstruction: FoodInstruction,
    modifier: Modifier = Modifier
) {
    val accent = when (foodInstruction) {
        FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH -> Color(0xFFD97706)
        FoodInstruction.AFTER_FOOD, FoodInstruction.WITH_FOOD -> Color(0xFF15803D)
        FoodInstruction.NO_RESTRICTION -> Color(0xFF1D4ED8)
    }
    val bg = when (foodInstruction) {
        FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH -> Color(0xFFFEF3C7)
        FoodInstruction.AFTER_FOOD, FoodInstruction.WITH_FOOD -> Color(0xFFDCFCE7)
        FoodInstruction.NO_RESTRICTION -> Color(0xFFDBEAFE)
    }

    Canvas(modifier = modifier.clip(RoundedCornerShape(12.dp))) {
        val w = size.width
        val h = size.height
        drawRect(color = bg)
        // Plate
        val plateCenter = Offset(w * 0.56f, h * 0.54f)
        val plateRadius = minOf(w, h) * 0.28f
        drawCircle(color = Color.White, radius = plateRadius, center = plateCenter)
        drawCircle(color = accent, radius = plateRadius, center = plateCenter, style = Stroke(width = 3.5f))

        // Food dots inside plate for AFTER/WITH food, empty bowl for EMPTY/BEFORE
        if (foodInstruction == FoodInstruction.AFTER_FOOD || foodInstruction == FoodInstruction.WITH_FOOD) {
            drawCircle(color = accent, radius = plateRadius * 0.35f, center = plateCenter)
        }

        // Pill symbol on left (before/empty) or right (after) or inside (with)
        val pillX = when (foodInstruction) {
            FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH -> w * 0.18f
            FoodInstruction.AFTER_FOOD -> w * 0.85f
            FoodInstruction.WITH_FOOD -> plateCenter.x
            FoodInstruction.NO_RESTRICTION -> w * 0.20f
        }
        drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(pillX, h * 0.54f))
        drawCircle(
            color = Color(0xFF1D4ED8),
            radius = w * 0.09f,
            center = Offset(pillX, h * 0.54f),
            style = Stroke(width = 3f)
        )
    }
}

@Composable
fun StatusTag(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1
        )
    }
}

@Composable
fun VoiceSpeakButton(
    label: String = "Hear Voice",
    large: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = MediCareBluePrimary,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (large) 16.dp else 12.dp,
                vertical = if (large) 13.dp else 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(if (large) 26.dp else 21.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = label,
                style = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PhysicalBoxGrid(
    schedules: List<MedicationSchedule>,
    selectedCompartment: BoxCompartment?,
    onSelectCompartment: (BoxCompartment) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val rows = listOf(
            BoxCompartment.A to BoxCompartment.B,
            BoxCompartment.C to BoxCompartment.D
        )
        rows.forEach { (left, right) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompartmentTile(
                    compartment = left,
                    count = schedules.count { it.compartment == left && it.isActive },
                    isSelected = selectedCompartment == left,
                    onClick = { onSelectCompartment(left) },
                    modifier = Modifier.weight(1f)
                )
                CompartmentTile(
                    compartment = right,
                    count = schedules.count { it.compartment == right && it.isActive },
                    isSelected = selectedCompartment == right,
                    onClick = { onSelectCompartment(right) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompartmentTile(
    compartment: BoxCompartment,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = boxPaletteFor(compartment)
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.background),
        border = BorderStroke(
            width = if (isSelected) 3.dp else 1.5.dp,
            color = palette.border
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TimeOfDayIllustration(
                    compartment = compartment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                )
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = compartment.timeOfDay,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.text
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = compartment.colorLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text
                )
                Surface(
                    color = Color.White.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Box ${compartment.code}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricSummaryCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color = MediCareBluePrimary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MediCareOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MediCareTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MediCareTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
