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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medicare.app.R
import com.medicare.app.i18n.AppStrings
import com.medicare.app.i18n.stringsFor
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.BoxProgressCount
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.MedicineVisualStyle
import com.medicare.app.model.VoiceLanguage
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
fun PatientProfileAvatar(
    photoUri: String?,
    patientName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loadedBitmap by produceState<Bitmap?>(initialValue = null, photoUri) {
        value = if (photoUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(Uri.parse(photoUri))?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MediCareBlueLight)
            .border(2.5.dp, MediCareBluePrimary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap!!.asImageBitmap(),
                contentDescription = patientName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Friendly elderly-person portrait placeholder
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFFDBEAFE))
                // Silver hair top
                drawCircle(
                    color = Color(0xFFE2E8F0),
                    radius = w * 0.24f,
                    center = Offset(w * 0.50f, h * 0.34f)
                )
                // Warm face
                drawCircle(
                    color = Color(0xFFFED7AA),
                    radius = w * 0.20f,
                    center = Offset(w * 0.50f, h * 0.38f)
                )
                // Eyes
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = w * 0.025f,
                    center = Offset(w * 0.43f, h * 0.36f)
                )
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = w * 0.025f,
                    center = Offset(w * 0.57f, h * 0.36f)
                )
                // Gentle smile arc
                drawArc(
                    color = Color(0xFF9A3412),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.41f, h * 0.39f),
                    size = Size(w * 0.18f, h * 0.10f),
                    style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
                )
                // Cardigan shoulders
                drawCircle(
                    color = Color(0xFF1D4ED8),
                    radius = w * 0.36f,
                    center = Offset(w * 0.50f, h * 0.94f)
                )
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
    showSectionCornerBadge: Boolean = true,
    boxWord: String = "Box"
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
                contentDescription = "$medicineName",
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
                    text = "$boxWord ${compartment.code}",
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
fun FoodInstructionTag(
    foodInstruction: FoodInstruction,
    strings: AppStrings = stringsFor(VoiceLanguage.ENGLISH),
    customText: String? = null
) {
    val (bg, fg) = when (foodInstruction) {
        FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH ->
            MediCareAmberContainer to MediCareAmber
        FoodInstruction.AFTER_FOOD, FoodInstruction.WITH_FOOD ->
            MediCareGreenContainer to MediCareGreenSuccess
        FoodInstruction.NO_RESTRICTION ->
            MediCareBlueLight to MediCareBluePrimary
        FoodInstruction.CUSTOM ->
            Color(0xFFE0E7FF) to Color(0xFF4338CA)
    }
    val labelText = if (foodInstruction == FoodInstruction.CUSTOM && customText?.isNotBlank() == true) {
        customText
    } else {
        strings.foodLabel(foodInstruction)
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
                text = labelText,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
        FoodInstruction.CUSTOM -> Color(0xFF4338CA)
    }
    val bg = when (foodInstruction) {
        FoodInstruction.BEFORE_FOOD, FoodInstruction.EMPTY_STOMACH -> Color(0xFFFEF3C7)
        FoodInstruction.AFTER_FOOD, FoodInstruction.WITH_FOOD -> Color(0xFFDCFCE7)
        FoodInstruction.NO_RESTRICTION -> Color(0xFFDBEAFE)
        FoodInstruction.CUSTOM -> Color(0xFFE0E7FF)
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
            FoodInstruction.CUSTOM -> plateCenter.x
        }
        drawCircle(color = Color.White, radius = w * 0.09f, center = Offset(pillX, h * 0.54f))
        drawCircle(
            color = accent,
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
    onSelectCompartment: (BoxCompartment) -> Unit,
    strings: AppStrings = stringsFor(VoiceLanguage.ENGLISH),
    boxProgressMap: Map<BoxCompartment, BoxProgressCount>? = null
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
                val leftProg = boxProgressMap?.get(left)
                val rightProg = boxProgressMap?.get(right)
                CompartmentTile(
                    compartment = left,
                    badgeLabel = if (leftProg != null) {
                        "${leftProg.completed}/${leftProg.total}"
                    } else {
                        "${schedules.count { it.compartment == left && it.isActive }}"
                    },
                    isSelected = selectedCompartment == left,
                    strings = strings,
                    onClick = { onSelectCompartment(left) },
                    modifier = Modifier.weight(1f)
                )
                CompartmentTile(
                    compartment = right,
                    badgeLabel = if (rightProg != null) {
                        "${rightProg.completed}/${rightProg.total}"
                    } else {
                        "${schedules.count { it.compartment == right && it.isActive }}"
                    },
                    isSelected = selectedCompartment == right,
                    strings = strings,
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
    badgeLabel: String,
    isSelected: Boolean,
    strings: AppStrings,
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
                        .height(82.dp)
                )
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = strings.timeOfDayName(compartment),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.colorName(compartment),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text
                )
                Surface(
                    color = Color.White.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${strings.boxWord} ${compartment.code}",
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

@Composable
fun DiceAcknowledgementCard(
    diceLogoContentDesc: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.25.dp, Color(0xFFBFDBFE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dice_official_logo),
                    contentDescription = diceLogoContentDesc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(72.dp)
                )
                // Scale proportionally to compensate for outer white padding in the Kuppam PNG
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kuppam_college_logo),
                        contentDescription = "Kuppam Engineering College Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .offset(y = 1.dp)
                            .requiredSize(
                                width = 72.dp * (1.07f * 97f / 80f),
                                height = 72.dp * 1.07f
                            )
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Developed under DICE Program",
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "By",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ZPHS Vijalapuram – PMSHRI School",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Under the Mentorship of",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF334155),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Kuppam Engineering College",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun CurrentMedicineHomeCard(
    resolution: com.medicare.app.model.CurrentMedicineResolution,
    hideMedicineNames: Boolean,
    strings: AppStrings,
    onSpeakMedicine: (MedicationSchedule) -> Unit,
    onOpenReminder: (scheduleId: String, slotTime: String) -> Unit,
    onTaken: (scheduleId: String, slotTime: String) -> Unit,
    onSnooze: (scheduleId: String, slotTime: String) -> Unit,
    onNeedHelp: (com.medicare.app.model.DailyDoseInstance) -> Unit,
    onAddFirstMedicine: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDoses = resolution.activeDoses
    var selectedSlotIndex by androidx.compose.runtime.remember(
        resolution.status,
        resolution.scheduledTimeLabel,
        activeDoses.size
    ) {
        androidx.compose.runtime.mutableStateOf(0)
    }

    val safeIndex = selectedSlotIndex.coerceIn(0, (activeDoses.size - 1).coerceAtLeast(0))
    val currentDose = activeDoses.getOrNull(safeIndex)

    val (statusBg, statusFg, borderCol) = when (resolution.status) {
        com.medicare.app.model.CurrentMedicineStatus.DUE_NOW -> Triple(
            MediCareBlueLight,
            MediCareBluePrimary,
            MediCareBluePrimary
        )
        com.medicare.app.model.CurrentMedicineStatus.OVERDUE -> Triple(
            com.medicare.app.ui.theme.MediCareCrimsonContainer,
            com.medicare.app.ui.theme.MediCareCrimson,
            com.medicare.app.ui.theme.MediCareCrimson
        )
        com.medicare.app.model.CurrentMedicineStatus.UPCOMING -> Triple(
            MediCareAmberContainer,
            MediCareAmber,
            MediCareAmber
        )
        com.medicare.app.model.CurrentMedicineStatus.ALL_COMPLETED -> Triple(
            MediCareGreenContainer,
            MediCareGreenSuccess,
            MediCareGreenSuccess
        )
        com.medicare.app.model.CurrentMedicineStatus.NO_SCHEDULE -> Triple(
            Color(0xFFF1F5F9),
            MediCareTextSecondary,
            MediCareOutline
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, borderCol)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.currentMedicineHeader,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusTag(
                    text = strings.currentMedicineStatusLabel(resolution.status),
                    containerColor = statusBg,
                    contentColor = statusFg
                )
            }

            when (resolution.status) {
                com.medicare.app.model.CurrentMedicineStatus.NO_SCHEDULE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.noScheduleTodayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.noScheduleTodaySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )
                        androidx.compose.material3.OutlinedButton(
                            onClick = onAddFirstMedicine,
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.addMedicineBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                com.medicare.app.model.CurrentMedicineStatus.ALL_COMPLETED -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.allScheduledCompletedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MediCareGreenSuccess
                        )
                        Text(
                            text = strings.allScheduledCompletedSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MediCareTextSecondary
                        )
                    }
                }

                else -> if (currentDose != null) {
                    if (activeDoses.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = String.format(
                                    strings.simultaneousDosesTemplate,
                                    activeDoses.size,
                                    currentDose.timeLabel
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MediCareBluePrimary
                            )
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(activeDoses.size) { index ->
                                    val item = activeDoses[index]
                                    val label = if (hideMedicineNames) {
                                        "${item.dosage} · ${strings.boxWord} ${item.compartment.code}"
                                    } else {
                                        item.medicineName
                                    }
                                    androidx.compose.material3.FilterChip(
                                        selected = safeIndex == index,
                                        onClick = { selectedSlotIndex = index },
                                        label = { Text(label, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }

                    val boxPalette = boxPaletteFor(currentDose.compartment)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MedicinePhotoCard(
                            medicineName = currentDose.medicineName,
                            dosage = currentDose.dosage,
                            compartment = currentDose.compartment,
                            imageUri = currentDose.medicineImageUri,
                            visualStyle = currentDose.visualStyle,
                            boxWord = strings.boxWord,
                            modifier = Modifier.size(104.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!hideMedicineNames) {
                                val title = listOf(currentDose.medicineName, currentDose.strength)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" ")
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${currentDose.dosage} · ${strings.medicineFormLabel(currentDose.form)}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${currentDose.timeLabel} · ${strings.colorName(currentDose.compartment)} · ${strings.sectionLabel} ${currentDose.compartment.code}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = boxPalette.text
                            )
                            FoodInstructionTag(
                                foodInstruction = currentDose.foodInstruction,
                                strings = strings,
                                customText = currentDose.customFoodInstruction
                            )
                        }
                    }

                    if (resolution.status == com.medicare.app.model.CurrentMedicineStatus.OVERDUE &&
                        resolution.nextUpcomingTimeLabel.isNotBlank()
                    ) {
                        Text(
                            text = String.format(strings.nextDoseAtTemplate, resolution.nextUpcomingTimeLabel),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MediCareTextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.Button(
                            onClick = { onTaken(currentDose.scheduleId, currentDose.timeLabel) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MediCareGreenSuccess
                            )
                        ) {
                            Text(strings.btnTaken, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onOpenReminder(currentDose.scheduleId, currentDose.timeLabel) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.openMedicineBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onSnooze(currentDose.scheduleId, currentDose.timeLabel) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.btnRemindMeLater, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onNeedHelp(currentDose) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                contentColor = com.medicare.app.ui.theme.MediCareCrimson
                            ),
                            border = BorderStroke(1.25.dp, com.medicare.app.ui.theme.MediCareCrimson)
                        ) {
                            Text(strings.btnNeedHelp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(
                            onClick = { onSpeakMedicine(currentDose.schedule) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MediCareBlueLight)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = strings.hearShort,
                                tint = MediCareBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManagementPinDialog(
    strings: AppStrings,
    securityQuestionIndex: Int,
    onVerifyPin: (String) -> Boolean,
    onResetViaSecurityAnswer: (answer: String, newPin: String) -> Boolean,
    onResetViaRecoveryCode: (code: String, newPin: String) -> Boolean,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var mode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("UNLOCK") }
    var recoveryTab by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("QUESTION") }
    var pinInput by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var answerOrCode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var newPinInput by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var confirmPinInput by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    var errorText by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }

    val questionText = strings.securityQuestions.getOrElse(securityQuestionIndex) {
        strings.securityQuestions.first()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (mode == "UNLOCK") strings.unlockManagementTitle else strings.resetPinTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mode == "UNLOCK") {
                    Text(
                        text = strings.unlockManagementSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MediCareTextSecondary
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter { ch -> ch.isDigit() }.take(8); errorText = null },
                        label = { Text(strings.pinLabel) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = com.medicare.app.ui.theme.MediCareCrimson,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { mode = "RESET"; errorText = null }
                    ) {
                        Text(strings.forgotPinBtn)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.FilterChip(
                            selected = recoveryTab == "QUESTION",
                            onClick = { recoveryTab = "QUESTION"; answerOrCode = ""; errorText = null },
                            label = { Text(strings.resetViaQuestionTab, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                        androidx.compose.material3.FilterChip(
                            selected = recoveryTab == "CODE",
                            onClick = { recoveryTab = "CODE"; answerOrCode = ""; errorText = null },
                            label = { Text(strings.resetViaRecoveryCodeTab, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (recoveryTab == "QUESTION") {
                        Text(
                            text = questionText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = answerOrCode,
                        onValueChange = { answerOrCode = it; errorText = null },
                        label = {
                            Text(
                                if (recoveryTab == "QUESTION") strings.securityAnswerLabel
                                else strings.recoveryCodeLabel
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { newPinInput = it.filter { ch -> ch.isDigit() }.take(8); errorText = null },
                        label = { Text(strings.newPinLabel) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { confirmPinInput = it.filter { ch -> ch.isDigit() }.take(8); errorText = null },
                        label = { Text(strings.confirmPinLabel) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            color = com.medicare.app.ui.theme.MediCareCrimson,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { mode = "UNLOCK"; errorText = null }
                    ) {
                        Text(strings.onboardingBtnBack)
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = {
                    if (mode == "UNLOCK") {
                        if (onVerifyPin(pinInput)) {
                            onUnlocked()
                        } else {
                            errorText = strings.pinInvalidError
                        }
                    } else {
                        if (newPinInput.length < 4) {
                            errorText = strings.pinTooShortError
                        } else if (newPinInput != confirmPinInput) {
                            errorText = strings.pinMismatchError
                        } else {
                            val ok = if (recoveryTab == "QUESTION") {
                                onResetViaSecurityAnswer(answerOrCode, newPinInput)
                            } else {
                                onResetViaRecoveryCode(answerOrCode, newPinInput)
                            }
                            if (ok) {
                                onUnlocked()
                            } else {
                                errorText = strings.pinResetFailedError
                            }
                        }
                    }
                }
            ) {
                Text(if (mode == "UNLOCK") strings.unlockBtn else strings.btnResetPin)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(strings.btnCancel)
            }
        }
    )
}

@Composable
fun RecoveryCodeDialog(
    strings: AppStrings,
    recoveryCode: String,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.recoveryCodeTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.recoveryCodeNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MediCareTextSecondary
                )
                Surface(
                    color = MediCareBlueLight,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MediCareBluePrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = recoveryCode,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MediCareBluePrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(onClick = onDismiss) {
                Text(strings.btnContinue)
            }
        }
    )
}


