package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SurahMeta
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily

/**
 * Ornate eight-pointed Rub el Hizb star medallion used for Surah and Ayah numbering.
 */
@Composable
fun RubElHizbBadge(
    numberText: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    strokeColor: Color = MaterialTheme.colorScheme.secondary,
    fillColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = this.size.minDimension * 0.68f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            val rectSize = Size(side, side)
            val stroke = Stroke(width = 1.6.dp.toPx())

            // Two overlapping squares rotated by 45 degrees form an 8-pointed Rub el Hizb star
            drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
            rotate(degrees = 45f) {
                drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
            }
            drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = stroke)
            rotate(degrees = 45f) {
                drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = stroke)
            }
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (numberText.length >= 3) 10.sp else 12.sp
            ),
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Illuminated Surah header card displayed at the top of the Quran Reader.
 */
@Composable
fun SurahIlluminatedHeader(
    surah: SurahMeta,
    showBismillah: Boolean,
    bismillahArabic: String,
    bismillahTranslation: String,
    showTranslation: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "سُورَةُ ${surah.arabicName}",
                    fontFamily = AmiriFontFamily,
                    fontSize = 30.sp,
                    color = Color(0xFFFBE5BD),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = surah.englishName,
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = surah.englishMeaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                val strings = LocalAppStrings.current
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderMetaPill("${surah.revelationType}")
                    HeaderMetaPill(strings.versesCount(surah.ayahCount))
                    HeaderMetaPill("${strings.tabJuz} ${surah.startingJuz}")
                }
            }
        }

        if (showBismillah) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bismillahArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 44.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                if (showTranslation) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bismillahTranslation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderMetaPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}
