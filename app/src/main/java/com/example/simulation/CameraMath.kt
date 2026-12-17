package com.example.simulation

import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class ProjectedPoint(
    val sx: Float,
    val sy: Float,
    val depth: Float,
    val scale: Float,
    val visible: Boolean
)

class MutableProjectedPoint(
    var sx: Float = 0f,
    var sy: Float = 0f,
    var depth: Float = 0f,
    var scale: Float = 0f,
    var visible: Boolean = false
)

class CameraBasis(
    var camX: Float,
    var camY: Float,
    var camZ: Float,
    var fx: Float,
    var fy: Float,
    var fz: Float,
    var rx: Float,
    var ry: Float,
    var rz: Float,
    var ux: Float,
    var uy: Float,
    var uz: Float,
    var focalLength: Float,
    var halfW: Float,
    var halfH: Float
) {
    fun project(wx: Float, wy: Float, wz: Float): ProjectedPoint {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ

        val vz = dx * fx + dy * fy + dz * fz
        if (vz <= 0.12f) {
            return ProjectedPoint(0f, 0f, vz, 0f, false)
        }
        val safeVz = vz.coerceAtLeast(0.16f)
        val vx = dx * rx + dy * ry + dz * rz
        val vy = dx * ux + dy * uy + dz * uz
        val scale = focalLength / safeVz
        return ProjectedPoint(
            sx = halfW + vx * scale,
            sy = halfH - vy * scale,
            depth = vz,
            scale = scale,
            visible = true
        )
    }

    fun projectInto(wx: Float, wy: Float, wz: Float, out: MutableProjectedPoint): Boolean {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ

        val vz = dx * fx + dy * fy + dz * fz
        if (vz <= 0.12f) {
            out.depth = vz
            out.visible = false
            return false
        }
        val safeVz = if (vz < 0.16f) 0.16f else vz
        val vx = dx * rx + dy * ry + dz * rz
        val vy = dx * ux + dy * uy + dz * uz
        val scale = focalLength / safeVz
        out.sx = halfW + vx * scale
        out.sy = halfH - vy * scale
        out.depth = vz
        out.scale = scale
        out.visible = true
        return true
    }

    fun updateFrom(
        cam: Camera3D,
        width: Float,
        height: Float,
        shakeX: Float = 0f,
        shakeY: Float = 0f
    ) {
        val cosP = cos(cam.pitch)
        val sinP = sin(cam.pitch)
        val sinY = sin(cam.yaw)
        val cosY = cos(cam.yaw)

        val nextCamX = cam.targetX + cam.distance * cosP * sinY + shakeX
        val nextCamY = (cam.targetY + cam.distance * sinP + shakeY).coerceAtLeast(0.55f)
        val nextCamZ = cam.targetZ + cam.distance * cosP * cosY

        var nFx = cam.targetX - nextCamX
        var nFy = cam.targetY - nextCamY
        var nFz = cam.targetZ - nextCamZ
        val fLen = sqrt(nFx * nFx + nFy * nFy + nFz * nFz).coerceAtLeast(0.0001f)
        nFx /= fLen
        nFy /= fLen
        nFz /= fLen

        var nRx = -nFz
        val nRy = 0f
        var nRz = nFx
        val rLen = sqrt(nRx * nRx + nRz * nRz).coerceAtLeast(0.0001f)
        nRx /= rLen
        nRz /= rLen

        val nUx = nRy * nFz - nRz * nFy
        val nUy = nRz * nFx - nRx * nFz
        val nUz = nRx * nFy - nRy * nFx

        camX = nextCamX
        camY = nextCamY
        camZ = nextCamZ
        fx = nFx
        fy = nFy
        fz = nFz
        rx = nRx
        ry = nRy
        rz = nRz
        ux = nUx
        uy = nUy
        uz = nUz
        focalLength = min(width, height).coerceAtLeast(1f) * 1.15f
        halfW = width * 0.5f
        halfH = height * 0.5f
    }

    fun screenToGroundXZ(screenX: Float, screenY: Float): Pair<Float, Float> {
        val ndcX = (screenX - halfW) / focalLength
        val ndcY = -(screenY - halfH) / focalLength

        var dirX = fx + rx * ndcX + ux * ndcY
        var dirY = fy + ry * ndcX + uy * ndcY
        var dirZ = fz + rz * ndcX + uz * ndcY
        val len = sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ).coerceAtLeast(0.0001f)
        dirX /= len
        dirY /= len
        dirZ /= len

        return if (dirY < -0.04f && camY > 0.1f) {
            val t = (-camY / dirY).coerceIn(0.5f, 45f)
            val gx = (camX + t * dirX).coerceIn(-9.2f, 9.2f)
            val gz = (camZ + t * dirZ).coerceIn(-9.2f, 9.2f)
            gx to gz
        } else {
            val hLen = sqrt(dirX * dirX + dirZ * dirZ).coerceAtLeast(0.0001f)
            val gx = (dirX / hLen * 9.0f).coerceIn(-9.2f, 9.2f)
            val gz = (dirZ / hLen * 9.0f).coerceIn(-9.2f, 9.2f)
            gx to gz
        }
    }

    companion object {
        fun build(
            cam: Camera3D,
            width: Float,
            height: Float,
            shakeX: Float = 0f,
            shakeY: Float = 0f
        ): CameraBasis {
            val basis = CameraBasis(
                0f, 0f, 0f,
                0f, 0f, 0f,
                0f, 0f, 0f,
                0f, 0f, 0f,
                1f, 0f, 0f
            )
            basis.updateFrom(cam, width, height, shakeX, shakeY)
            return basis
        }
    }
}
