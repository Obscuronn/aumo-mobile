package com.app.features.landing.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class LandingHighlight(
    val index: String,
    val label: String,
)

private val landingHighlights = listOf(
    LandingHighlight(index = "01", label = "Revenues & Expenses"),
    LandingHighlight(index = "02", label = "Tracking"),
    LandingHighlight(index = "03", label = "Finance & Costings"),
)

@Composable
fun LandingLeft(
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(Color(0xFF09090B)) // bg-zinc-950
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = Color(0xFF27272A), // border-r border-zinc-800
                    start = Offset(size.width - strokeWidth / 2f, 0f),
                    end = Offset(size.width - strokeWidth / 2f, size.height),
                    strokeWidth = strokeWidth,
                )
            },
    ) {
        val isLargeScreen = maxWidth >= 1024.dp // lg breakpoint
        val contentPadding = if (isLargeScreen) 48.dp else 32.dp // p-8 lg:p-12

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(contentPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp), // gap-3
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp) // h-8 w-8
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "A",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Text(
                    text = "AUMO FINANCE",
                    color = Color.White,
                    fontSize = 14.sp, // text-sm
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.25).sp, // tracking-tight
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isLargeScreen) 0.dp else 48.dp), // mt-12 lg:mt-0
            ) {
                Text(
                    text = "Operations,\nneatly\norganized.",
                    color = Color.White,
                    fontSize = 48.sp, // text-5xl
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = (48f * 0.95f).sp, // leading-[0.95]
                    letterSpacing = (-1.44).sp, // tracking-[-0.03em]
                    modifier = Modifier.widthIn(max = 512.dp), // max-w-lg
                )

                Spacer(modifier = Modifier.height(24.dp)) // mt-6

                Text(
                    text = "Matte, tenang, tanpa distraksi. Dibuat untuk produksi, bukan pameran.",
                    color = Color(0xFFA1A1AA), // text-zinc-400
                    fontSize = 14.sp, // text-sm
                    lineHeight = 24.sp, // leading-6
                    modifier = Modifier.widthIn(max = 384.dp), // max-w-sm
                )

                Spacer(modifier = Modifier.height(48.dp)) // mt-12

                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFF27272A)) // border-t border-zinc-800

                    landingHighlights.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp), // py-4
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.index,
                                color = Color(0xFF71717A), // text-zinc-500
                                fontSize = 12.sp, // text-xs
                                fontFamily = FontFamily.Monospace,
                            )
                            Text(
                                text = item.label,
                                color = Color.White,
                                fontSize = 12.sp, // text-xs
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = Color(0xFF27272A)) // border-b border-zinc-800
                    }
                }
            }

            if (isLargeScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "© Obscuronn 2026",
                        color = Color(0xFF71717A), // text-zinc-500
                        fontSize = 12.sp, // text-xs
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = "COOKIE AUTH • AUMO SYSTEM",
                        color = Color(0xFF71717A), // text-zinc-500
                        fontSize = 12.sp, // text-xs
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}
