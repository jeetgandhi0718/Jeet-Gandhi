package com.example.match

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.model.MatchFormat
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.LeatherBallRed
import com.example.ui.theme.LeatherBallWhite
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.PitchClay
import com.example.ui.theme.PitchCreaseWhite
import com.example.ui.theme.TurfGrassDark
import com.example.ui.theme.TurfGrassLight
import com.example.ui.theme.WicketRed
import com.example.ui.theme.WillowGold
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CricketGroundCanvas(
    state: MatchState,
    onShotAngleSelected: (Float) -> Unit,
    onBowlingTargetSelected: (PitchLength, PitchLine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldingColor = Color(state.bowlingTeam.primaryColorHex)
    val battingColor = Color(state.battingTeam.primaryColorHex)
    val ballColor = if (state.setup.format == MatchFormat.TEST) LeatherBallRed else LeatherBallWhite

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state.userBattingNow, state.animPhase) {
                detectTapGestures { tapOffset ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    if (state.userBattingNow) {
                        // Compute angle from batter crease (center, ~74% height)
                        val cx = w * 0.5f
                        val cy = h * 0.72f
                        val rad = atan2((tapOffset.y - cy).toDouble(), (tapOffset.x - cx).toDouble())
                        var deg = Math.toDegrees(rad).toFloat()
                        if (deg < 0f) deg += 360f
                        onShotAngleSelected(deg)
                    } else {
                        // Map tap on pitch strip to bowling length & line
                        val normY = ((tapOffset.y - h * 0.25f) / (h * 0.52f)).coerceIn(0.2f, 0.9f)
                        val normX = ((tapOffset.x - w * 0.5f) / (w * 0.22f)).coerceIn(-0.45f, 0.45f)
                        val length = when {
                            normY > 0.78f -> PitchLength.YORKER
                            normY > 0.62f -> PitchLength.FULL
                            normY > 0.44f -> PitchLength.GOOD
                            else -> PitchLength.SHORT
                        }
                        val line = when {
                            normX < -0.22f -> PitchLine.OUTSIDE_OFF
                            normX < -0.05f -> PitchLine.OFF_STUMP
                            normX < 0.14f -> PitchLine.MIDDLE
                            else -> PitchLine.LEG_SIDE
                        }
                        onBowlingTargetSelected(length, line)
                    }
                }
            },
    ) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.52f)
        val outerRx = w * 0.47f
        val outerRy = h * 0.45f

        // 1. Stadium Outfield Radial Glow & Mowed Turf Rings
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF070D14), Color(0xFF0E2118), Color(0xFF09121B))
            )
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(TurfGrassLight, TurfGrassDark, Color(0xFF0A3A20)),
                center = center,
                radius = maxOf(outerRx, outerRy),
            ),
            topLeft = Offset(center.x - outerRx, center.y - outerRy),
            size = Size(outerRx * 2f, outerRy * 2f),
        )

        // Concentric turf strips & 30-yard circle
        drawOval(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(center.x - outerRx * 0.76f, center.y - outerRy * 0.76f),
            size = Size(outerRx * 1.52f, outerRy * 1.52f),
            style = Stroke(width = 2.dp.toPx()),
        )
        drawOval(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(center.x - outerRx * 0.55f, center.y - outerRy * 0.55f),
            size = Size(outerRx * 1.10f, outerRy * 1.10f),
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
            ),
        )

        // Boundary Rope
        drawOval(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(center.x - outerRx, center.y - outerRy),
            size = Size(outerRx * 2f, outerRy * 2f),
            style = Stroke(width = 3.dp.toPx()),
        )

        // 2. 2.5D Perspective Pitch Strip
        val pitchTopY = h * 0.25f
        val pitchBottomY = h * 0.78f
        val topHalfW = w * 0.055f
        val bottomHalfW = w * 0.115f

        val pitchPath = Path().apply {
            moveTo(center.x - topHalfW, pitchTopY)
            lineTo(center.x + topHalfW, pitchTopY)
            lineTo(center.x + bottomHalfW, pitchBottomY)
            lineTo(center.x - bottomHalfW, pitchBottomY)
            close()
        }
        drawPath(
            path = pitchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFC5A267), PitchClay, Color(0xFFE0C28C)),
                startY = pitchTopY,
                endY = pitchBottomY,
            ),
        )
        drawPath(
            path = pitchPath,
            color = Color(0xFF9C7B47),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Popping Creases (Bowler end + Batter end)
        val bowlerCreaseY = pitchTopY + (pitchBottomY - pitchTopY) * 0.09f
        val batterCreaseY = pitchTopY + (pitchBottomY - pitchTopY) * 0.88f
        drawLine(
            color = PitchCreaseWhite,
            start = Offset(center.x - topHalfW * 1.35f, bowlerCreaseY),
            end = Offset(center.x + topHalfW * 1.35f, bowlerCreaseY),
            strokeWidth = 2.dp.toPx(),
        )
        drawLine(
            color = PitchCreaseWhite,
            start = Offset(center.x - bottomHalfW * 1.25f, batterCreaseY),
            end = Offset(center.x + bottomHalfW * 1.25f, batterCreaseY),
            strokeWidth = 2.5.dp.toPx(),
        )

        // 3. Stumps at Bowler End & Batter End
        val isWicketHit = state.animPhase == DeliveryAnimPhase.SHOT_OUTCOME && state.lastBallOutcome?.wicket == true
        for (i in -1..1) {
            // Bowler stumps
            drawLine(
                color = WillowGold,
                start = Offset(center.x + i * 4.dp.toPx(), pitchTopY),
                end = Offset(center.x + i * 4.dp.toPx(), pitchTopY - 12.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
            )
            // Batter stumps (tilt if bowled/wicket!)
            val tilt = if (isWicketHit) i * 8.dp.toPx() else 0f
            drawLine(
                color = if (isWicketHit) WicketRed else WillowGold,
                start = Offset(center.x + i * 5.5.dp.toPx(), pitchBottomY - 3.dp.toPx()),
                end = Offset(center.x + i * 5.5.dp.toPx() + tilt, pitchBottomY - 19.dp.toPx()),
                strokeWidth = 2.5.dp.toPx(),
            )
        }

        // 4. Fielders on the Outfield
        val fielderPositions = listOf(
            Offset(0.18f, 0.34f), Offset(0.82f, 0.34f),
            Offset(0.24f, 0.56f), Offset(0.76f, 0.56f),
            Offset(0.32f, 0.24f), Offset(0.68f, 0.24f),
            Offset(0.14f, 0.70f), Offset(0.86f, 0.70f),
            Offset(0.50f, 0.14f), Offset(0.50f, 0.87f),
        )
        fielderPositions.forEach { norm ->
            val pos = Offset(w * norm.x, h * norm.y)
            drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = pos.copy(y = pos.y + 2.dp.toPx()))
            drawCircle(color = fieldingColor, radius = 5.5.dp.toPx(), center = pos)
            drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = pos, style = Stroke(width = 1.2.dp.toPx()))
        }

        // Batter indicator at crease
        val batterPos = Offset(center.x - 14.dp.toPx(), batterCreaseY - 4.dp.toPx())
        drawCircle(color = battingColor, radius = 7.dp.toPx(), center = batterPos)
        drawCircle(color = WillowGold, radius = 7.dp.toPx(), center = batterPos, style = Stroke(width = 1.5.dp.toPx()))

        // 5. Interactive Batting Radial Aim Line OR Bowling Pitch Reticle
        if (state.userBattingNow) {
            val rad = state.shotAngleDeg * (PI / 180.0)
            val aimLen = minOf(w, h) * 0.26f
            val aimEnd = Offset(
                center.x + (cos(rad) * aimLen).toFloat(),
                batterCreaseY + (sin(rad) * aimLen).toFloat(),
            )
            drawLine(
                color = OutfieldEmerald.copy(alpha = 0.85f),
                start = Offset(center.x, batterCreaseY),
                end = aimEnd,
                strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
            drawCircle(color = OutfieldEmerald, radius = 5.dp.toPx(), center = aimEnd)
        } else {
            val targetY = pitchTopY + (pitchBottomY - pitchTopY) * state.targetLength.normalizedY
            val halfWAtY = topHalfW + (bottomHalfW - topHalfW) * state.targetLength.normalizedY
            val targetX = center.x + state.targetLine.normalizedX * halfWAtY * 2.1f
            drawCircle(
                color = HawkeyeCyan.copy(alpha = 0.28f),
                radius = 14.dp.toPx(),
                center = Offset(targetX, targetY),
            )
            drawCircle(
                color = HawkeyeCyan,
                radius = 10.dp.toPx(),
                center = Offset(targetX, targetY),
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(color = HawkeyeCyan, radius = 3.dp.toPx(), center = Offset(targetX, targetY))
        }

        // 6. Animated Delivery & Shot Flight
        when (state.animPhase) {
            DeliveryAnimPhase.BOWLER_RUNUP -> {
                val runupY = pitchTopY - 22.dp.toPx() + (state.deliveryProgress * 22.dp.toPx())
                drawCircle(color = fieldingColor, radius = 7.dp.toPx(), center = Offset(center.x + 12.dp.toPx(), runupY))
                drawCircle(color = ballColor, radius = 4.dp.toPx(), center = Offset(center.x + 8.dp.toPx(), runupY))
            }
            DeliveryAnimPhase.BALL_APPROACH -> {
                val t = state.deliveryProgress.coerceIn(0f, 1f)
                val bounceT = 0.62f
                val ballY = bowlerCreaseY + (batterCreaseY - bowlerCreaseY) * t
                val halfWAtT = topHalfW + (bottomHalfW - topHalfW) * t
                val lineOffset = state.targetLine.normalizedX * halfWAtT * 1.4f * t
                val arcHeight = if (t < bounceT) {
                    sin((t / bounceT) * PI).toFloat() * 14.dp.toPx()
                } else {
                    sin(((t - bounceT) / (1f - bounceT)) * PI).toFloat() * 10.dp.toPx()
                }
                val ballPos = Offset(center.x + lineOffset, ballY - arcHeight)

                // Pitch bounce marker
                if (t >= bounceT - 0.1f) {
                    val bounceY = bowlerCreaseY + (batterCreaseY - bowlerCreaseY) * bounceT
                    drawCircle(
                        color = WillowGold.copy(alpha = 0.45f),
                        radius = 7.dp.toPx(),
                        center = Offset(center.x + lineOffset * 0.7f, bounceY),
                    )
                }

                // Ball shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.35f),
                    radius = (3.5f + t * 2.5f).dp.toPx(),
                    center = Offset(center.x + lineOffset, ballY + 2.dp.toPx()),
                )

                // Timing sweet-spot ring near batter crease
                if (state.userBattingNow) {
                    val sweetDiff = kotlin.math.abs(t - 0.85f)
                    val ringColor = if (sweetDiff < 0.09f) OutfieldEmerald else WillowGold.copy(alpha = 0.65f)
                    val ringRadius = (28f - t * 14f).coerceAtLeast(11f).dp.toPx()
                    drawCircle(
                        color = ringColor,
                        radius = ringRadius,
                        center = Offset(center.x, batterCreaseY),
                        style = Stroke(width = if (sweetDiff < 0.09f) 3.5.dp.toPx() else 2.dp.toPx()),
                    )
                }

                drawCircle(
                    color = ballColor,
                    radius = (4f + t * 2.8f).dp.toPx(),
                    center = ballPos,
                )
            }
            DeliveryAnimPhase.SHOT_OUTCOME -> {
                val outcome = state.lastBallOutcome
                if (outcome != null && !outcome.wicket && outcome.runs > 0) {
                    val rad = outcome.shotAngleDeg * (PI / 180.0)
                    val maxDist = when {
                        outcome.six -> outerRx * 1.05f
                        outcome.boundaryFour -> outerRx * 0.96f
                        outcome.runs >= 2 -> outerRx * 0.68f
                        else -> outerRx * 0.44f
                    }
                    val dist = maxDist * state.shotFlightProgress.coerceIn(0f, 1f)
                    val startPt = Offset(center.x, batterCreaseY)
                    val endPt = Offset(
                        center.x + (cos(rad) * dist).toFloat(),
                        batterCreaseY + (sin(rad) * dist * 0.72f).toFloat(),
                    )
                    val trailColor = when {
                        outcome.six -> WillowGold
                        outcome.boundaryFour -> OutfieldEmerald
                        else -> Color.White.copy(alpha = 0.85f)
                    }
                    drawLine(
                        color = trailColor.copy(alpha = 0.7f),
                        start = startPt,
                        end = endPt,
                        strokeWidth = 3.dp.toPx(),
                    )
                    drawCircle(color = ballColor, radius = 5.5.dp.toPx(), center = endPt)
                }
            }
            DeliveryAnimPhase.READY -> Unit
        }

        // Subtle timing bar overlay at top of canvas during BALL_APPROACH / READY
        if (state.userBattingNow && state.animPhase == DeliveryAnimPhase.BALL_APPROACH) {
            val barW = w * 0.56f
            val barLeft = (w - barW) * 0.5f
            val barTop = h * 0.06f
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.55f),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW, 10.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx()),
            )
            // Green sweet spot in middle
            val sweetW = barW * 0.16f * state.setup.difficulty.timingWindowScale
            drawRoundRect(
                color = OutfieldEmerald,
                topLeft = Offset(center.x - sweetW * 0.5f, barTop),
                size = Size(sweetW, 10.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            // Moving cursor
            val cursorX = barLeft + barW * state.timingCursor.coerceIn(0f, 1f)
            drawCircle(
                color = WillowGold,
                radius = 7.dp.toPx(),
                center = Offset(cursorX, barTop + 5.dp.toPx()),
            )
        }
    }
}
