package com.metrolist.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.logo
import com.metrolist.shared.model.Song
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val KodaMiniAmber = Color(0xFFF59E0B)
private val KodaMiniSurface = Color(0xFF0C0C10)
private val KodaMiniBorder = Color(0xFF222228)
private val KodaMiniInactiveWave = Color(0xFF2A2A32)
private val KodaMiniMutedText = Color(0xFF9CA3AF)

/**
 * Lightweight Koda MiniPlayer bar with miniature Amber Waveform progress (Opción 5).
 */
@Composable
fun KodaWaveformMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    canSkipNext: Boolean,
    progress: () -> Float,
    progressAvailable: Boolean,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val artistText =
        remember(song.artists) {
            song.artists.joinToString(", ") { it.displayName }.ifBlank { "Koda" }
        }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(18.dp),
        color = KodaMiniSurface,
        border = BorderStroke(1.dp, KodaMiniBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                url = song.previewThumbnailUrl,
                contentDescription = song.title,
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(10.dp),
                error = painterResource(Res.drawable.logo),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artistText,
                    style = MaterialTheme.typography.bodySmall,
                    color = KodaMiniMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                ) {
                    val barCount = 28
                    val step = size.width / barCount
                    val barWidth = (step * 0.48f).coerceAtLeast(1.8.dp.toPx())
                    val maxHalfH = (size.height * 0.46f).coerceAtLeast(2.dp.toPx())
                    val fraction = if (progressAvailable) progress().coerceIn(0f, 1f) else 0f

                    for (i in 0 until barCount) {
                        val t = (i + 0.5f) / barCount
                        val envelope =
                            0.30f +
                                0.38f * abs(sin(i * 0.72f)) +
                                0.32f * abs(cos(i * 1.25f))
                        val halfH = maxHalfH * envelope.coerceIn(0.22f, 1f)
                        val x = i * step + step * 0.5f
                        drawLine(
                            color = if (t <= fraction) KodaMiniAmber else KodaMiniInactiveWave,
                            start = Offset(x, center.y - halfH),
                            end = Offset(x, center.y + halfH),
                            strokeWidth = barWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                    if (progressAvailable) {
                        drawCircle(
                            color = KodaMiniAmber,
                            radius = 2.6.dp.toPx(),
                            center = Offset(size.width * fraction, center.y),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Surface(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    color = KodaMiniAmber,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.Black,
                                strokeWidth = 2.2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                if (canSkipNext) {
                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Rounded.SkipNext,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.width(4.dp))
                }
            }
        }
    }
}
