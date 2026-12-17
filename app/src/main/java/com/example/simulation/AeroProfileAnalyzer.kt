package com.example.simulation

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max

data class AeroProfileMetrics(
    val noseSlopeDegrees: Float,
    val frontalArea: Float,
    val rearDownforceKick: Float
)

data class PhotoAeroResult(
    val profile: List<ProfilePoint>,
    val primaryColorArgb: Long,
    val accentColorArgb: Long
)

object AeroProfileAnalyzer {

    private const val SAMPLE_COUNT = 28

    fun defaultWedgeProfile(): List<ProfilePoint> = listOf(
        ProfilePoint(0.00f, 0.56f),
        ProfilePoint(0.10f, 0.58f),
        ProfilePoint(0.22f, 0.72f),
        ProfilePoint(0.36f, 0.85f),
        ProfilePoint(0.50f, 0.86f),
        ProfilePoint(0.66f, 0.68f),
        ProfilePoint(0.82f, 0.44f),
        ProfilePoint(1.00f, 0.24f)
    )

    /**
     * Resamples a user's freehand stroke into an ordered 28-point aerodynamic hull silhouette
     * from rear (x=0f) to front nose (x=1f), faithfully preserving exact drawn Y contours.
     */
    fun resampleDrawnPoints(rawPoints: List<ProfilePoint>): List<ProfilePoint> {
        if (rawPoints.size < 2) return defaultWedgeProfile()
        // Average duplicate/nearly-vertical jitter points while keeping exact shape progression
        val sorted = rawPoints.sortedBy { it.x }
        val minX = sorted.first().x
        val maxX = sorted.last().x
        val spanX = (maxX - minX).coerceAtLeast(0.12f)

        val result = ArrayList<ProfilePoint>(SAMPLE_COUNT)
        for (i in 0 until SAMPLE_COUNT) {
            val targetNx = i.toFloat() / (SAMPLE_COUNT - 1)
            val worldX = minX + targetNx * spanX
            var yVal = sorted.first().y
            for (j in 0 until sorted.size - 1) {
                val p0 = sorted[j]
                val p1 = sorted[j + 1]
                if (worldX >= p0.x && worldX <= p1.x) {
                    val seg = (p1.x - p0.x).coerceAtLeast(0.0001f)
                    val t = ((worldX - p0.x) / seg).coerceIn(0f, 1f)
                    yVal = p0.y + (p1.y - p0.y) * t
                    break
                } else if (worldX > p1.x) {
                    yVal = p1.y
                }
            }
            result.add(ProfilePoint(targetNx, yVal.coerceIn(0.06f, 1.0f)))
        }
        return result
    }

    /**
     * Extracts an aerodynamic top-contour silhouette and vehicle paint colors from any posted photo.
     * Compares pixels against the photo's corner background color to isolate the drawn/photographed subject.
     */
    fun extractFromBitmap(bitmap: Bitmap): PhotoAeroResult {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)

        // Sample corners for background color reference
        val corners = listOf(
            bitmap.getPixel(0, 0),
            bitmap.getPixel(w - 1, 0),
            bitmap.getPixel(0, (h * 0.2f).toInt().coerceIn(0, h - 1)),
            bitmap.getPixel(w - 1, (h * 0.2f).toInt().coerceIn(0, h - 1))
        )
        val bgR = corners.sumOf { (it shr 16) and 0xFF } / 4
        val bgG = corners.sumOf { (it shr 8) and 0xFF } / 4
        val bgB = corners.sumOf { it and 0xFF } / 4

        val profile = ArrayList<ProfilePoint>(SAMPLE_COUNT)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var fgCount = 0L

        for (i in 0 until SAMPLE_COUNT) {
            val nx = i.toFloat() / (SAMPLE_COUNT - 1)
            val px = (nx * (w - 1)).toInt().coerceIn(0, w - 1)
            var topSubjectY = -1
            var bottomSubjectY = -1

            for (py in 0 until h step 2) {
                val c = bitmap.getPixel(px, py)
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val diff = abs(r - bgR) + abs(g - bgG) + abs(b - bgB)
                val isForeground = diff > 68
                if (isForeground) {
                    if (topSubjectY < 0) topSubjectY = py
                    bottomSubjectY = py
                    rSum += r
                    gSum += g
                    bSum += b
                    fgCount++
                }
            }

            val heightNorm = if (topSubjectY >= 0 && bottomSubjectY > topSubjectY) {
                ((bottomSubjectY - topSubjectY).toFloat() / h.toFloat()).coerceIn(0.18f, 1.0f)
            } else {
                // Smooth fallback silhouette curve if column matched background
                0.42f + 0.35f * kotlin.math.sin(nx * 3.14159f)
            }
            profile.add(ProfilePoint(nx, heightNorm))
        }

        // Normalize profile height so peak hits ~0.88f
        val peak = profile.maxOfOrNull { it.y }?.coerceAtLeast(0.25f) ?: 1f
        val normalizedProfile = profile.map {
            it.copy(y = (it.y / peak * 0.88f).coerceIn(0.15f, 0.96f))
        }

        val avgR = if (fgCount > 0) (rSum / fgCount).toInt().coerceIn(20, 235) else 25
        val avgG = if (fgCount > 0) (gSum / fgCount).toInt().coerceIn(20, 235) else 140
        val avgB = if (fgCount > 0) (bSum / fgCount).toInt().coerceIn(20, 235) else 135

        val primaryArgb = (0xFFL shl 24) or (avgR.toLong() shl 16) or (avgG.toLong() shl 8) or avgB.toLong()
        val accR = (avgR + 55).coerceAtMost(255)
        val accG = (avgG + 55).coerceAtMost(255)
        val accB = (avgB + 55).coerceAtMost(255)
        val accentArgb = (0xFFL shl 24) or (accR.toLong() shl 16) or (accG.toLong() shl 8) or accB.toLong()

        return PhotoAeroResult(
            profile = normalizedProfile,
            primaryColorArgb = primaryArgb,
            accentColorArgb = accentArgb
        )
    }

    fun computeMetrics(profile: List<ProfilePoint>): AeroProfileMetrics {
        if (profile.size < 4) {
            return AeroProfileMetrics(noseSlopeDegrees = 35f, frontalArea = 0.65f, rearDownforceKick = 0.4f)
        }
        val peakY = profile.maxOf { it.y }.coerceIn(0.2f, 1.0f)
        val nosePoint = profile.last()
        val midFrontIdx = (profile.size * 0.65f).toInt().coerceIn(0, profile.size - 2)
        val midFront = profile[midFrontIdx]

        // Low tapered nose relative to cabin height -> sleek 22-35 deg wedge;
        // high blunt nose -> steep 62-75 deg wind wall.
        val taperRatio = (nosePoint.y / peakY).coerceIn(0.15f, 1.0f)
        val frontDrop = ((midFront.y - nosePoint.y) / peakY).coerceIn(0f, 1f)
        val slopeDeg = (20f + taperRatio * 48f + (1f - frontDrop) * 10f).coerceIn(20f, 75f)

        val rearPoint = profile.first()
        val quarterIdx = (profile.size * 0.25f).toInt().coerceIn(1, profile.size - 1)
        val quarterPoint = profile[quarterIdx]
        val rearKick = ((rearPoint.y - quarterPoint.y) * 2.2f + 0.35f).coerceIn(0f, 1f)

        return AeroProfileMetrics(
            noseSlopeDegrees = slopeDeg,
            frontalArea = peakY,
            rearDownforceKick = rearKick
        )
    }
}
