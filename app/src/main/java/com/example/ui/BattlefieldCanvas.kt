package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.simulation.AeroSourceMode
import com.example.simulation.AuxGearPart
import com.example.simulation.Camera3D
import com.example.simulation.CameraBasis
import com.example.simulation.CameraOpticsMode
import com.example.simulation.DeployedProbe
import com.example.simulation.InstrumentPod
import com.example.simulation.InteractionMode
import com.example.simulation.InterceptorMaterial
import com.example.simulation.MutableProjectedPoint
import com.example.simulation.ParticleShape
import com.example.simulation.ProbeType
import com.example.simulation.ProfilePoint
import com.example.simulation.PropState
import com.example.simulation.PropType
import com.example.simulation.ScenarioPreset
import com.example.simulation.TornadoEngine
import com.example.simulation.TornadoVehicleEntity
import com.example.simulation.VehicleChassis
import com.example.simulation.VortexCore
import com.example.simulation.WeldSlot
import com.example.simulation.WorldProp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TWO_PI = (2.0 * PI).toFloat()
private const val CMD_PROP = 0
private const val CMD_VEHICLE = 1
private const val CMD_PROBE = 2
private const val CMD_PARTICLE = 3
private const val CMD_FUNNEL_COLLAR = 4
private const val CMD_FUNNEL_RING = 5
private const val CMD_SUB_FUNNEL = 6
private const val CMD_BUNKER = 7
private const val CMD_HIGHWAY_GANTRY = 8
private const val MAX_EXTRUDE_QUADS = 128

private val COLOR_PLAINS_GREEN = Color(0xFF5FC424)
private val COLOR_SKY_STANDARD = Color(0xFF58585C)
private val COLOR_SKY_FIRENADO = Color(0xFF4A3735)
private val COLOR_RIDGE_DARK = Color(0x994A5B23)
private val COLOR_RIDGE_SOFT = Color(0x44556D25)
private val COLOR_LIGHT_GRASS = Color(0x3D66CE2A)
private val COLOR_DARK_GRASS = Color(0x3D55B61E)
private val COLOR_SHOULDER = Color(0xFF798620)
private val COLOR_ROAD_BASE = Color(0xFF94701B)
private val COLOR_ROAD_CROWN = Color(0xFFA37E24)
private val COLOR_SCAR_SCORCHED = Color(0xFF1F1209)
private val COLOR_SCAR_DIRT = Color(0xFF292016)
private val COLOR_SHADOW_PROP = Color(0x55000000)
private val COLOR_SHADOW_VEH = Color(0x66000000)
private val COLOR_SUCTION_STD = Color(0x552DD4BF)
private val COLOR_SUCTION_FIRE = Color(0x66FF6B2B)
private val COLOR_BOX_EDGE = Color(0x28000000)
private val COLOR_RAIN = Color(0x44CBD5E1)
private val COLOR_FLASH_SKY = Color(0xFFBAE6FD)
private val COLOR_BOLT_GLOW = Color(0xFF38BDF8)
private val COLOR_STEEL = Color(0xFF94A3B8)
private val COLOR_GLASS = Color(0xFF0F172A)
private val COLOR_WHEEL_TIRE = Color(0xFF0F172A)
private val COLOR_WHEEL_RIM = Color(0xFF64748B)
private val COLOR_AIRBAG_BELLOW = Color(0xFF1F2937)
private val COLOR_AIRBAG_SLAM = Color(0xFF2DD4BF)
private val COLOR_AIRBAG_HIGH = Color(0xFFF59E0B)
private val COLOR_AIRBAG_MID = Color(0xFF38BDF8)
private val COLOR_MAT_TUNGSTEN = Color(0xFFF59E0B)
private val COLOR_MAT_STEEL = Color(0xFF64748B)
private val COLOR_MAT_LINEX = Color(0xFF1E293B)
private val COLOR_MAT_KEVLAR = Color(0xFF14B8A6)
private val COLOR_MAT_POLY = Color(0xCC38BDF8)
private val COLOR_MAT_TITANIUM = Color(0xFFE2E8F0)
private val COLOR_HEADLIGHT = Color(0xFFFEF08A)
private val COLOR_IMAX_BAR = Color(0xE805070A)
private val COLOR_IMAX_TICK = Color(0xCCFFFFFF)
private val COLOR_FLIR_BG = Color(0x571E103C)
private val COLOR_NVG_BG = Color(0xFF041108)
private val COLOR_NVG_VIGNETTE = Color(0xB8020804)
private val COLOR_NVG_SCANLINE = Color(0x24000000)
private val COLOR_MUD_DARK = Color(0xFF4A2E14)
private val COLOR_MUD_MID = Color(0xFF6B4423)
private val COLOR_RAIN_STREAK = Color(0xFFBAE6FD)
private val COLOR_RAIN_DARK_SHEEN = Color(0xFF1E293B)

private val STAIN_SPLASH_X = floatArrayOf(-0.34f, 0.28f, -0.14f, 0.36f, -0.40f, 0.06f, 0.22f, -0.24f)
private val STAIN_SPLASH_Z = floatArrayOf(0.36f, 0.28f, 0.14f, -0.12f, -0.28f, 0.42f, -0.34f, 0.02f)

private val STROKE_BOX_EDGE = Stroke(width = 1f)
private val STROKE_SUCTION = Stroke(width = 2.4f)
private val STROKE_BOLT_GLOW = Stroke(width = 14f, cap = StrokeCap.Round)
private val STROKE_BOLT_CORE = Stroke(width = 4.5f, cap = StrokeCap.Round)
private val STROKE_INFLOW = Stroke(width = 3.2f, cap = StrokeCap.Round)
private val STROKE_NVG_RETICLE = Stroke(width = 2.2f)

private val BOX_FACES = arrayOf(
    intArrayOf(4, 5, 6, 7),
    intArrayOf(0, 1, 5, 4),
    intArrayOf(2, 3, 7, 6),
    intArrayOf(1, 2, 6, 5),
    intArrayOf(3, 0, 4, 7)
)
private val BOX_FACE_SHADES = floatArrayOf(1.08f, 0.78f, 0.94f, 0.86f, 0.72f)

private val PYRAMID_TRIS = arrayOf(
    intArrayOf(0, 1, 4),
    intArrayOf(1, 2, 4),
    intArrayOf(2, 3, 4),
    intArrayOf(3, 0, 4)
)
private val PYRAMID_TRI_SHADES = floatArrayOf(0.80f, 0.92f, 1.05f, 0.74f)

private val RING_COS_12 = FloatArray(13) { i -> cos((i / 12f) * TWO_PI) }
private val RING_SIN_12 = FloatArray(13) { i -> sin((i / 12f) * TWO_PI) }
private val RING_COS_14 = FloatArray(15) { i -> cos((i / 14f) * TWO_PI) }
private val RING_SIN_14 = FloatArray(15) { i -> sin((i / 14f) * TWO_PI) }

private class RenderCmd {
    var kind: Int = 0
    var depth: Float = 0f
    var prop: WorldProp? = null
    var vehicle: TornadoVehicleEntity? = null
    var probe: DeployedProbe? = null

    // Particle / Funnel fields
    var sx: Float = 0f
    var sy: Float = 0f
    var radius: Float = 0f
    var rot: Float = 0f
    var argb: Long = 0L
    var alpha: Float = 1f
    var shape: ParticleShape = ParticleShape.LEAF

    // Funnel ring / sub-funnel / collar fields
    var cx: Float = 0f
    var cy: Float = 0f
    var cz: Float = 0f
    var t: Float = 0f
    var swirlAngle: Float = 0f
    var efLevel: Float = 0f
    var isFirenado: Boolean = false
    var subIdx: Int = 0
    var subCount: Int = 0
    var maxHeight: Float = 0f
    var baseRadius: Float = 0f
}

private class RenderScratch {
    val basis = CameraBasis.build(Camera3D(), 1f, 1f)
    val path = Path()
    val sheathPath = Path()
    val ringPath = Path()
    val ribbonPath = Path()
    val subPath = Path()
    val inflowPath = Path()
    val boltPath = Path()

    val pt0 = MutableProjectedPoint()
    val pt1 = MutableProjectedPoint()
    val pt2 = MutableProjectedPoint()
    val pt3 = MutableProjectedPoint()
    val tmpProj = MutableProjectedPoint()
    val horizonProj = MutableProjectedPoint()

    val rotOut = FloatArray(3)
    val rotOutA = FloatArray(3)
    val rotOutB = FloatArray(3)
    val boxProj = Array(8) { MutableProjectedPoint() }
    val faceDepth = FloatArray(5)
    val faceOrder = IntArray(5)

    val pyrProj = Array(5) { MutableProjectedPoint() }
    val triDepth = FloatArray(4)
    val triOrder = IntArray(4)

    // Scratch buffers for extruded custom drawn / photo vehicles
    val extPts = Array(MAX_EXTRUDE_QUADS) { FloatArray(8) } // x0,y0, x1,y1, x2,y2, x3,y3
    val extColors = Array(MAX_EXTRUDE_QUADS) { Color.Black }
    val extDepths = FloatArray(MAX_EXTRUDE_QUADS)
    val extOrder = IntArray(MAX_EXTRUDE_QUADS)
    val extRowLeft = Array(2) { MutableProjectedPoint() }
    val extRowLeftTop = Array(2) { MutableProjectedPoint() }
    val extRowRight = Array(2) { MutableProjectedPoint() }
    val extRowRightTop = Array(2) { MutableProjectedPoint() }
    val extCapPts = Array(4) { MutableProjectedPoint() }

    // Pre-allocated command pool (no closures allocated per frame!)
    val cmdPool = ArrayList<RenderCmd>(320)
    var cmdCount: Int = 0

    fun resetQueue() {
        cmdCount = 0
    }

    fun nextCmd(): RenderCmd {
        if (cmdCount >= cmdPool.size) {
            cmdPool.add(RenderCmd())
        }
        val cmd = cmdPool[cmdCount++]
        cmd.prop = null
        cmd.vehicle = null
        cmd.probe = null
        return cmd
    }

    fun sortQueueFarToNear() {
        // Insertion sort on near-sorted or small lists (~160 items): zero allocations!
        for (i in 1 until cmdCount) {
            val key = cmdPool[i]
            val keyDepth = key.depth
            var j = i - 1
            while (j >= 0 && cmdPool[j].depth < keyDepth) {
                cmdPool[j + 1] = cmdPool[j]
                j--
            }
            cmdPool[j + 1] = key
        }
    }
}

private fun loadDownsampledSkyBackdrop(context: Context): ImageBitmap? {
    return try {
        val assetPath = "assets/aistudio/IMG_20261215_123138_4be31c64.jpg"
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val targetW = 512
        var sampleSize = 1
        while (boundsOpts.outWidth / (sampleSize * 2) >= targetW) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val skyHeight = (decoded.height * 0.49f).roundToInt().coerceIn(1, decoded.height)
        val cropped = Bitmap.createBitmap(decoded, 0, 0, decoded.width, skyHeight)
        if (cropped !== decoded) {
            decoded.recycle()
        }
        cropped.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun BattlefieldCanvas(
    engine: TornadoEngine,
    onFrameStep: (Long, Float) -> Unit,
    onTapOrStart: (Float, Float, Float, Float) -> Unit,
    onDrag: (Float, Float, Float, Float, Float, Float) -> Unit,
    onPinchZoom: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    val context = LocalContext.current
    var mapBackdrop by remember(context) { mutableStateOf<ImageBitmap?>(null) }
    val scratch = remember { RenderScratch() }

    LaunchedEffect(context) {
        mapBackdrop = withContext(Dispatchers.IO) {
            loadDownsampledSkyBackdrop(context)
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    onFrameStep(nanos, dt)
                }
                lastNanos = nanos
                frameTick = nanos
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var lastBuildX = -999f
                var lastBuildY = -999f
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    lastBuildX = firstDown.position.x
                    lastBuildY = firstDown.position.y
                    onTapOrStart(firstDown.position.x, firstDown.position.y, w, h)

                    do {
                        val event = awaitPointerEvent()
                        var pressedCount = 0
                        for (i in 0 until event.changes.size) {
                            if (event.changes[i].pressed) pressedCount++
                        }
                        if (pressedCount >= 2) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            if (zoom != 1f) onPinchZoom(zoom)
                            if (pan != Offset.Zero) {
                                engine.orbitCamera(-pan.x * 0.004f, pan.y * 0.004f)
                            }
                            for (i in 0 until event.changes.size) {
                                val c = event.changes[i]
                                if (c.positionChanged()) c.consume()
                            }
                        } else if (pressedCount == 1) {
                            val change = event.changes[0]
                            if (change.positionChanged()) {
                                val delta = change.position - change.previousPosition
                                if (engine.interactionMode == InteractionMode.BUILD_PROPS) {
                                    val dx = change.position.x - lastBuildX
                                    val dy = change.position.y - lastBuildY
                                    if (dx * dx + dy * dy > 3600f) {
                                        lastBuildX = change.position.x
                                        lastBuildY = change.position.y
                                        onTapOrStart(change.position.x, change.position.y, w, h)
                                    }
                                } else {
                                    onDrag(change.position.x, change.position.y, delta.x, delta.y, w, h)
                                }
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTick

        val w = size.width
        val h = size.height
        val basis = scratch.basis

        val shakeAmp = engine.screenShakeAmount * 0.24f
        val shakeX = if (shakeAmp > 0.01f) sin(engine.elapsedTime * 57f) * shakeAmp else 0f
        val shakeY = if (shakeAmp > 0.01f) cos(engine.elapsedTime * 71f) * shakeAmp else 0f

        basis.updateFrom(engine.camera, w, h, shakeX, shakeY)

        if (engine.isTestingIntercept) {
            draw3DWindTunnelEnvironment(engine, scratch, basis, w, h)

            val vehicles = engine.vehicles
            val leadVehicle = if (vehicles.isNotEmpty()) vehicles[vehicles.size - 1] else null
            if (leadVehicle != null) {
                val sRad = leadVehicle.spec.chassis.bodyLength * 0.58f * (1f - leadVehicle.y * 0.08f).coerceIn(0.4f, 1f)
                draw3DGroundDisk(scratch, basis, leadVehicle.x, 0.02f, leadVehicle.z, sRad, COLOR_SHADOW_VEH)
            }

            scratch.resetQueue()
            val tmpProj = scratch.tmpProj
            if (leadVehicle != null) {
                if (engine.config.isInteriorCam) {
                    draw3DInteriorHoodEdge(scratch, basis, leadVehicle)
                } else if (basis.projectInto(leadVehicle.x, leadVehicle.y + 0.25f, leadVehicle.z, tmpProj)) {
                    val cmd = scratch.nextCmd()
                    cmd.kind = CMD_VEHICLE
                    cmd.depth = tmpProj.depth
                    cmd.vehicle = leadVehicle
                }
            }

            val particles = engine.particles
            for (i in 0 until particles.size) {
                val p = particles[i]
                if (basis.projectInto(p.x, p.y, p.z, tmpProj)) {
                    val cmd = scratch.nextCmd()
                    cmd.kind = CMD_PARTICLE
                    cmd.depth = tmpProj.depth
                    cmd.sx = tmpProj.sx
                    cmd.sy = tmpProj.sy
                    cmd.radius = (p.size * tmpProj.scale).coerceIn(2f, 16f)
                    cmd.rot = p.rotation
                    cmd.argb = p.colorArgb
                    cmd.alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                    cmd.shape = p.shape
                }
            }

            scratch.sortQueueFarToNear()
            for (i in 0 until scratch.cmdCount) {
                val cmd = scratch.cmdPool[i]
                when (cmd.kind) {
                    CMD_VEHICLE -> cmd.vehicle?.let { draw3DVehicle(scratch, basis, it) }
                    CMD_PARTICLE -> drawWindTunnelStreakParticle(engine, cmd)
                }
            }

            draw3DWindTunnelTurbineAndGlass(engine, scratch, basis)
            drawCameraOpticsOverlay(engine, scratch, basis, w, h)
            return@Canvas
        }

        // 1. Overcast Storm Sky, Horizon & Vibrant Green Field Base
        draw3DSky(engine, scratch, basis, w, h, mapBackdrop)

        // 2. 3D Terrain: Highway/City/Village/Bunker OR Classic Green Plains Road
        draw3DTerrain(engine, scratch, basis)

        // 3. 3D Ground Scars
        val scars = engine.scars
        for (i in 0 until scars.size) {
            val scar = scars[i]
            val col = if (scar.scorched) {
                COLOR_SCAR_SCORCHED.copy(alpha = scar.intensity * 0.55f)
            } else {
                COLOR_SCAR_DIRT.copy(alpha = scar.intensity * 0.44f)
            }
            draw3DGroundDisk(scratch, basis, scar.x, 0.015f, scar.z, scar.radius, col)
        }

        // 4. 3D Shockwaves
        val shockwaves = engine.shockwaves
        for (i in 0 until shockwaves.size) {
            val sw = shockwaves[i]
            draw3DRing(
                scratch = scratch,
                basis = basis,
                wx = sw.x,
                wy = sw.y,
                wz = sw.z,
                radius = sw.radius,
                color = Color(sw.colorArgb).copy(alpha = sw.alpha.coerceIn(0f, 1f)),
                strokeWidth = 4f + sw.alpha * 4f,
                segments = 18
            )
        }

        // 5. Suction Ring Indicator on Ground
        if (engine.interactionMode == InteractionMode.STEER_STORM) {
            val vortex = engine.primaryVortex
            val suctionRadius = 1.65f + engine.config.efLevel * 0.62f + vortex.pulseBoost * 1.7f
            draw3DRing(
                scratch = scratch,
                basis = basis,
                wx = vortex.x,
                wy = 0.03f,
                wz = vortex.z,
                radius = suctionRadius,
                color = if (engine.config.isFirenado) COLOR_SUCTION_FIRE else COLOR_SUCTION_STD,
                strokeWidth = 2.4f,
                segments = 20
            )
        }

        // 6. Ground Shadows for Props & Vehicles
        val props = engine.props
        for (i in 0 until props.size) {
            val prop = props[i]
            if (prop.state == PropState.DESTROYED) continue
            val shadowRadius = when (prop.type) {
                PropType.HOUSE, PropType.BARN -> 0.62f
                PropType.WATER_TOWER, PropType.FUEL_TANK -> 0.48f
                PropType.TREE -> 0.40f
                PropType.CAR -> 0.42f
                PropType.COW -> 0.24f
                PropType.CITY_BUILDING -> 0.68f
                PropType.TOWN_HALL -> 0.92f
            } * (1f - prop.y * 0.08f).coerceIn(0.35f, 1f)
            draw3DGroundDisk(scratch, basis, prop.x, 0.02f, prop.z, shadowRadius, COLOR_SHADOW_PROP)
        }
        val vehicles = engine.vehicles
        for (i in 0 until vehicles.size) {
            val vehicle = vehicles[i]
            val sRad = vehicle.spec.chassis.bodyLength * 0.58f * (1f - vehicle.y * 0.08f).coerceIn(0.4f, 1f)
            draw3DGroundDisk(scratch, basis, vehicle.x, 0.02f, vehicle.z, sRad, COLOR_SHADOW_VEH)
        }

        // 7. Depth-Sorted 3D Drawables using pooled RenderCmds (zero closures/frame!)
        scratch.resetQueue()
        val tmpProj = scratch.tmpProj

        for (i in 0 until props.size) {
            val prop = props[i]
            if (prop.state == PropState.DESTROYED) continue
            if (basis.projectInto(prop.x, prop.y, prop.z, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_PROP
                cmd.depth = tmpProj.depth
                cmd.prop = prop
            }
        }

        val leadVehicle = if (vehicles.isNotEmpty()) vehicles[vehicles.size - 1] else null
        for (i in 0 until vehicles.size) {
            val vehicle = vehicles[i]
            if (engine.config.isInteriorCam && vehicle === leadVehicle) {
                draw3DInteriorHoodEdge(scratch, basis, vehicle)
                continue
            }
            if (basis.projectInto(vehicle.x, vehicle.y + 0.25f, vehicle.z, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_VEHICLE
                cmd.depth = tmpProj.depth
                cmd.vehicle = vehicle
            }
        }

        val probes = engine.probes
        for (i in 0 until probes.size) {
            val probe = probes[i]
            if (basis.projectInto(probe.x, probe.y + 0.1f, probe.z, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_PROBE
                cmd.depth = tmpProj.depth
                cmd.probe = probe
            }
        }

        val particles = engine.particles
        for (i in 0 until particles.size) {
            val p = particles[i]
            if (basis.projectInto(p.x, p.y, p.z, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_PARTICLE
                cmd.depth = tmpProj.depth
                cmd.sx = tmpProj.sx
                cmd.sy = tmpProj.sy
                cmd.radius = (p.size * tmpProj.scale).coerceIn(2f, 18f)
                cmd.rot = p.rotation
                cmd.argb = p.colorArgb
                cmd.alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                cmd.shape = p.shape
            }
        }

        // Queue 3D Funnel Rings so airborne debris passes naturally IN FRONT & BEHIND the funnel!
        val formationScale = engine.funnelFormationScale
        queue3DTornadoFunnel(
            scratch = scratch,
            basis = basis,
            vortex = engine.primaryVortex,
            efLevel = engine.config.efLevel,
            isFirenado = engine.config.isFirenado,
            elapsedTime = engine.elapsedTime,
            formationScale = formationScale
        )
        if (engine.config.isTwinVortex) {
            queue3DTornadoFunnel(
                scratch = scratch,
                basis = basis,
                vortex = engine.secondaryVortex,
                efLevel = engine.config.efLevel * 0.72f,
                isFirenado = engine.config.isFirenado,
                elapsedTime = engine.elapsedTime,
                formationScale = formationScale
            )
        }

        if (engine.currentPreset.hasBunker) {
            if (basis.projectInto(TornadoEngine.BUNKER_X, 0.5f, TornadoEngine.BUNKER_Z, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_BUNKER
                cmd.depth = tmpProj.depth
                cmd.cx = TornadoEngine.BUNKER_X
                cmd.cz = TornadoEngine.BUNKER_Z
                cmd.efLevel = engine.config.efLevel
            }
            if (basis.projectInto(-1.4f, 0.6f, 1.6f, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_HIGHWAY_GANTRY
                cmd.depth = tmpProj.depth
                cmd.cx = -1.4f
                cmd.cz = 1.6f
            }
        }

        // Sort far-to-near in place
        scratch.sortQueueFarToNear()
        val elapsed = engine.elapsedTime
        for (i in 0 until scratch.cmdCount) {
            val cmd = scratch.cmdPool[i]
            when (cmd.kind) {
                CMD_PROP -> cmd.prop?.let { draw3DProp(scratch, basis, it, elapsed) }
                CMD_VEHICLE -> cmd.vehicle?.let { draw3DVehicle(scratch, basis, it) }
                CMD_PROBE -> cmd.probe?.let { draw3DProbe(scratch, basis, it, elapsed) }
                CMD_PARTICLE -> drawParticleCmd(cmd)
                CMD_FUNNEL_COLLAR -> drawFunnelCollarCmd(scratch, basis, cmd)
                CMD_FUNNEL_RING -> drawFunnelRingCmd(scratch, basis, cmd)
                CMD_SUB_FUNNEL -> drawSubFunnelCmd(scratch, basis, cmd)
                CMD_BUNKER -> draw3DStormBunker(scratch, basis, cmd.cx, cmd.cz, elapsed, cmd.efLevel)
                CMD_HIGHWAY_GANTRY -> draw3DHighwayGantry(scratch, basis, cmd.cx, cmd.cz)
            }
        }

        // 8. 3D Overhead Supercell Wall Cloud Crown
        draw3DSupercellCloud(scratch, basis, engine.primaryVortex, engine.config.efLevel, engine.config.isFirenado)

        // 9. 3D Lightning Bolts
        val bolts = engine.bolts
        for (bi in 0 until bolts.size) {
            val bolt = bolts[bi]
            val alpha = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
            val boltPath = scratch.boltPath
            boltPath.rewind()
            var started = false
            for (i in bolt.pointsX.indices) {
                if (basis.projectInto(bolt.pointsX[i], bolt.pointsY[i], bolt.pointsZ[i], tmpProj)) {
                    if (!started) {
                        boltPath.moveTo(tmpProj.sx, tmpProj.sy)
                        started = true
                    } else {
                        boltPath.lineTo(tmpProj.sx, tmpProj.sy)
                    }
                }
            }
            if (started) {
                drawPath(boltPath, COLOR_BOLT_GLOW.copy(alpha = alpha * 0.6f), style = STROKE_BOLT_GLOW)
                drawPath(boltPath, Color.White.copy(alpha = alpha), style = STROKE_BOLT_CORE)
            }
        }

        // 10. Supercell Rain Streaks & Lightning Sky Flash
        if (engine.config.isSupercellWeather) {
            val rainCount = 30 + (engine.config.efLevel * 5.5f).toInt()
            val windTilt = 0.045f + engine.config.efLevel * 0.012f
            for (i in 0 until rainCount) {
                val seedX = ((i * 0.371f + elapsed * (0.45f + (i % 4) * 0.08f)) % 1.2f) - 0.1f
                val seedY = ((i * 0.619f + elapsed * (1.35f + (i % 3) * 0.25f)) % 1.15f) - 0.1f
                drawLine(
                    color = COLOR_RAIN,
                    start = Offset(seedX * w, seedY * h),
                    end = Offset((seedX - windTilt) * w, (seedY + 0.05f) * h),
                    strokeWidth = 1.6f
                )
            }
        }

        if (engine.skyFlashAlpha > 0.01f) {
            drawRect(color = COLOR_FLASH_SKY.copy(alpha = engine.skyFlashAlpha * 0.24f), size = size)
        }

        // 11. Night Vision, Thermal FLIR & IMAX 70mm Camera Optics Post-Processing Overlay
        drawCameraOpticsOverlay(engine, scratch, basis, w, h)

        // 12. Screen-Space Swirling Debris & Inflow Streaks Around Screen Edges
        drawScreenEdgeDebris(engine, w, h)
    }
}

private fun DrawScope.drawWindTunnelStreakParticle(engine: TornadoEngine, cmd: RenderCmd) {
    val speedFrac = (engine.windTunnelMph / 1080f).coerceIn(0.08f, 1f)
    val len = (cmd.radius * (2.2f + speedFrac * 5.5f)).coerceIn(8f, 64f)
    drawLine(
        color = Color(cmd.argb).copy(alpha = cmd.alpha * 0.85f),
        start = Offset(cmd.sx, cmd.sy),
        end = Offset(cmd.sx - len * 0.35f, cmd.sy + len * 0.12f),
        strokeWidth = (1.6f + speedFrac * 2.2f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.draw3DWindTunnelEnvironment(
    engine: TornadoEngine,
    scratch: RenderScratch,
    basis: CameraBasis,
    w: Float,
    h: Float
) {
    // Subterranean wind tunnel bay ambient background
    drawRect(color = Color(0xFF0A1018), size = Size(w, h))

    // Steel wind tunnel floor slab (x: -2.4..+2.4, z: -5.4..+5.4)
    draw3DQuad(
        scratch, basis,
        -2.45f, 0f, -5.4f,
        2.45f, 0f, -5.4f,
        2.45f, 0f, 5.4f,
        -2.45f, 0f, 5.4f,
        Color(0xFF1A222E)
    )
    // Dark safety apron flanking tunnel floor
    draw3DQuad(
        scratch, basis,
        -5.6f, -0.01f, -6.4f,
        5.6f, -0.01f, -6.4f,
        5.6f, -0.01f, 6.4f,
        -5.6f, -0.01f, 6.4f,
        Color(0xFF0E141D)
    )

    // Center test track & hydraulic anchor lock plate at (0, 0, 0)
    draw3DQuad(
        scratch, basis,
        -0.10f, 0.01f, -5.1f,
        0.10f, 0.01f, -5.1f,
        0.10f, 0.01f, 5.1f,
        -0.10f, 0.01f, 5.1f,
        Color(0xFF38BDF8).copy(alpha = 0.48f)
    )
    val speedFrac = (engine.windTunnelMph / 1080f).coerceIn(0f, 1f)
    val padColor = when {
        engine.windTunnelMph >= 760 -> Color(0xFFEF4444)
        engine.windTunnelMph >= 420 -> Color(0xFFFBBF24)
        else -> Color(0xFF2DD4BF)
    }
    draw3DRing(
        scratch = scratch,
        basis = basis,
        wx = 0f,
        wy = 0.02f,
        wz = 0f,
        radius = 1.15f,
        color = padColor.copy(alpha = 0.72f),
        strokeWidth = 3.5f,
        segments = 18
    )

    // Hazard stripe floor chevrons moving visually along wind direction
    for (zi in -4..4) {
        val zPos = zi * 1.1f
        draw3DQuad(
            scratch, basis,
            -2.32f, 0.012f, zPos - 0.07f,
            -1.95f, 0.012f, zPos - 0.07f,
            -1.95f, 0.012f, zPos + 0.07f,
            -2.32f, 0.012f, zPos + 0.07f,
            Color(0xFFFACC15).copy(alpha = 0.78f)
        )
        draw3DQuad(
            scratch, basis,
            1.95f, 0.012f, zPos - 0.07f,
            2.32f, 0.012f, zPos - 0.07f,
            2.32f, 0.012f, zPos + 0.07f,
            1.95f, 0.012f, zPos + 0.07f,
            Color(0xFFFACC15).copy(alpha = 0.78f)
        )
    }

    // Tunnel steel structural ribs (arch columns at left & right + overhead beams)
    for (zi in -4..4 step 2) {
        val zPos = zi * 1.25f
        draw3DBox(scratch, basis, -2.42f, 1.35f, zPos, 0.16f, 2.7f, 0.20f, 0f, 0f, 0f, Color(0xFF334155))
        draw3DBox(scratch, basis, 2.42f, 1.35f, zPos, 0.16f, 2.7f, 0.20f, 0f, 0f, 0f, Color(0xFF334155))
        draw3DBox(scratch, basis, 0f, 2.68f, zPos, 5.0f, 0.16f, 0.22f, 0f, 0f, 0f, Color(0xFF273240))
    }

    // Glowing aerodynamic airflow streamlines blasting horizontally along the floor & roof
    val p0 = scratch.pt0
    val p1 = scratch.pt1
    val lineColor = padColor.copy(alpha = 0.22f + speedFrac * 0.45f)
    val tOffset = (engine.elapsedTime * (2.5f + speedFrac * 8.5f)) % 2.4f
    for (lane in 0 until 7) {
        val lx = -1.65f + lane * 0.55f
        val ly = 0.25f + (lane % 3) * 0.58f
        val zHead = 4.9f - ((tOffset + lane * 0.9f) % 8.6f)
        val zTail = zHead - (1.0f + speedFrac * 1.8f)
        if (basis.projectInto(lx, ly, zHead, p0) && basis.projectInto(lx, ly, zTail, p1)) {
            drawLine(
                color = lineColor,
                start = Offset(p0.sx, p0.sy),
                end = Offset(p1.sx, p1.sy),
                strokeWidth = 2.0f + speedFrac * 2.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.draw3DWindTunnelTurbineAndGlass(
    engine: TornadoEngine,
    scratch: RenderScratch,
    basis: CameraBasis
) {
    // Semi-transparent polycarbonate wind tunnel side walls so vehicle stays clearly visible inside
    draw3DQuad(
        scratch, basis,
        -2.40f, 0.12f, -5.2f,
        -2.40f, 0.12f, 5.2f,
        -2.40f, 2.55f, 5.2f,
        -2.40f, 2.55f, -5.2f,
        Color(0x1838BDF8)
    )
    draw3DQuad(
        scratch, basis,
        2.40f, 0.12f, -5.2f,
        2.40f, 0.12f, 5.2f,
        2.40f, 2.55f, 5.2f,
        2.40f, 2.55f, -5.2f,
        Color(0x1838BDF8)
    )

    // Giant 1,080 MPH Jet Intake Fan Shroud at z = +5.35f directly ahead of the vehicle
    val fanZ = 5.35f
    val fanY = 1.32f
    val speedFrac = (engine.windTunnelMph / 1080f).coerceIn(0.05f, 1f)
    val glowColor = when {
        engine.windTunnelMph >= 760 -> Color(0xFFEF4444)
        engine.windTunnelMph >= 420 -> Color(0xFFFBBF24)
        else -> Color(0xFF38BDF8)
    }

    val pCenter = scratch.pt0
    val pEdge = scratch.pt1
    val pBlade = scratch.pt2
    if (basis.projectInto(0f, fanY, fanZ, pCenter)) {
        val rimPath = scratch.ringPath
        rimPath.rewind()
        var started = false
        for (i in 0..14) {
            val rx = RING_COS_14[i] * 1.95f
            val ry = fanY + RING_SIN_14[i] * 1.25f
            if (basis.projectInto(rx, ry, fanZ, pEdge)) {
                if (!started) {
                    rimPath.moveTo(pEdge.sx, pEdge.sy)
                    started = true
                } else {
                    rimPath.lineTo(pEdge.sx, pEdge.sy)
                }
            }
        }
        if (started) {
            rimPath.close()
            drawPath(rimPath, color = Color(0x660B121D))
            drawPath(rimPath, color = glowColor.copy(alpha = 0.78f), style = Stroke(width = 7f))
        }

        // Spinning 8-blade turbine rotor spinning faster up to 1,080 MPH
        val spinPhase = engine.elapsedTime * (4f + speedFrac * 34f)
        for (b in 0 until 8) {
            val a = spinPhase + b * (TWO_PI / 8f)
            val bx = cos(a) * 1.82f
            val by = fanY + sin(a) * 1.15f
            if (basis.projectInto(bx, by, fanZ - 0.06f, pBlade)) {
                drawLine(
                    color = Color(0xFF94A3B8).copy(alpha = 0.85f),
                    start = Offset(pCenter.sx, pCenter.sy),
                    end = Offset(pBlade.sx, pBlade.sy),
                    strokeWidth = 6.5f,
                    cap = StrokeCap.Round
                )
            }
        }
        // glowing Mach nose cone hub
        drawCircle(
            color = glowColor,
            radius = (8f + speedFrac * 8f),
            center = Offset(pCenter.sx, pCenter.sy)
        )
    }
}

private fun DrawScope.drawParticleCmd(cmd: RenderCmd) {
    val col = Color(cmd.argb).copy(alpha = cmd.alpha)
    if (cmd.shape == ParticleShape.SPARK || cmd.shape == ParticleShape.WATER || cmd.shape == ParticleShape.SMOKE) {
        drawCircle(col, radius = cmd.radius, center = Offset(cmd.sx, cmd.sy))
    } else {
        val c = cos(cmd.rot) * cmd.radius
        val s = sin(cmd.rot) * cmd.radius * 0.55f
        drawLine(
            color = col,
            start = Offset(cmd.sx - c, cmd.sy - s),
            end = Offset(cmd.sx + c, cmd.sy + s),
            strokeWidth = (cmd.radius * 0.7f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.draw3DSky(
    engine: TornadoEngine,
    scratch: RenderScratch,
    basis: CameraBasis,
    w: Float,
    h: Float,
    mapBackdrop: ImageBitmap?
) {
    val hLen = hypot(basis.fx, basis.fz).coerceAtLeast(0.001f)
    val hx = basis.fx / hLen
    val hz = basis.fz / hLen
    val horizonProj = scratch.horizonProj
    val horizonY = if (basis.projectInto(basis.camX + hx * 180f, 0f, basis.camZ + hz * 180f, horizonProj)) {
        horizonProj.sy.coerceIn(0f, h * 0.88f)
    } else {
        0f
    }

    drawRect(color = COLOR_PLAINS_GREEN, size = size)

    if (horizonY > 1f) {
        val skyBase = if (engine.config.isFirenado) COLOR_SKY_FIRENADO else COLOR_SKY_STANDARD
        drawRect(
            color = skyBase,
            topLeft = Offset.Zero,
            size = Size(w, horizonY + 8f)
        )

        if (mapBackdrop != null) {
            val destH = (horizonY + h * 0.045f).roundToInt().coerceAtLeast(1)
            drawImage(
                image = mapBackdrop,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(mapBackdrop.width, mapBackdrop.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(w.roundToInt().coerceAtLeast(1), destH),
                alpha = if (engine.config.isFirenado) 0.72f else 0.94f,
                filterQuality = FilterQuality.Low
            )
        }

        // Soft olive horizon shadow band matching the distant ridge transition without per-frame Brush shaders
        val ridgeTop = (horizonY - 10f).coerceAtLeast(0f)
        drawRect(
            color = COLOR_RIDGE_DARK,
            topLeft = Offset(0f, ridgeTop),
            size = Size(w, 16f)
        )
        drawRect(
            color = COLOR_RIDGE_SOFT,
            topLeft = Offset(0f, ridgeTop + 16f),
            size = Size(w, 18f)
        )
    }
}

private fun roadCenterZ(x: Float): Float = 1.6f - x * 0.14f

private fun DrawScope.draw3DTerrain(
    engine: TornadoEngine,
    scratch: RenderScratch,
    basis: CameraBasis
) {
    // Sunlit & shaded grass patches
    var patchX = -16
    while (patchX <= 12) {
        var patchZ = -14
        while (patchZ <= 10) {
            val col = if (((patchX + patchZ) and 8) == 0) COLOR_LIGHT_GRASS else COLOR_DARK_GRASS
            draw3DQuad(
                scratch, basis,
                patchX.toFloat(), 0.002f, patchZ.toFloat(),
                patchX + 4.2f, 0.002f, patchZ.toFloat(),
                patchX + 4.2f, 0.002f, patchZ + 4.2f,
                patchX.toFloat(), 0.002f, patchZ + 4.2f,
                col
            )
            patchZ += 8
        }
        patchX += 8
    }

    if (engine.currentPreset == ScenarioPreset.HIGHWAY_CITY_BUNKER) {
        draw3DHighwayCityBunkerRoads(scratch, basis)
        return
    }

    // Continuous 3D Golden-Ochre Dirt Road crossing the green plains (12 crisp segments)
    val segStep = 3.5f
    for (i in -6 until 6) {
        val x0 = i * segStep
        val x1 = (i + 1) * segStep
        val z0 = roadCenterZ(x0)
        val z1 = roadCenterZ(x1)

        draw3DQuad(
            scratch, basis,
            x0, 0.004f, z0 - 1.08f,
            x1, 0.004f, z1 - 1.08f,
            x1, 0.004f, z1 + 1.08f,
            x0, 0.004f, z0 + 1.08f,
            COLOR_SHOULDER
        )
        draw3DQuad(
            scratch, basis,
            x0, 0.007f, z0 - 0.74f,
            x1, 0.007f, z1 - 0.74f,
            x1, 0.007f, z1 + 0.74f,
            x0, 0.007f, z0 + 0.74f,
            COLOR_ROAD_BASE
        )
        draw3DQuad(
            scratch, basis,
            x0, 0.010f, z0 - 0.34f,
            x1, 0.010f, z1 - 0.34f,
            x1, 0.010f, z1 + 0.34f,
            x0, 0.010f, z0 + 0.34f,
            COLOR_ROAD_CROWN
        )
    }
}

private fun DrawScope.draw3DHighwayCityBunkerRoads(scratch: RenderScratch, basis: CameraBasis) {
    val asphaltDark = Color(0xFF1E242E)
    val asphaltMid = Color(0xFF2B3442)
    val concreteShoulder = Color(0xFF64748B)
    val plazaStone = Color(0xFFCBD5E1)
    val villageLane = Color(0xFFA37E24)
    val yellowLine = Color(0xFFFACC15)
    val whiteLine = Color(0xFFE2E8F0)

    // 1. City Concrete Sidewalk Pad & Town Hall Plaza (East side)
    draw3DQuad(
        scratch, basis,
        1.1f, 0.003f, -6.5f,
        8.9f, 0.003f, -6.5f,
        8.9f, 0.003f, 6.5f,
        1.1f, 0.003f, 6.5f,
        Color(0xFF475569)
    )
    draw3DQuad(
        scratch, basis,
        3.6f, 0.006f, -5.2f,
        6.4f, 0.006f, -5.2f,
        6.4f, 0.006f, -2.2f,
        3.6f, 0.006f, -2.2f,
        plazaStone
    )

    // City North-South Avenue (x = 4.9f) & Cross Street (z = -1.9f)
    draw3DQuad(
        scratch, basis,
        4.15f, 0.008f, -6.6f,
        5.65f, 0.008f, -6.6f,
        5.65f, 0.008f, 6.6f,
        4.15f, 0.008f, 6.6f,
        asphaltMid
    )
    draw3DQuad(
        scratch, basis,
        1.2f, 0.008f, -2.35f,
        8.8f, 0.008f, -2.35f,
        8.8f, 0.008f, -1.25f,
        1.2f, 0.008f, -1.25f,
        asphaltMid
    )

    // 2. Village Gravel Loop Road (West / Southwest side)
    draw3DQuad(
        scratch, basis,
        -5.45f, 0.006f, 2.3f,
        -4.55f, 0.006f, 2.3f,
        -4.55f, 0.006f, 6.8f,
        -5.45f, 0.006f, 6.8f,
        villageLane
    )
    draw3DQuad(
        scratch, basis,
        -8.2f, 0.006f, 4.55f,
        -2.0f, 0.006f, 4.55f,
        -2.0f, 0.006f, 5.35f,
        -8.2f, 0.006f, 5.35f,
        villageLane
    )

    // 3. Storm Bunker Concrete Access Road & Front Apron (x = -4.8f, z = 0.8f .. -6.4f)
    draw3DQuad(
        scratch, basis,
        -5.65f, 0.009f, -6.5f,
        -3.95f, 0.009f, -6.5f,
        -3.95f, 0.009f, 1.0f,
        -5.65f, 0.009f, 1.0f,
        concreteShoulder
    )
    draw3DQuad(
        scratch, basis,
        -6.3f, 0.011f, -5.8f,
        -3.3f, 0.011f, -5.8f,
        -3.3f, 0.011f, -3.1f,
        -6.3f, 0.011f, -3.1f,
        Color(0xFF334155)
    )
    // Yellow hazard approach stripe on bunker apron
    draw3DQuad(
        scratch, basis,
        -5.8f, 0.013f, -3.35f,
        -3.8f, 0.013f, -3.35f,
        -3.8f, 0.013f, -3.20f,
        -5.8f, 0.013f, -3.20f,
        yellowLine
    )

    // 4. Main East-West Asphalt Interstate Highway (z = 1.6f)
    val segStep = 3.0f
    for (i in -4 until 4) {
        val x0 = i * segStep
        val x1 = (i + 1) * segStep
        draw3DQuad(
            scratch, basis,
            x0, 0.010f, 0.55f,
            x1, 0.010f, 0.55f,
            x1, 0.010f, 2.65f,
            x0, 0.010f, 2.65f,
            concreteShoulder
        )
        draw3DQuad(
            scratch, basis,
            x0, 0.012f, 0.72f,
            x1, 0.012f, 0.72f,
            x1, 0.012f, 2.48f,
            x0, 0.012f, 2.48f,
            asphaltDark
        )
        // Outer white shoulder lines
        draw3DQuad(
            scratch, basis,
            x0, 0.014f, 0.80f,
            x1, 0.014f, 0.80f,
            x1, 0.014f, 0.86f,
            x0, 0.014f, 0.86f,
            whiteLine
        )
        draw3DQuad(
            scratch, basis,
            x0, 0.014f, 2.34f,
            x1, 0.014f, 2.34f,
            x1, 0.014f, 2.40f,
            x0, 0.014f, 2.40f,
            whiteLine
        )
        // Dashed yellow interstate center median markings
        draw3DQuad(
            scratch, basis,
            x0 + 0.45f, 0.015f, 1.56f,
            x1 - 0.45f, 0.015f, 1.56f,
            x1 - 0.45f, 0.015f, 1.64f,
            x0 + 0.45f, 0.015f, 1.64f,
            yellowLine
        )
    }
}

private fun DrawScope.draw3DProp(
    scratch: RenderScratch,
    basis: CameraBasis,
    prop: WorldProp,
    elapsedTime: Float
) {
    when (prop.type) {
        PropType.HOUSE -> {
            val wallColor = Color(0xFFE2E8F0)
            val roofColor = when (prop.variant) {
                0 -> Color(0xFFC2410C)
                1 -> Color(0xFF475569)
                else -> Color(0xFF1D4ED8)
            }
            draw3DBox(scratch, basis, prop.x, prop.y, prop.z, 0.85f, 0.56f, 0.76f, prop.yaw, prop.pitch, prop.roll, wallColor)
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.28f, prop.z, 0.96f, 0.42f, 0.86f, prop.yaw, prop.pitch, prop.roll, roofColor)
        }
        PropType.BARN -> {
            draw3DBox(scratch, basis, prop.x, prop.y, prop.z, 1.05f, 0.65f, 0.85f, prop.yaw, prop.pitch, prop.roll, Color(0xFFDC2626))
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.32f, prop.z, 1.14f, 0.48f, 0.94f, prop.yaw, prop.pitch, prop.roll, Color(0xFF7F1D1D))
        }
        PropType.TREE -> {
            draw3DBox(scratch, basis, prop.x, prop.y - 0.15f, prop.z, 0.18f, 0.45f, 0.18f, prop.yaw, prop.pitch, prop.roll, Color(0xFF78350F))
            val leaf = if (prop.variant == 0) Color(0xFF16A34A) else Color(0xFF15803D)
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.05f, prop.z, 0.66f, 0.72f, 0.66f, prop.yaw, prop.pitch, prop.roll, leaf)
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.38f, prop.z, 0.48f, 0.56f, 0.48f, prop.yaw, prop.pitch, prop.roll, Color(0xFF22C55E))
        }
        PropType.CAR -> {
            val bodyCol = when (prop.variant) {
                0 -> Color(0xFF38BDF8)
                1 -> Color(0xFFF59E0B)
                else -> Color(0xFFEF4444)
            }
            draw3DBox(scratch, basis, prop.x, prop.y - 0.12f, prop.z, 0.46f, 0.22f, 0.82f, prop.yaw, prop.pitch, prop.roll, bodyCol)
            draw3DBox(scratch, basis, prop.x, prop.y + 0.06f, prop.z, 0.38f, 0.16f, 0.44f, prop.yaw, prop.pitch, prop.roll, COLOR_GLASS)
        }
        PropType.WATER_TOWER -> {
            draw3DBox(scratch, basis, prop.x - 0.22f, prop.y + 0.1f, prop.z - 0.22f, 0.08f, 0.9f, 0.08f, prop.yaw, prop.pitch, prop.roll, COLOR_STEEL)
            draw3DBox(scratch, basis, prop.x + 0.22f, prop.y + 0.1f, prop.z - 0.22f, 0.08f, 0.9f, 0.08f, prop.yaw, prop.pitch, prop.roll, COLOR_STEEL)
            draw3DBox(scratch, basis, prop.x - 0.22f, prop.y + 0.1f, prop.z + 0.22f, 0.08f, 0.9f, 0.08f, prop.yaw, prop.pitch, prop.roll, COLOR_STEEL)
            draw3DBox(scratch, basis, prop.x + 0.22f, prop.y + 0.1f, prop.z + 0.22f, 0.08f, 0.9f, 0.08f, prop.yaw, prop.pitch, prop.roll, COLOR_STEEL)
            draw3DBox(scratch, basis, prop.x, prop.y + 0.72f, prop.z, 0.70f, 0.48f, 0.70f, prop.yaw, prop.pitch, prop.roll, Color(0xFFCBD5E1))
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.96f, prop.z, 0.76f, 0.30f, 0.76f, prop.yaw, prop.pitch, prop.roll, Color(0xFF0284C7))
        }
        PropType.FUEL_TANK -> {
            draw3DBox(scratch, basis, prop.x, prop.y + 0.08f, prop.z, 0.72f, 0.78f, 0.72f, prop.yaw, prop.pitch, prop.roll, Color(0xFFE2E8F0))
            draw3DBox(scratch, basis, prop.x, prop.y + 0.12f, prop.z, 0.75f, 0.22f, 0.75f, prop.yaw, prop.pitch, prop.roll, Color(0xFFEA580C))
        }
        PropType.COW -> {
            draw3DBox(scratch, basis, prop.x, prop.y - 0.16f, prop.z, 0.26f, 0.22f, 0.42f, prop.yaw, prop.pitch, prop.roll, Color(0xFFF8FAFC))
            draw3DBox(scratch, basis, prop.x, prop.y - 0.08f, prop.z + 0.22f, 0.18f, 0.16f, 0.16f, prop.yaw, prop.pitch, prop.roll, Color(0xFF1E293B))
        }
        PropType.CITY_BUILDING -> {
            val wallColor = when (prop.variant) {
                0 -> Color(0xFF334155)
                1 -> Color(0xFF9A3412)
                else -> Color(0xFF475569)
            }
            val glassColor = when (prop.variant) {
                0 -> Color(0xFF38BDF8)
                1 -> Color(0xFFFDE047)
                else -> Color(0xFF7DD3FC)
            }
            val h = when (prop.variant) {
                0 -> 1.56f
                1 -> 1.24f
                else -> 1.72f
            }
            draw3DBox(scratch, basis, prop.x, prop.y + h * 0.34f, prop.z, 0.92f, h, 0.88f, prop.yaw, prop.pitch, prop.roll, wallColor)
            draw3DBox(scratch, basis, prop.x, prop.y + h * 0.20f, prop.z, 0.95f, 0.14f, 0.91f, prop.yaw, prop.pitch, prop.roll, glassColor)
            draw3DBox(scratch, basis, prop.x, prop.y + h * 0.56f, prop.z, 0.95f, 0.14f, 0.91f, prop.yaw, prop.pitch, prop.roll, glassColor)
            draw3DBox(scratch, basis, prop.x, prop.y + h * 0.88f, prop.z, 0.44f, 0.22f, 0.44f, prop.yaw, prop.pitch, prop.roll, COLOR_STEEL)
        }
        PropType.TOWN_HALL -> {
            // Stone civic base steps
            draw3DBox(scratch, basis, prop.x, prop.y - 0.18f, prop.z, 1.54f, 0.16f, 1.28f, prop.yaw, prop.pitch, prop.roll, Color(0xFF94A3B8))
            // Grand Limestone Town Hall main building
            draw3DBox(scratch, basis, prop.x, prop.y + 0.22f, prop.z, 1.38f, 0.72f, 1.06f, prop.yaw, prop.pitch, prop.roll, Color(0xFFE2E8F0))
            // Civic glass window band
            draw3DBox(scratch, basis, prop.x, prop.y + 0.24f, prop.z, 1.41f, 0.22f, 1.09f, prop.yaw, prop.pitch, prop.roll, Color(0xFF1E293B))
            // Four front portico columns (+Z facade)
            val rot = scratch.rotOut
            for (cxOff in listOf(-0.44f, -0.15f, 0.15f, 0.44f)) {
                rotate3DInto(cxOff, 0.22f, 0.60f, prop.yaw, prop.pitch, prop.roll, rot)
                draw3DBox(scratch, basis, prop.x + rot[0], prop.y + rot[1], prop.z + rot[2], 0.08f, 0.68f, 0.08f, prop.yaw, prop.pitch, prop.roll, Color(0xFFF8FAFC))
            }
            // Pitched slate civic roof
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 0.58f, prop.z, 1.52f, 0.36f, 1.24f, prop.yaw, prop.pitch, prop.roll, Color(0xFF475569))
            // Central Town Hall Clock Tower & Gold Dome Cupola
            draw3DBox(scratch, basis, prop.x, prop.y + 1.02f, prop.z, 0.42f, 0.60f, 0.42f, prop.yaw, prop.pitch, prop.roll, Color(0xFFF1F5F9))
            draw3DPyramidRoof(scratch, basis, prop.x, prop.y + 1.32f, prop.z, 0.46f, 0.32f, 0.46f, prop.yaw, prop.pitch, prop.roll, Color(0xFFF59E0B))
            // Glowing white clock dial on front of tower
            rotate3DInto(0f, 1.08f, 0.23f, prop.yaw, prop.pitch, prop.roll, rot)
            val pClock = scratch.tmpProj
            if (basis.projectInto(prop.x + rot[0], prop.y + rot[1], prop.z + rot[2], pClock)) {
                val rClk = (0.11f * pClock.scale).coerceIn(3f, 12f)
                drawCircle(Color(0xFFFEF9C3), radius = rClk, center = Offset(pClock.sx, pClock.sy))
                drawCircle(Color(0xFF0F172A), radius = rClk, center = Offset(pClock.sx, pClock.sy), style = STROKE_BOX_EDGE)
            }
        }
    }

    if (prop.onFire) {
        val p = scratch.tmpProj
        if (basis.projectInto(prop.x, prop.y + 0.3f, prop.z, p)) {
            val flicker = 0.85f + 0.15f * sin(elapsedTime * 22f + prop.id)
            val rad = (0.75f * p.scale * flicker).coerceIn(8f, 65f)
            val center = Offset(p.sx, p.sy)
            drawCircle(color = Color(0x33FBBF24), radius = rad, center = center)
            drawCircle(color = Color(0x88FF6B2B), radius = rad * 0.52f, center = center)
        }
    }
}

private fun DrawScope.draw3DStormBunker(
    scratch: RenderScratch,
    basis: CameraBasis,
    bx: Float,
    bz: Float,
    elapsedTime: Float,
    efLevel: Float
) {
    val bunkerDark = Color(0xFF141820)
    val bunkerCap = Color(0xFF1F2630)
    val doorRecess = Color(0xFF07090D)
    val wingWhite = Color(0xFFF8FAFC)
    val stripeBlue = Color(0xFF2563EB)
    val blackMetal = Color(0xFF090D12)

    // 1. Reinforced Dark Concrete Main Bunker Massif
    draw3DBox(scratch, basis, bx, 0.62f, bz, 2.25f, 1.24f, 1.48f, 0f, 0f, 0f, bunkerDark)
    // Heavy roof parapet slab
    draw3DBox(scratch, basis, bx, 1.28f, bz, 2.38f, 0.14f, 1.58f, 0f, 0f, 0f, bunkerCap)

    // 2. Recessed Dark Bunker Garage Bay Entrance facing +Z Highway
    draw3DBox(scratch, basis, bx, 0.42f, bz + 0.72f, 1.26f, 0.82f, 0.14f, 0f, 0f, 0f, doorRecess)
    // Hazard yellow structural lintel & twin amber entry beacons
    draw3DBox(scratch, basis, bx, 0.86f, bz + 0.77f, 1.36f, 0.08f, 0.08f, 0f, 0f, 0f, Color(0xFFFACC15))
    draw3DBox(scratch, basis, bx - 0.74f, 0.66f, bz + 0.78f, 0.08f, 0.12f, 0.06f, 0f, 0f, 0f, Color(0xFFF59E0B))
    draw3DBox(scratch, basis, bx + 0.74f, 0.66f, bz + 0.78f, 0.08f, 0.12f, 0.06f, 0f, 0f, 0f, Color(0xFFF59E0B))

    // 3. Left & Right Angled White Retaining Wing Walls with Blue Zig-Zag Stripes
    for (side in -1..1 step 2) {
        val sideF = side.toFloat()
        val wingCx = bx + sideF * 1.34f
        val wingCz = bz + 0.64f
        val wingYaw = -sideF * 0.36f
        val wingRoll = sideF * 0.16f
        draw3DBox(scratch, basis, wingCx, 0.56f, wingCz, 0.42f, 1.12f, 0.96f, wingYaw, 0f, wingRoll, wingWhite)

        // Bright blue zig-zag stripe painted down the angled front/outer face of each white wing
        val rot = scratch.rotOut
        val ptA = scratch.pt0
        val ptB = scratch.pt1
        val stepCount = 6
        var hasPrev = false
        var prevX = 0f
        var prevY = 0f
        for (k in 0..stepCount) {
            val frac = k.toFloat() / stepCount
            val localY = 0.46f - frac * 0.90f
            val zig = if ((k and 1) == 0) -0.10f else 0.10f
            val localX = zig
            val localZ = 0.50f
            rotate3DInto(localX, localY, localZ, wingYaw, 0f, wingRoll, rot)
            if (basis.projectInto(wingCx + rot[0], 0.56f + rot[1], wingCz + rot[2], ptB)) {
                if (hasPrev) {
                    drawLine(
                        color = stripeBlue,
                        start = Offset(prevX, prevY),
                        end = Offset(ptB.sx, ptB.sy),
                        strokeWidth = (0.06f * ptB.scale).coerceIn(3.5f, 11f),
                        cap = StrokeCap.Round
                    )
                }
                prevX = ptB.sx
                prevY = ptB.sy
                hasPrev = true
            }
        }
        // Keep ptA referenced cleanly if needed
        ptA.visible = false
    }

    // 4. Rooftop Wind Turbine: Tall Black Mast + White Nacelle + Black Nose & 3 Spinning Blades
    val mastX = bx - 0.32f
    val mastBaseY = 1.34f
    val mastH = 1.12f
    val hubY = mastBaseY + mastH
    draw3DBox(scratch, basis, mastX, mastBaseY + mastH * 0.5f, bz + 0.05f, 0.11f, mastH, 0.11f, 0f, 0f, 0f, blackMetal)

    // White horizontal cylindrical nacelle + black nose hub
    draw3DBox(scratch, basis, mastX + 0.08f, hubY, bz + 0.05f, 0.64f, 0.22f, 0.22f, 0f, 0f, 0f, wingWhite)
    draw3DBox(scratch, basis, mastX + 0.44f, hubY, bz + 0.05f, 0.18f, 0.20f, 0.20f, 0f, 0f, 0f, blackMetal)

    // Three spinning black rotor blades mounted at nose (+X side of nacelle)
    val hubProj = scratch.pt0
    val tipProj = scratch.pt1
    val rotorX = mastX + 0.54f
    if (basis.projectInto(rotorX, hubY, bz + 0.05f, hubProj)) {
        val spinAngle = elapsedTime * (2.6f + efLevel * 1.45f)
        val bladeLen = 0.58f
        val bladeWidth = (0.055f * hubProj.scale).coerceIn(3f, 9f)
        for (b in 0..2) {
            val a = spinAngle + b * (TWO_PI / 3f)
            val tipY = hubY + cos(a) * bladeLen
            val tipZ = (bz + 0.05f) + sin(a) * bladeLen
            if (basis.projectInto(rotorX, tipY, tipZ, tipProj)) {
                drawLine(
                    color = blackMetal,
                    start = Offset(hubProj.sx, hubProj.sy),
                    end = Offset(tipProj.sx, tipProj.sy),
                    strokeWidth = bladeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
        drawCircle(
            color = blackMetal,
            radius = (0.08f * hubProj.scale).coerceIn(3.5f, 10f),
            center = Offset(hubProj.sx, hubProj.sy)
        )
    }
}

private fun DrawScope.draw3DHighwayGantry(
    scratch: RenderScratch,
    basis: CameraBasis,
    gx: Float,
    gz: Float
) {
    val steelColor = Color(0xFF94A3B8)
    val signGreen = Color(0xFF15803D)
    val borderWhite = Color(0xFFF8FAFC)

    // Left & Right highway steel gantry towers straddling the 2-lane interstate (z = 0.55..2.65)
    draw3DBox(scratch, basis, gx, 0.58f, gz - 1.24f, 0.12f, 1.16f, 0.12f, 0f, 0f, 0f, steelColor)
    draw3DBox(scratch, basis, gx, 0.58f, gz + 1.24f, 0.12f, 1.16f, 0.12f, 0f, 0f, 0f, steelColor)
    // Overhead truss beam
    draw3DBox(scratch, basis, gx, 1.14f, gz, 0.10f, 0.10f, 2.60f, 0f, 0f, 0f, steelColor)

    // Twin green interstate direction signboards ("HIGHWAY • CITY • BUNKER")
    draw3DBox(scratch, basis, gx + 0.04f, 1.14f, gz - 0.55f, 0.06f, 0.40f, 0.90f, 0f, 0f, 0f, borderWhite)
    draw3DBox(scratch, basis, gx + 0.05f, 1.14f, gz - 0.55f, 0.07f, 0.34f, 0.82f, 0f, 0f, 0f, signGreen)

    draw3DBox(scratch, basis, gx + 0.04f, 1.14f, gz + 0.55f, 0.06f, 0.40f, 0.90f, 0f, 0f, 0f, borderWhite)
    draw3DBox(scratch, basis, gx + 0.05f, 1.14f, gz + 0.55f, 0.07f, 0.34f, 0.82f, 0f, 0f, 0f, signGreen)
}

private fun DrawScope.draw3DInteriorHoodEdge(
    scratch: RenderScratch,
    basis: CameraBasis,
    v: TornadoVehicleEntity
) {
    val spec = v.spec
    val bodyW = spec.chassis.bodyWidth * spec.frameStanceWidth
    val bodyL = spec.chassis.bodyLength
    val baseY = v.y + spec.effectiveClearance
    val hoodY = baseY + spec.chassis.bodyHeight * 0.54f
    val rot = scratch.rotOut
    rotate3DInto(0f, hoodY - v.y, bodyL * 0.36f, v.heading, v.pitch, v.roll, rot)
    draw3DBox(
        scratch = scratch,
        basis = basis,
        cx = v.x + rot[0],
        cy = v.y + rot[1],
        cz = v.z + rot[2],
        w = bodyW * 0.88f,
        h = 0.06f,
        d = bodyL * 0.30f,
        yaw = v.heading,
        pitch = v.pitch - 0.08f,
        roll = v.roll,
        baseColor = Color(spec.effectivePrimaryArgb)
    )
    if (spec.weldedParts.contains(WeldSlot.FRONT_WEDGE_NOSE)) {
        rotate3DInto(0f, hoodY - v.y - 0.03f, bodyL * 0.56f, v.heading, v.pitch, v.roll, rot)
        draw3DPyramidRoof(
            scratch = scratch,
            basis = basis,
            cx = v.x + rot[0],
            cy = v.y + rot[1],
            cz = v.z + rot[2],
            w = bodyW * 0.96f,
            h = 0.11f,
            d = 0.20f,
            yaw = v.heading,
            pitch = v.pitch,
            roll = v.roll,
            baseColor = COLOR_STEEL
        )
    }
    if (v.mudStainLevel > 0.04f || v.rainStainLevel > 0.04f) {
        val mudA = (v.mudStainLevel * 0.90f).coerceIn(0f, 0.90f)
        val rainA = (v.rainStainLevel * 0.65f).coerceIn(0f, 0.65f)
        val pHood = scratch.tmpProj
        for (i in 0 until 6) {
            val sx = STAIN_SPLASH_X[i] * bodyW * 0.85f
            val sz = bodyL * (0.24f + (i % 3) * 0.08f)
            rotate3DInto(sx, hoodY - v.y + 0.035f, sz, v.heading, v.pitch, v.roll, rot)
            if (basis.projectInto(v.x + rot[0], v.y + rot[1], v.z + rot[2], pHood)) {
                if (mudA > 0.03f) {
                    drawCircle(
                        color = (if (i % 2 == 0) COLOR_MUD_DARK else COLOR_MUD_MID).copy(alpha = mudA),
                        radius = (0.042f * pHood.scale).coerceIn(2f, 11f),
                        center = Offset(pHood.sx, pHood.sy)
                    )
                }
                if (rainA > 0.03f) {
                    drawCircle(
                        color = COLOR_RAIN_STREAK.copy(alpha = rainA),
                        radius = (0.024f * pHood.scale).coerceIn(1.5f, 6f),
                        center = Offset(pHood.sx + 3f, pHood.sy - 2f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.draw3DProbe(
    scratch: RenderScratch,
    basis: CameraBasis,
    probe: DeployedProbe,
    elapsedTime: Float
) {
    val col = Color(probe.type.tintArgb)
    when (probe.type) {
        ProbeType.DOROTHY_POD -> {
            draw3DBox(scratch, basis, probe.x, probe.y + 0.14f, probe.z, 0.28f, 0.28f, 0.28f, elapsedTime * 0.8f, 0f, 0f, Color(0xFFCBD5E1))
            draw3DBox(scratch, basis, probe.x, probe.y + 0.32f, probe.z, 0.12f, 0.08f, 0.12f, elapsedTime * 2.5f, 0f, 0f, col)
        }
        ProbeType.TURTLE_DISK -> {
            draw3DPyramidRoof(scratch, basis, probe.x, probe.y, probe.z, 0.42f, 0.14f, 0.42f, 0f, 0f, 0f, col)
        }
        ProbeType.ROCKET_PROBE -> {
            draw3DPyramidRoof(scratch, basis, probe.x, probe.y, probe.z, 0.14f, 0.38f, 0.14f, elapsedTime * 6f, 0f, 0f, col)
        }
        ProbeType.SONIC_SPIKE -> {
            draw3DBox(scratch, basis, probe.x, probe.y + 0.26f, probe.z, 0.07f, 0.52f, 0.07f, 0f, 0f, 0f, Color(0xFFE2E8F0))
            draw3DBox(scratch, basis, probe.x, probe.y + 0.50f, probe.z, 0.22f, 0.08f, 0.22f, elapsedTime * 4f, 0f, 0f, col)
        }
        ProbeType.CHAFF_TRACER -> {
            draw3DBox(scratch, basis, probe.x, probe.y + 0.16f, probe.z, 0.26f, 0.22f, 0.26f, elapsedTime * 1.5f, 0f, 0f, col)
        }
    }
    val p = scratch.tmpProj
    if (basis.projectInto(probe.x, probe.y + 0.22f, probe.z, p)) {
        val pulse = 0.65f + 0.35f * sin(elapsedTime * 8f + probe.id)
        drawCircle(
            color = col.copy(alpha = 0.45f * pulse),
            radius = (0.35f * p.scale).coerceIn(5f, 18f),
            center = Offset(p.sx, p.sy)
        )
    }
}

private fun DrawScope.draw3DVehicle(
    scratch: RenderScratch,
    basis: CameraBasis,
    v: TornadoVehicleEntity
) {
    val spec = v.spec
    val chassis = spec.chassis
    val primary = Color(spec.effectivePrimaryArgb)
    val accent = Color(spec.effectiveAccentArgb)
    val welded = spec.weldedParts

    val bodyW = chassis.bodyWidth * spec.frameStanceWidth
    val bodyH = chassis.bodyHeight
    val bodyL = chassis.bodyLength
    val clearance = spec.effectiveClearance
    val baseY = v.y + clearance

    val rOut = scratch.rotOut
    val rOutA = scratch.rotOutA
    val rOutB = scratch.rotOutB

    // 4 or 6 Corner/Mid Wheels scaled to pickup-truck proportions (TIV-2 uses 6x6!)
    val wheelPairs = if (chassis.wheelCount == 6) 3 else 2
    for (wi in 0 until wheelPairs) {
        val wzFrac = when {
            wheelPairs == 3 && wi == 0 -> -0.36f
            wheelPairs == 3 && wi == 1 -> 0.0f
            wheelPairs == 3 -> 0.36f
            wi == 0 -> -0.33f
            else -> 0.33f
        }
        for (side in 0..1) {
            val wxFrac = if (side == 0) -0.44f else 0.44f
            rotate3DInto(bodyW * wxFrac, 0f, bodyL * wzFrac, v.heading, v.pitch, v.roll, rOut)
            draw3DBox(scratch, basis, v.x + rOut[0], v.y + 0.095f, v.z + rOut[2], 0.085f, 0.19f, 0.19f, v.heading, v.pitch, v.roll, COLOR_WHEEL_TIRE)
            draw3DBox(scratch, basis, v.x + rOut[0], v.y + 0.095f, v.z + rOut[2], 0.092f, 0.08f, 0.08f, v.heading, v.pitch, v.roll, COLOR_WHEEL_RIM)
            if (spec.hasAirbagSuspension) {
                val bagHeight = (clearance + 0.04f).coerceIn(0.03f, 0.36f)
                val bagCol = when {
                    spec.isAirbagSlammed -> COLOR_AIRBAG_SLAM
                    spec.isAirbagHighSingleGap -> COLOR_AIRBAG_HIGH
                    else -> COLOR_AIRBAG_MID
                }
                rotate3DInto(bodyW * wxFrac * 0.78f, 0f, bodyL * wzFrac, v.heading, v.pitch, v.roll, rOutA)
                draw3DBox(scratch, basis, v.x + rOutA[0], v.y + 0.08f + bagHeight * 0.5f, v.z + rOutA[2], 0.07f, bagHeight, 0.07f, v.heading, v.pitch, v.roll, COLOR_AIRBAG_BELLOW)
                draw3DBox(scratch, basis, v.x + rOutA[0], v.y + 0.08f + bagHeight * 0.5f, v.z + rOutA[2], 0.085f, 0.03f, 0.085f, v.heading, v.pitch, v.roll, bagCol)
            }
        }
    }

    val wedgeFraction = ((75f - spec.effectiveNoseSlope) / 55f).coerceIn(0f, 1f)
    val cabinHeight = (0.12f + (1f - wedgeFraction) * 0.12f)

    if (spec.aeroSourceMode != AeroSourceMode.PRESET_FRAME && spec.customProfile.size >= 4) {
        draw3DExtrudedProfile(
            scratch = scratch,
            basis = basis,
            profile = spec.customProfile,
            cx = v.x,
            baseY = baseY,
            cz = v.z,
            width = bodyW,
            maxHeight = bodyH * 1.48f,
            length = bodyL,
            yaw = v.heading,
            pitch = v.pitch,
            roll = v.roll,
            primaryColor = primary,
            accentColor = accent
        )
    } else {
        when (chassis) {
            VehicleChassis.STARTER_PICKUP -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.34f, v.z, bodyW, bodyH * 0.54f, bodyL, v.heading, v.pitch, v.roll, primary)
                rotate3DInto(0f, bodyH * 0.76f, bodyL * 0.06f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.90f, bodyH * 0.56f, bodyL * 0.42f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.78f, bodyL * 0.25f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.80f, bodyH * 0.34f, 0.06f, v.heading, v.pitch, v.roll, COLOR_GLASS)
                rotate3DInto(-bodyW * 0.42f, bodyH * 0.66f, -bodyL * 0.31f, v.heading, v.pitch, v.roll, rOutA)
                rotate3DInto(bodyW * 0.42f, bodyH * 0.66f, -bodyL * 0.31f, v.heading, v.pitch, v.roll, rOutB)
                rotate3DInto(0f, bodyH * 0.66f, -bodyL * 0.47f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], 0.06f, bodyH * 0.24f, bodyL * 0.34f, v.heading, v.pitch, v.roll, primary)
                draw3DBox(scratch, basis, v.x + rOutB[0], baseY + rOutA[1], v.z + rOutB[2], 0.06f, bodyH * 0.24f, bodyL * 0.34f, v.heading, v.pitch, v.roll, primary)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOutA[1], v.z + rOut[2], bodyW * 0.90f, bodyH * 0.24f, 0.06f, v.heading, v.pitch, v.roll, primary)
            }
            VehicleChassis.TIV_2 -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.36f, v.z, bodyW, bodyH * 0.60f, bodyL, v.heading, v.pitch, v.roll, primary)
                draw3DPyramidRoof(scratch, basis, v.x, baseY + bodyH * 0.64f, v.z, bodyW * 0.92f, cabinHeight * 1.15f, bodyL * 0.94f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.72f, bodyL * 0.22f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.70f, 0.06f, 0.14f, v.heading, v.pitch, v.roll, COLOR_GLASS)
                rotate3DInto(-bodyW * 0.36f, bodyH * 0.80f, -bodyL * 0.36f, v.heading, v.pitch, v.roll, rOutA)
                rotate3DInto(bodyW * 0.36f, bodyH * 0.80f, -bodyL * 0.36f, v.heading, v.pitch, v.roll, rOutB)
                draw3DBox(scratch, basis, v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], 0.05f, 0.16f, 0.20f, v.heading, v.pitch, v.roll, COLOR_STEEL)
                draw3DBox(scratch, basis, v.x + rOutB[0], baseY + rOutA[1], v.z + rOutB[2], 0.05f, 0.16f, 0.20f, v.heading, v.pitch, v.roll, COLOR_STEEL)
            }
            VehicleChassis.TIV_1 -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.38f, v.z, bodyW, bodyH * 0.68f, bodyL, v.heading, v.pitch, v.roll, primary)
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.84f, v.z, bodyW * 0.76f, cabinHeight * 0.85f, bodyL * 0.58f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.86f, bodyL * 0.28f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.66f, 0.05f, 0.06f, v.heading, v.pitch, v.roll, COLOR_GLASS)
            }
            VehicleChassis.TITUS -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.35f, v.z, bodyW, bodyH * 0.58f, bodyL, v.heading, v.pitch, v.roll, primary)
                rotate3DInto(0f, bodyH * 0.76f, bodyL * 0.04f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.86f, cabinHeight, bodyL * 0.50f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.66f, -bodyL * 0.28f, v.heading, v.pitch, v.roll, rOut)
                draw3DPyramidRoof(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.86f, cabinHeight * 0.8f, bodyL * 0.36f, v.heading, v.pitch, v.roll, primary)
                rotate3DInto(0f, bodyH * 0.78f, bodyL * 0.26f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.76f, 0.08f, 0.07f, v.heading, v.pitch, v.roll, COLOR_GLASS)
            }
            VehicleChassis.DOMINATOR_3, VehicleChassis.DOMINATOR_2, VehicleChassis.DOMINATOR_1 -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.36f, v.z, bodyW, bodyH * 0.62f, bodyL, v.heading, v.pitch, v.roll, primary)
                draw3DPyramidRoof(scratch, basis, v.x, baseY + bodyH * 0.68f, v.z, bodyW * 0.86f, cabinHeight * 1.15f, bodyL * (0.76f + wedgeFraction * 0.20f), v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.72f, bodyL * 0.20f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.78f, 0.07f, 0.14f, v.heading, v.pitch, v.roll, COLOR_GLASS)
            }
            VehicleChassis.SUB_TIV -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.35f, v.z, bodyW, bodyH * 0.56f, bodyL, v.heading, v.pitch, v.roll, primary)
                rotate3DInto(0f, bodyH * 0.68f, bodyL * 0.12f, v.heading, v.pitch, v.roll, rOut)
                draw3DPyramidRoof(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.84f, cabinHeight, bodyL * 0.56f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.72f, -bodyL * 0.30f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.74f, 0.10f, bodyL * 0.24f, v.heading, v.pitch, v.roll, COLOR_STEEL)
            }
            VehicleChassis.TORNADO_WRANGLER -> {
                draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.36f, v.z, bodyW * 0.94f, bodyH * 0.56f, bodyL, v.heading, v.pitch, v.roll, primary)
                rotate3DInto(0f, bodyH * 0.76f, -bodyL * 0.08f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.86f, bodyH * 0.58f, bodyL * 0.60f, v.heading, v.pitch, v.roll, accent)
                rotate3DInto(0f, bodyH * 0.78f, bodyL * 0.20f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.78f, bodyH * 0.34f, 0.05f, v.heading, v.pitch, v.roll, COLOR_GLASS)
                rotate3DInto(0f, bodyH * 0.46f, -bodyL * 0.53f, v.heading, v.pitch, v.roll, rOut)
                draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], 0.17f, 0.17f, 0.07f, v.heading, v.pitch, v.roll, COLOR_GLASS)
            }
        }
    }

    // Equipped Interceptor Material Layers visible directly on the 3D vehicle
    val mats = spec.materials
    if (mats.contains(InterceptorMaterial.TUNGSTEN_BALLAST)) {
        rotate3DInto(-bodyW * 0.48f, 0f, 0f, v.heading, v.pitch, v.roll, rOutA)
        rotate3DInto(bodyW * 0.48f, 0f, 0f, v.heading, v.pitch, v.roll, rOutB)
        draw3DBox(scratch, basis, v.x + rOutA[0], baseY + 0.05f, v.z + rOutA[2], 0.08f, 0.08f, bodyL * 0.86f, v.heading, v.pitch, v.roll, COLOR_MAT_TUNGSTEN)
        draw3DBox(scratch, basis, v.x + rOutB[0], baseY + 0.05f, v.z + rOutB[2], 0.08f, 0.08f, bodyL * 0.86f, v.heading, v.pitch, v.roll, COLOR_MAT_TUNGSTEN)
    }
    if (mats.contains(InterceptorMaterial.REINFORCED_STEEL)) {
        rotate3DInto(-bodyW * 0.52f, 0f, 0f, v.heading, v.pitch, v.roll, rOutA)
        rotate3DInto(bodyW * 0.52f, 0f, 0f, v.heading, v.pitch, v.roll, rOutB)
        draw3DBox(scratch, basis, v.x + rOutA[0], baseY + bodyH * 0.40f, v.z + rOutA[2], 0.05f, bodyH * 0.48f, bodyL * 0.78f, v.heading, v.pitch, v.roll, COLOR_MAT_STEEL)
        draw3DBox(scratch, basis, v.x + rOutB[0], baseY + bodyH * 0.40f, v.z + rOutB[2], 0.05f, bodyH * 0.48f, bodyL * 0.78f, v.heading, v.pitch, v.roll, COLOR_MAT_STEEL)
    }
    if (mats.contains(InterceptorMaterial.LINE_X_CERAMIC)) {
        rotate3DInto(0f, bodyH * 0.72f, bodyL * 0.10f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.76f, 0.045f, bodyL * 0.74f, v.heading, v.pitch, v.roll, COLOR_MAT_LINEX)
    }
    if (mats.contains(InterceptorMaterial.CARBON_KEVLAR)) {
        rotate3DInto(-bodyW * 0.36f, bodyH * 0.78f, -bodyL * 0.05f, v.heading, v.pitch, v.roll, rOutA)
        rotate3DInto(bodyW * 0.36f, bodyH * 0.78f, -bodyL * 0.05f, v.heading, v.pitch, v.roll, rOutB)
        draw3DBox(scratch, basis, v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], 0.07f, 0.055f, bodyL * 0.66f, v.heading, v.pitch, v.roll, COLOR_MAT_KEVLAR)
        draw3DBox(scratch, basis, v.x + rOutB[0], baseY + rOutA[1], v.z + rOutB[2], 0.07f, 0.055f, bodyL * 0.66f, v.heading, v.pitch, v.roll, COLOR_MAT_KEVLAR)
    }
    if (mats.contains(InterceptorMaterial.POLYCARBONATE_SHIELD)) {
        rotate3DInto(0f, bodyH * 0.72f + cabinHeight * 0.32f, bodyL * 0.16f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.74f, cabinHeight * 0.56f, bodyL * 0.30f, v.heading, v.pitch, v.roll, COLOR_MAT_POLY)
    }
    if (mats.contains(InterceptorMaterial.TITANIUM_RIBS)) {
        rotate3DInto(0f, bodyH * 0.72f + cabinHeight * 0.50f, bodyL * 0.14f, v.heading, v.pitch, v.roll, rOutA)
        rotate3DInto(0f, bodyH * 0.72f + cabinHeight * 0.50f, -bodyL * 0.18f, v.heading, v.pitch, v.roll, rOutB)
        draw3DBox(scratch, basis, v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], bodyW * 0.94f, 0.05f, 0.06f, v.heading, v.pitch, v.roll, COLOR_MAT_TITANIUM)
        draw3DBox(scratch, basis, v.x + rOutB[0], baseY + rOutB[1], v.z + rOutB[2], bodyW * 0.94f, 0.05f, 0.06f, v.heading, v.pitch, v.roll, COLOR_MAT_TITANIUM)
    }

    // Welded Parts
    if (welded.contains(WeldSlot.FRONT_WEDGE_NOSE)) {
        rotate3DInto(0f, bodyH * 0.22f, bodyL * 0.54f, v.heading, v.pitch, v.roll, rOut)
        draw3DPyramidRoof(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 1.02f, 0.16f, 0.26f, v.heading, v.pitch, v.roll, COLOR_STEEL)
    }

    val skirtDropH = (clearance + 0.12f).coerceAtLeast(0.15f)
    if (welded.contains(WeldSlot.LEFT_AERO_SKIRT)) {
        rotate3DInto(-bodyW * 0.53f, 0f, 0f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], v.y + skirtDropH * 0.5f, v.z + rOut[2], 0.06f, skirtDropH, bodyL * 0.90f, v.heading, v.pitch, v.roll, accent)
    }
    if (welded.contains(WeldSlot.RIGHT_AERO_SKIRT)) {
        rotate3DInto(bodyW * 0.53f, 0f, 0f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], v.y + skirtDropH * 0.5f, v.z + rOut[2], 0.06f, skirtDropH, bodyL * 0.90f, v.heading, v.pitch, v.roll, accent)
    }

    if (welded.contains(WeldSlot.REAR_DIFFUSER)) {
        rotate3DInto(0f, 0f, -bodyL * 0.54f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + 0.10f, v.z + rOut[2], bodyW * 0.90f, 0.15f, 0.16f, v.heading, v.pitch, v.roll, Color(0xFF334155))
    }

    if (welded.contains(WeldSlot.ROOF_SPOILER)) {
        rotate3DInto(0f, bodyH + cabinHeight * 0.80f, -bodyL * 0.28f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1] + 0.09f, v.z + rOut[2], bodyW * 1.08f, 0.045f, 0.16f, v.heading, v.pitch - 0.18f, v.roll, Color(0xFFFBBF24))
    }

    if (welded.contains(WeldSlot.FRAME_GUSSETS)) {
        draw3DBox(scratch, basis, v.x, baseY + bodyH * 0.50f, v.z, bodyW * 1.03f, 0.05f, bodyL * 0.44f, v.heading, v.pitch, v.roll, COLOR_MAT_TITANIUM)
    }

    // Hydraulic Spikes Rig
    val spikeCount = spec.effectiveSpikeCount
    if (spikeCount > 0) {
        val pairs = (spikeCount / 2).coerceIn(1, 3)
        val ext = v.spikeExtension.coerceIn(0f, 1f)
        val cylinderCol = if (v.anchorsDeployed) COLOR_MAT_TUNGSTEN else COLOR_MAT_STEEL
        for (p in 0 until pairs) {
            val zOff = when (pairs) {
                1 -> -0.06f
                2 -> if (p == 0) bodyL * 0.30f else -bodyL * 0.30f
                else -> (p - 1) * bodyL * 0.32f
            }
            val cylY = baseY + 0.15f - ext * 0.09f
            val spikeTipY = (baseY + 0.06f - ext * 0.18f).coerceAtLeast(0.01f)
            rotate3DInto(-bodyW * 0.56f, 0f, zOff, v.heading, v.pitch, v.roll, rOutA)
            rotate3DInto(bodyW * 0.56f, 0f, zOff, v.heading, v.pitch, v.roll, rOutB)
            draw3DBox(scratch, basis, v.x + rOutA[0], cylY, v.z + rOutA[2], 0.08f, 0.18f, 0.10f, v.heading, 0f, 0f, cylinderCol)
            draw3DBox(scratch, basis, v.x + rOutB[0], cylY, v.z + rOutB[2], 0.08f, 0.18f, 0.10f, v.heading, 0f, 0f, cylinderCol)
            if (ext > 0.05f || v.anchorsDeployed) {
                draw3DBox(scratch, basis, v.x + rOutA[0], spikeTipY, v.z + rOutA[2], 0.04f, 0.18f * ext.coerceAtLeast(0.25f), 0.04f, v.heading, 0f, 0f, COLOR_MAT_TITANIUM)
                draw3DBox(scratch, basis, v.x + rOutB[0], spikeTipY, v.z + rOutB[2], 0.04f, 0.18f * ext.coerceAtLeast(0.25f), 0.04f, v.heading, 0f, 0f, COLOR_MAT_TITANIUM)
            }
        }
    }

    // Roof Instrument Pod + Aux Gear
    val roofY = baseY + bodyH + cabinHeight + 0.08f
    when (spec.pod) {
        InstrumentPod.MESONET_ARRAY -> {
            draw3DBox(scratch, basis, v.x, roofY + 0.06f, v.z, 0.20f, 0.06f, 0.06f, v.heading, v.pitch, v.roll, COLOR_BOLT_GLOW)
        }
        InstrumentPod.IMAX_TURRET -> {
            draw3DBox(scratch, basis, v.x, roofY + 0.03f, v.z, 0.22f, 0.16f, 0.22f, v.radarSpin * 0.4f, v.pitch, v.roll, COLOR_AIRBAG_HIGH)
        }
        InstrumentPod.DOPPLER_DISH -> {
            draw3DBox(scratch, basis, v.x, roofY, v.z, 0.24f, 0.16f, 0.07f, v.radarSpin, v.pitch, v.roll, Color(0xFFF8FAFC))
        }
        InstrumentPod.ANEMOMETER -> {
            draw3DBox(scratch, basis, v.x, roofY + 0.08f, v.z, 0.06f, 0.28f, 0.06f, v.radarSpin, v.pitch, v.roll, Color(0xFFFBBF24))
        }
        InstrumentPod.LIGHTNING_ROD -> {
            draw3DBox(scratch, basis, v.x, roofY + 0.09f, v.z, 0.06f, 0.30f, 0.06f, v.heading, v.pitch, v.roll, COLOR_BOLT_GLOW)
        }
    }

    if (spec.hasMesonet) {
        rotate3DInto(-bodyW * 0.26f, bodyH + cabinHeight + 0.16f, -bodyL * 0.22f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], 0.045f, 0.32f, 0.045f, v.heading, v.pitch, v.roll, COLOR_MAT_TITANIUM)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1] + 0.12f, v.z + rOut[2], 0.22f, 0.04f, 0.045f, v.radarSpin, v.pitch, v.roll, COLOR_BOLT_GLOW)
    }
    if (spec.hasImaxTurret) {
        rotate3DInto(0f, bodyH + cabinHeight + 0.08f, bodyL * 0.04f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], 0.21f, 0.14f, 0.21f, v.heading + sin(v.radarSpin * 0.3f) * 0.6f, v.pitch, v.roll, COLOR_MAT_LINEX)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1] + 0.08f, v.z + rOut[2], 0.14f, 0.07f, 0.14f, v.heading, v.pitch, v.roll, COLOR_AIRBAG_HIGH)
    }
    if (spec.hasNightVisionCamera) {
        rotate3DInto(bodyW * 0.22f, bodyH + cabinHeight + 0.06f, bodyL * 0.22f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], 0.12f, 0.08f, 0.11f, v.heading, v.pitch, v.roll, Color(0xFF22C55E))
    }
    if (spec.auxGear.contains(AuxGearPart.HAIL_CAGE_LOUVERS)) {
        rotate3DInto(0f, bodyH * 0.80f, bodyL * 0.28f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.80f, 0.05f, 0.18f, v.heading, v.pitch + 0.32f, v.roll, Color(0xFFCBD5E1))
    }

    // Glowing Forward Headlight Marker
    val frontX = v.x + sin(v.heading) * (bodyL * 0.52f)
    val frontZ = v.z + cos(v.heading) * (bodyL * 0.52f)
    val pLight = scratch.tmpProj
    if (basis.projectInto(frontX, baseY + 0.15f, frontZ, pLight)) {
        drawCircle(
            color = COLOR_HEADLIGHT,
            radius = (0.07f * pLight.scale).coerceIn(2.2f, 6.5f),
            center = Offset(pLight.sx, pLight.sy)
        )
    }

    // Dynamic Rain & Mud Stains on 3D Vehicle Body, Tires, Hood & Windshield
    if (v.mudStainLevel > 0.04f || v.rainStainLevel > 0.04f) {
        draw3DVehicleStains(scratch, basis, v, bodyW, bodyH, bodyL, baseY, cabinHeight)
    }
}

private fun DrawScope.draw3DVehicleStains(
    scratch: RenderScratch,
    basis: CameraBasis,
    v: TornadoVehicleEntity,
    bodyW: Float,
    bodyH: Float,
    bodyL: Float,
    baseY: Float,
    cabinHeight: Float
) {
    val mudLevel = v.mudStainLevel.coerceIn(0f, 1f)
    val rainLevel = v.rainStainLevel.coerceIn(0f, 1f)
    val rOut = scratch.rotOut
    val rOutA = scratch.rotOutA
    val rOutB = scratch.rotOutB
    val p0 = scratch.pt0
    val p1 = scratch.pt1

    // 1. Mud Splatters on Lower Flanks, Rear Bumper, Wheels, Hood & 3D Windshield
    if (mudLevel > 0.04f) {
        val mudAlpha = (0.35f + mudLevel * 0.60f).coerceIn(0f, 0.95f)
        val mudBodyCol = COLOR_MUD_DARK.copy(alpha = mudAlpha)
        val mudMidCol = COLOR_MUD_MID.copy(alpha = mudAlpha * 0.9f)

        // Mud-caked left & right lower rocker panels and rear bumper
        val mudBandH = bodyH * (0.16f + mudLevel * 0.24f)
        rotate3DInto(-bodyW * 0.515f, mudBandH * 0.55f, 0f, v.heading, v.pitch, v.roll, rOutA)
        rotate3DInto(bodyW * 0.515f, mudBandH * 0.55f, 0f, v.heading, v.pitch, v.roll, rOutB)
        draw3DBox(scratch, basis, v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], 0.025f, mudBandH, bodyL * 0.88f, v.heading, v.pitch, v.roll, mudBodyCol)
        draw3DBox(scratch, basis, v.x + rOutB[0], baseY + rOutB[1], v.z + rOutB[2], 0.025f, mudBandH, bodyL * 0.88f, v.heading, v.pitch, v.roll, mudBodyCol)

        rotate3DInto(0f, bodyH * 0.22f, -bodyL * 0.512f, v.heading, v.pitch, v.roll, rOut)
        draw3DBox(scratch, basis, v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], bodyW * 0.88f, bodyH * 0.26f, 0.025f, v.heading, v.pitch, v.roll, mudMidCol)

        // Mud splashes across hood, roof, doors, and 3D windshield window
        val splashCount = (3 + (mudLevel * 5f).toInt()).coerceAtMost(8)
        for (i in 0 until splashCount) {
            val sx = STAIN_SPLASH_X[i] * bodyW
            val sz = STAIN_SPLASH_Z[i] * bodyL
            val sy = if (sz > bodyL * 0.16f && sz < bodyL * 0.30f) {
                // Windshield zone
                bodyH * 0.78f
            } else {
                // Hood / roof / upper flank
                bodyH * 0.58f + (i and 1) * cabinHeight * 0.65f
            }
            rotate3DInto(sx, sy, sz, v.heading, v.pitch, v.roll, rOut)
            if (basis.projectInto(v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], p0)) {
                val r = ((0.036f + (i % 3) * 0.015f) * (0.65f + mudLevel * 0.55f) * p0.scale).coerceIn(2f, 10f)
                drawCircle(
                    color = if (i % 2 == 0) mudBodyCol else mudMidCol,
                    radius = r,
                    center = Offset(p0.sx, p0.sy)
                )
            }
        }
    }

    // 2. Rain Wet Streaks & Glistening Droplet Stains on Roof, Flanks & 3D Windshield
    if (rainLevel > 0.04f) {
        val streakAlpha = (0.28f + rainLevel * 0.55f).coerceIn(0f, 0.85f)
        val sheenCol = COLOR_RAIN_DARK_SHEEN.copy(alpha = rainLevel * 0.26f)
        draw3DBox(
            scratch, basis,
            v.x, baseY + bodyH + cabinHeight * 0.45f, v.z,
            bodyW * 0.78f, 0.02f, bodyL * 0.48f,
            v.heading, v.pitch, v.roll,
            sheenCol
        )

        val dropCount = (4 + (rainLevel * 4f).toInt()).coerceAtMost(8)
        for (i in 0 until dropCount) {
            val sx = STAIN_SPLASH_X[i] * bodyW * 0.86f
            val sz = STAIN_SPLASH_Z[i] * bodyL * 0.82f
            val sy = bodyH * 0.76f + (i % 2) * 0.08f
            rotate3DInto(sx, sy, sz, v.heading, v.pitch, v.roll, rOut)
            rotate3DInto(sx * 0.94f, sy - 0.10f, sz - 0.08f, v.heading, v.pitch, v.roll, rOutA)
            if (basis.projectInto(v.x + rOut[0], baseY + rOut[1], v.z + rOut[2], p0) &&
                basis.projectInto(v.x + rOutA[0], baseY + rOutA[1], v.z + rOutA[2], p1)
            ) {
                drawLine(
                    color = COLOR_RAIN_STREAK.copy(alpha = streakAlpha),
                    start = Offset(p0.sx, p0.sy),
                    end = Offset(p1.sx, p1.sy),
                    strokeWidth = (0.022f * p0.scale).coerceIn(1.4f, 3.6f),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = Color.White.copy(alpha = streakAlpha * 0.75f),
                    radius = (0.016f * p0.scale).coerceIn(1.2f, 3.5f),
                    center = Offset(p0.sx, p0.sy)
                )
            }
        }
    }
}

private fun DrawScope.drawCameraOpticsOverlay(
    engine: TornadoEngine,
    scratch: RenderScratch,
    basis: CameraBasis,
    w: Float,
    h: Float
) {
    when (engine.config.opticsMode) {
        CameraOpticsMode.STANDARD -> Unit
        CameraOpticsMode.NIGHT_VISION -> {
            val phosphor = Color(engine.config.nightVisionPalette.phosphorArgb)
            val gain = engine.config.nightVisionGain.coerceIn(0.6f, 1.6f)
            drawRect(COLOR_NVG_BG.copy(alpha = (0.34f / gain).coerceIn(0.14f, 0.45f)), size = size)
            drawRect(phosphor.copy(alpha = (0.20f * gain).coerceIn(0.12f, 0.34f)), size = size)

            var sy = 0f
            while (sy < h) {
                drawLine(COLOR_NVG_SCANLINE, Offset(0f, sy), Offset(w, sy), strokeWidth = 1.5f)
                sy += 16f
            }

            // Binocular NVG border vignette without creating per-frame RadialGradient shader
            val edgeW = w * 0.12f
            val edgeH = h * 0.10f
            drawRect(COLOR_NVG_VIGNETTE, Offset.Zero, Size(w, edgeH))
            drawRect(COLOR_NVG_VIGNETTE, Offset(0f, h - edgeH), Size(w, edgeH))
            drawRect(COLOR_NVG_VIGNETTE, Offset(0f, edgeH), Size(edgeW, h - edgeH * 2f))
            drawRect(COLOR_NVG_VIGNETTE, Offset(w - edgeW, edgeH), Size(edgeW, h - edgeH * 2f))

            val vp = scratch.tmpProj
            if (basis.projectInto(engine.primaryVortex.x, 1.2f, engine.primaryVortex.z, vp)) {
                drawCircle(phosphor.copy(alpha = 0.72f), radius = 34f, center = Offset(vp.sx, vp.sy), style = STROKE_NVG_RETICLE)
            }
            val cx = w * 0.5f
            val cy = h * 0.5f
            val chCol = phosphor.copy(alpha = 0.7f)
            drawLine(chCol, Offset(cx - 26f, cy), Offset(cx - 10f, cy), 2f)
            drawLine(chCol, Offset(cx + 10f, cy), Offset(cx + 26f, cy), 2f)
            drawLine(chCol, Offset(cx, cy - 26f), Offset(cx, cy - 10f), 2f)
            drawLine(chCol, Offset(cx, cy + 10f), Offset(cx, cy + 26f), 2f)
        }
        CameraOpticsMode.THERMAL_FLIR -> {
            drawRect(COLOR_FLIR_BG, size = size)
            val vp = scratch.tmpProj
            if (basis.projectInto(engine.primaryVortex.x, 1.4f, engine.primaryVortex.z, vp)) {
                val r = (1.9f * vp.scale).coerceIn(24f, 150f)
                val center = Offset(vp.sx, vp.sy)
                drawCircle(Color(0x28EF4444), radius = r, center = center)
                drawCircle(Color(0x55F97316), radius = r * 0.62f, center = center)
                drawCircle(Color(0x88FDE047), radius = r * 0.30f, center = center)
            }
            val vehicles = engine.vehicles
            for (i in 0 until vehicles.size) {
                val v = vehicles[i]
                if (basis.projectInto(v.x, v.y + 0.3f, v.z, vp)) {
                    val vr = (0.95f * vp.scale).coerceIn(14f, 64f)
                    val center = Offset(vp.sx, vp.sy)
                    drawCircle(Color(0x44EF4444), radius = vr, center = center)
                    drawCircle(Color(0x88FEF08A), radius = vr * 0.48f, center = center)
                }
            }
        }
        CameraOpticsMode.IMAX_CINEMA -> {
            val barH = h * 0.065f
            drawRect(COLOR_IMAX_BAR, topLeft = Offset.Zero, size = Size(w, barH))
            drawRect(COLOR_IMAX_BAR, topLeft = Offset(0f, h - barH), size = Size(w, barH))
            val mX = w * 0.08f
            val mY = barH + 22f
            val bY = h - barH - 22f
            val tick = 28f
            drawLine(COLOR_IMAX_TICK, Offset(mX, mY), Offset(mX + tick, mY), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(mX, mY), Offset(mX, mY + tick), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(w - mX, mY), Offset(w - mX - tick, mY), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(w - mX, mY), Offset(w - mX, mY + tick), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(mX, bY), Offset(mX + tick, bY), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(mX, bY), Offset(mX, bY - tick), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(w - mX, bY), Offset(w - mX - tick, bY), 2.5f)
            drawLine(COLOR_IMAX_TICK, Offset(w - mX, bY), Offset(w - mX, bY - tick), 2.5f)
        }
    }
}

private fun DrawScope.draw3DExtrudedProfile(
    scratch: RenderScratch,
    basis: CameraBasis,
    profile: List<ProfilePoint>,
    cx: Float,
    baseY: Float,
    cz: Float,
    width: Float,
    maxHeight: Float,
    length: Float,
    yaw: Float,
    pitch: Float,
    roll: Float,
    primaryColor: Color,
    accentColor: Color
) {
    val hw = width * 0.5f
    if (profile.size < 2) return

    val cr = cos(roll); val sr = sin(roll)
    val cp = cos(pitch); val sp = sin(pitch)
    val cy = cos(yaw); val sy = sin(yaw)

    fun projInto(lx: Float, ly: Float, lz: Float, out: MutableProjectedPoint): Boolean {
        val x1 = lx * cr - ly * sr
        val y1 = lx * sr + ly * cr
        val y2 = y1 * cp - lz * sp
        val z2 = y1 * sp + lz * cp
        val x3 = x1 * cy + z2 * sy
        val z3 = -x1 * sy + z2 * cy
        return basis.projectInto(cx + x3, baseY + y2, cz + z3, out)
    }

    var qCount = 0
    fun pushQuad(
        a: MutableProjectedPoint,
        b: MutableProjectedPoint,
        c: MutableProjectedPoint,
        d: MutableProjectedPoint,
        col: Color
    ) {
        if (qCount >= MAX_EXTRUDE_QUADS || !a.visible || !b.visible || !c.visible || !d.visible) return
        val arr = scratch.extPts[qCount]
        arr[0] = a.sx; arr[1] = a.sy
        arr[2] = b.sx; arr[3] = b.sy
        arr[4] = c.sx; arr[5] = c.sy
        arr[6] = d.sx; arr[7] = d.sy
        scratch.extColors[qCount] = col
        scratch.extDepths[qCount] = (a.depth + b.depth + c.depth + d.depth) * 0.25f
        scratch.extOrder[qCount] = qCount
        qCount++
    }

    val leftSideCol = shadeColor(primaryColor, 0.78f)
    val rightSideCol = shadeColor(primaryColor, 0.92f)
    val topDefaultCol = shadeColor(accentColor, 1.05f)

    // Pre-project ring 0
    var cur = 0
    val pFirst = profile[0]
    val zFirst = (pFirst.x - 0.5f) * length
    val yFirst = pFirst.y * maxHeight
    projInto(-hw, 0f, zFirst, scratch.extRowLeft[0])
    projInto(-hw * 0.90f, yFirst, zFirst, scratch.extRowLeftTop[0])
    projInto(hw, 0f, zFirst, scratch.extRowRight[0])
    projInto(hw * 0.90f, yFirst, zFirst, scratch.extRowRightTop[0])

    for (i in 0 until profile.size - 1) {
        val nxt = 1 - cur
        val p0 = profile[i]
        val p1 = profile[i + 1]
        val z1 = (p1.x - 0.5f) * length
        val y1 = p1.y * maxHeight

        val lb0 = scratch.extRowLeft[cur]; val lt0 = scratch.extRowLeftTop[cur]
        val rb0 = scratch.extRowRight[cur]; val rt0 = scratch.extRowRightTop[cur]

        val lb1 = scratch.extRowLeft[nxt]; val lt1 = scratch.extRowLeftTop[nxt]
        val rb1 = scratch.extRowRight[nxt]; val rt1 = scratch.extRowRightTop[nxt]

        projInto(-hw, 0f, z1, lb1)
        projInto(-hw * 0.90f, y1, z1, lt1)
        projInto(hw, 0f, z1, rb1)
        projInto(hw * 0.90f, y1, z1, rt1)

        pushQuad(lb0, lb1, lt1, lt0, leftSideCol)
        pushQuad(rb0, rb1, rt1, rt0, rightSideCol)

        val isWindshieldDrop = p0.x in 0.45f..0.85f && (p0.y - p1.y) > 0.04f
        pushQuad(lt0, lt1, rt1, rt0, if (isWindshieldDrop) COLOR_GLASS else topDefaultCol)
        cur = nxt
    }

    // Closed Rear Tail Cap
    val capPts = scratch.extCapPts
    projInto(-hw, 0f, zFirst, capPts[0])
    projInto(hw, 0f, zFirst, capPts[1])
    projInto(hw * 0.90f, yFirst, zFirst, capPts[2])
    projInto(-hw * 0.90f, yFirst, zFirst, capPts[3])
    pushQuad(capPts[0], capPts[1], capPts[2], capPts[3], shadeColor(primaryColor, 0.72f))

    // Closed Front Nose Cap
    val last = profile[profile.size - 1]
    val zFront = (last.x - 0.5f) * length
    val yFront = last.y * maxHeight
    projInto(-hw, 0f, zFront, capPts[0])
    projInto(hw, 0f, zFront, capPts[1])
    projInto(hw * 0.90f, yFront, zFront, capPts[2])
    projInto(-hw * 0.90f, yFront, zFront, capPts[3])
    pushQuad(capPts[0], capPts[1], capPts[2], capPts[3], shadeColor(accentColor, 0.96f))

    // Sort quads far-to-near
    val depths = scratch.extDepths
    val order = scratch.extOrder
    for (i in 1 until qCount) {
        val idx = order[i]
        val d = depths[idx]
        var j = i - 1
        while (j >= 0 && depths[order[j]] < d) {
            order[j + 1] = order[j]
            j--
        }
        order[j + 1] = idx
    }

    val path = scratch.path
    for (i in 0 until qCount) {
        val idx = order[i]
        val pts = scratch.extPts[idx]
        path.rewind()
        path.moveTo(pts[0], pts[1])
        path.lineTo(pts[2], pts[3])
        path.lineTo(pts[4], pts[5])
        path.lineTo(pts[6], pts[7])
        path.close()
        drawPath(path, color = scratch.extColors[idx])
        drawPath(path, color = COLOR_BOX_EDGE, style = STROKE_BOX_EDGE)
    }
}

private fun queue3DTornadoFunnel(
    scratch: RenderScratch,
    basis: CameraBasis,
    vortex: VortexCore,
    efLevel: Float,
    isFirenado: Boolean,
    elapsedTime: Float,
    formationScale: Float = 1f
) {
    val layers = 16
    val clampedFormation = formationScale.coerceIn(0.08f, 1f)
    val maxHeight = 7.0f + efLevel * 0.38f
    val baseRadius = (0.44f + efLevel * 0.16f + vortex.pulseBoost * 0.26f) * (0.28f + 0.72f * clampedFormation)
    val tmpProj = scratch.tmpProj

    // 1. Ground-Hugging Dust/Debris Collar & RFD Inflow Streamlines
    if (clampedFormation > 0.28f && basis.projectInto(vortex.x, 0.25f, vortex.z, tmpProj)) {
        val cmd = scratch.nextCmd()
        cmd.kind = CMD_FUNNEL_COLLAR
        cmd.depth = tmpProj.depth + 0.1f
        cmd.cx = vortex.x
        cmd.cz = vortex.z
        cmd.baseRadius = baseRadius
        cmd.efLevel = efLevel
        cmd.isFirenado = isFirenado
        cmd.swirlAngle = vortex.swirlAngle
    }

    // 2. Main Scientific Condensation Funnel + Outer Shear Envelope + Spiraling Ribbons
    val wedgeFactor = ((efLevel - 1.5f) / 5.0f).coerceIn(0f, 1f)
    val expVal = 1.42f - wedgeFactor * 0.35f
    val widthScale = 3.4f - wedgeFactor * 0.6f
    val descentFloorT = ((1f - clampedFormation) * 0.78f).coerceIn(0f, 0.78f)
    for (i in 0 until layers) {
        val t = i.toFloat() / (layers - 1)
        if (t < descentFloorT) continue
        val bendX = sin(elapsedTime * 4.8f + t * 4.2f) * 0.15f * (1f - t * 0.35f) +
            sin(elapsedTime * 9.5f + t * 8.0f) * 0.05f
        val bendZ = cos(elapsedTime * 4.3f + t * 3.8f) * 0.15f * (1f - t * 0.35f) +
            cos(elapsedTime * 8.9f + t * 7.6f) * 0.05f
        val cx = vortex.x + vortex.tiltX * (t * t) + bendX
        val cy = 0.10f + maxHeight * t
        val cz = vortex.z + vortex.tiltZ * (t * t) + bendZ

        val groundFlare = if (t < 0.14f) (1f - t / 0.14f) * 0.55f else 0f
        val r = baseRadius * ((0.62f + t.pow(expVal) * widthScale) + groundFlare)

        if (basis.projectInto(cx, cy, cz, tmpProj)) {
            val cmd = scratch.nextCmd()
            cmd.kind = CMD_FUNNEL_RING
            cmd.depth = tmpProj.depth
            cmd.cx = cx
            cmd.cy = cy
            cmd.cz = cz
            cmd.radius = r
            cmd.t = t
            cmd.efLevel = efLevel
            cmd.isFirenado = isFirenado
            cmd.swirlAngle = vortex.swirlAngle + i * 0.58f
        }
    }

    // 3. Scientific Multi-Vortex Suction Sub-Funnels (for EF2+ mature vortices)
    if (efLevel >= 2.0f && clampedFormation >= 0.72f) {
        val subCount = if (efLevel >= 5.0f) 3 else 2
        val subOrbitR = baseRadius * 0.92f
        for (subIdx in 0 until subCount) {
            val subAng = vortex.swirlAngle * 1.35f + subIdx * (TWO_PI / subCount)
            val sx = vortex.x + cos(subAng) * subOrbitR
            val sz = vortex.z + sin(subAng) * subOrbitR
            if (basis.projectInto(sx, 1.4f, sz, tmpProj)) {
                val cmd = scratch.nextCmd()
                cmd.kind = CMD_SUB_FUNNEL
                cmd.depth = tmpProj.depth
                cmd.cx = vortex.x
                cmd.cz = vortex.z
                cmd.baseRadius = baseRadius
                cmd.maxHeight = maxHeight
                cmd.efLevel = efLevel
                cmd.isFirenado = isFirenado
                cmd.swirlAngle = subAng
                cmd.subIdx = subIdx
                cmd.subCount = subCount
            }
        }
    }
}

private fun DrawScope.drawFunnelCollarCmd(
    scratch: RenderScratch,
    basis: CameraBasis,
    cmd: RenderCmd
) {
    val collarRadius = cmd.baseRadius * (1.75f + cmd.efLevel * 0.14f)
    val inflowColor = if (cmd.isFirenado) Color(0x66FF7838) else Color(0x55A89F91)
    val pt = scratch.tmpProj
    val inflowPath = scratch.inflowPath

    for (inflowIdx in 0 until 6) {
        val baseAng = cmd.swirlAngle * 0.85f + inflowIdx * (TWO_PI / 6f)
        inflowPath.rewind()
        var started = false
        for (s in 0..6) {
            val f = s / 6f
            val rIn = collarRadius * (1.85f - f * 1.15f)
            val a = baseAng + f * 1.45f
            val yIn = 0.05f + f * f * 0.65f
            if (basis.projectInto(cmd.cx + cos(a) * rIn, yIn, cmd.cz + sin(a) * rIn, pt)) {
                if (!started) {
                    inflowPath.moveTo(pt.sx, pt.sy)
                    started = true
                } else {
                    inflowPath.lineTo(pt.sx, pt.sy)
                }
            }
        }
        if (started) {
            drawPath(inflowPath, color = inflowColor, style = STROKE_INFLOW)
        }
    }
    draw3DRing(
        scratch = scratch,
        basis = basis,
        wx = cmd.cx,
        wy = 0.10f,
        wz = cmd.cz,
        radius = collarRadius * 0.85f,
        color = if (cmd.isFirenado) Color(0x88FF6B2B) else Color(0x7778716C),
        strokeWidth = 10f + cmd.efLevel * 1.6f,
        segments = 14
    )
}

private fun DrawScope.drawFunnelRingCmd(
    scratch: RenderScratch,
    basis: CameraBasis,
    cmd: RenderCmd
) {
    val t = cmd.t
    val efLevel = cmd.efLevel
    val isFirenado = cmd.isFirenado
    val coreColor = when {
        isFirenado -> when {
            t < 0.32f -> Color(0x8FFBBF24)
            t < 0.72f -> Color(0x7AFF6B2B)
            else -> Color(0x8A451A03)
        }
        efLevel > 7.05f -> when {
            t < 0.30f -> Color(0x94CBD5E1)
            t < 0.72f -> Color(0x856B21A8)
            else -> Color(0x9E1E1B4B)
        }
        efLevel >= 5.0f -> when {
            t < 0.25f -> Color(0x8AD6D3D1)
            t < 0.70f -> Color(0x8064748B)
            else -> Color(0x941E293B)
        }
        else -> when {
            t < 0.28f -> Color(0xFFE2E8F0).copy(alpha = (0.44f + efLevel * 0.03f).coerceIn(0f, 0.78f))
            t < 0.72f -> Color(0xFF94A3B8).copy(alpha = (0.42f + efLevel * 0.03f).coerceIn(0f, 0.78f))
            else -> Color(0x8A334155)
        }
    }
    val shearMistColor = if (isFirenado) Color(0x28FDBA74) else Color(0x26E2E8F0)
    val ribbonColor = when {
        isFirenado -> Color(0xC7FDE047)
        efLevel > 7.05f -> Color(0xC2E879F9)
        else -> Color(0x8FF8FAFC)
    }

    val pt = scratch.tmpProj
    val sheathPath = scratch.sheathPath
    val ringPath = scratch.ringPath
    val ribbonPath = scratch.ribbonPath
    val cx = cmd.cx
    val cy = cmd.cy
    val cz = cmd.cz
    val r = cmd.radius
    val rOuter = r * 1.24f

    sheathPath.rewind()
    ringPath.rewind()
    var sheathValid = true
    var ringValid = true

    for (s in 0..14) {
        val ca = RING_COS_14[s]
        val sa = RING_SIN_14[s]
        if (sheathValid) {
            if (basis.projectInto(cx + ca * rOuter, cy, cz + sa * rOuter, pt)) {
                if (s == 0) sheathPath.moveTo(pt.sx, pt.sy) else sheathPath.lineTo(pt.sx, pt.sy)
            } else {
                sheathValid = false
            }
        }
        if (ringValid) {
            if (basis.projectInto(cx + ca * r, cy, cz + sa * r, pt)) {
                if (s == 0) ringPath.moveTo(pt.sx, pt.sy) else ringPath.lineTo(pt.sx, pt.sy)
            } else {
                ringValid = false
            }
        }
    }
    if (sheathValid) {
        sheathPath.close()
        drawPath(sheathPath, color = shearMistColor)
    }
    if (ringValid) {
        ringPath.close()
        drawPath(ringPath, color = coreColor)
    }

    val strokeWidth = 2.4f + (1f - t) * 2.6f
    for (helix in 0..1) {
        ribbonPath.rewind()
        var started = false
        val baseA = cmd.swirlAngle + helix * PI.toFloat()
        for (s in 0..5) {
            val a = baseA + s * 0.38f
            if (basis.projectInto(cx + cos(a) * r * 1.06f, cy, cz + sin(a) * r * 1.06f, pt)) {
                if (!started) {
                    ribbonPath.moveTo(pt.sx, pt.sy)
                    started = true
                } else {
                    ribbonPath.lineTo(pt.sx, pt.sy)
                }
            }
        }
        if (started) {
            drawPath(ribbonPath, color = ribbonColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawSubFunnelCmd(
    scratch: RenderScratch,
    basis: CameraBasis,
    cmd: RenderCmd
) {
    val subPath = scratch.subPath
    val pt = scratch.tmpProj
    val subOrbitR = cmd.baseRadius * 0.92f
    subPath.rewind()
    var started = false
    for (step in 0..7) {
        val st = step / 7f
        val a = cmd.swirlAngle + st * 2.4f
        val sr = cmd.baseRadius * (0.28f + st * 0.45f)
        val wx = cmd.cx + cos(a) * subOrbitR * (1f - st * 0.3f) + cos(a * 2f) * sr * 0.35f
        val wy = 0.12f + st * (cmd.maxHeight * 0.58f)
        val wz = cmd.cz + sin(a) * subOrbitR * (1f - st * 0.3f) + sin(a * 2f) * sr * 0.35f
        if (basis.projectInto(wx, wy, wz, pt)) {
            if (!started) {
                subPath.moveTo(pt.sx, pt.sy)
                started = true
            } else {
                subPath.lineTo(pt.sx, pt.sy)
            }
        }
    }
    if (started) {
        drawPath(
            subPath,
            color = if (cmd.isFirenado) Color(0x88FDE047) else Color(0x88CBD5E1),
            style = Stroke(width = 7f + cmd.efLevel * 0.9f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.draw3DSupercellCloud(
    scratch: RenderScratch,
    basis: CameraBasis,
    vortex: VortexCore,
    efLevel: Float,
    isFirenado: Boolean
) {
    val cloudCenter = scratch.tmpProj
    if (!basis.projectInto(vortex.x + vortex.tiltX, 7.2f, vortex.z + vortex.tiltZ, cloudCenter)) return
    val rx = (5.4f + efLevel * 0.70f) * cloudCenter.scale
    val ry = rx * 0.30f
    val col = if (isFirenado) Color(0x883B1408) else Color(0x881E293B)
    val outerCol = if (isFirenado) Color(0x443B1408) else Color(0x441E293B)

    // Layered concentric translucent ovals (zero per-frame RadialGradient shader churn!)
    drawOval(
        color = outerCol,
        topLeft = Offset(cloudCenter.sx - rx, cloudCenter.sy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = col,
        topLeft = Offset(cloudCenter.sx - rx * 0.68f, cloudCenter.sy - ry * 0.68f),
        size = Size(rx * 1.36f, ry * 1.36f)
    )

    if (basis.projectInto(vortex.x + vortex.tiltX * 0.9f, 6.2f, vortex.z + vortex.tiltZ * 0.9f, cloudCenter)) {
        val wrx = (2.8f + efLevel * 0.36f) * cloudCenter.scale
        val wry = wrx * 0.34f
        drawOval(
            color = Color(0x55334155),
            topLeft = Offset(cloudCenter.sx - wrx, cloudCenter.sy - wry),
            size = Size(wrx * 2f, wry * 2f)
        )
        drawOval(
            color = Color(0xAA0F172A),
            topLeft = Offset(cloudCenter.sx - wrx * 0.64f, cloudCenter.sy - wry * 0.64f),
            size = Size(wrx * 1.28f, wry * 1.28f)
        )
    }
}

private fun DrawScope.drawScreenEdgeDebris(
    engine: TornadoEngine,
    w: Float,
    h: Float
) {
    val ef = engine.config.efLevel
    if (ef < 0.7f) return
    val vehicles = engine.vehicles
    val lead = if (vehicles.isNotEmpty()) vehicles[vehicles.size - 1] else null
    val dist = if (lead != null) {
        hypot(engine.primaryVortex.x - lead.x, engine.primaryVortex.z - lead.z)
    } else 4.2f
    val prox = (1f - dist / 8.5f).coerceIn(0.20f, 1f)
    val count = (10 + (ef * 4.5f * prox).toInt()).coerceIn(8, 42)
    val t = engine.elapsedTime
    val cx = w * 0.5f
    val cy = h * 0.46f
    val isFirenado = engine.config.isFirenado
    val leafBase = if (isFirenado) Color(0xFFFF6B2B) else Color(0xFF4D7C0F)
    val metalBase = Color(0xFFCBD5E1)
    val hailBase = if (isFirenado) Color(0xFFFDE047) else Color(0xFFE2E8F0)

    for (i in 0 until count) {
        val speed = 1.6f + (i % 5) * 0.45f + ef * 0.35f
        val angle = (i * 0.91f) + t * speed * (if (i % 2 == 0) 1f else 0.85f)
        val edgeBand = 0.62f + ((i * 17) % 38) / 100f
        val rx = w * 0.54f * edgeBand
        val ry = h * 0.52f * edgeBand
        val px = cx + cos(angle) * rx
        val py = cy + sin(angle) * ry
        val streakLen = (14f + ef * 4.5f) * prox
        val tx = -sin(angle) * streakLen
        val ty = cos(angle) * streakLen
        val alpha = (0.28f + prox * 0.48f).coerceIn(0.18f, 0.76f)

        when (i and 3) {
            0 -> drawLine(
                color = leafBase.copy(alpha = alpha),
                start = Offset(px - tx * 0.5f, py - ty * 0.5f),
                end = Offset(px + tx * 0.5f, py + ty * 0.5f),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round
            )
            1 -> drawLine(
                color = metalBase.copy(alpha = alpha * 0.85f),
                start = Offset(px - tx * 0.6f, py - ty * 0.6f),
                end = Offset(px + tx * 0.6f, py + ty * 0.6f),
                strokeWidth = 3.0f,
                cap = StrokeCap.Round
            )
            2 -> drawCircle(
                color = hailBase.copy(alpha = alpha * 0.75f),
                radius = 3.2f + (i % 3) * 1.4f,
                center = Offset(px, py)
            )
            else -> drawLine(
                color = Color.White.copy(alpha = alpha * 0.38f),
                start = Offset(px - tx * 1.3f, py - ty * 1.3f),
                end = Offset(px + tx * 1.3f, py + ty * 1.3f),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round
            )
        }
    }
}

// --- Zero-Allocation 3D Mesh Primitives ---

private fun DrawScope.draw3DBox(
    scratch: RenderScratch,
    basis: CameraBasis,
    cx: Float,
    cy: Float,
    cz: Float,
    w: Float,
    h: Float,
    d: Float,
    yaw: Float,
    pitch: Float,
    roll: Float,
    baseColor: Color
) {
    val hw = w * 0.5f
    val hh = h * 0.5f
    val hd = d * 0.5f

    val cr = cos(roll); val sr = sin(roll)
    val cp = cos(pitch); val sp = sin(pitch)
    val cyaw = cos(yaw); val syaw = sin(yaw)

    val proj = scratch.boxProj
    for (i in 0 until 8) {
        val lx = if (i == 0 || i == 3 || i == 4 || i == 7) -hw else hw
        val ly = if (i < 4) -hh else hh
        val lz = if (i == 0 || i == 1 || i == 4 || i == 5) -hd else hd

        val x1 = lx * cr - ly * sr
        val y1 = lx * sr + ly * cr
        val y2 = y1 * cp - lz * sp
        val z2 = y1 * sp + lz * cp
        val x3 = x1 * cyaw + z2 * syaw
        val z3 = -x1 * syaw + z2 * cyaw
        basis.projectInto(cx + x3, cy + y2, cz + z3, proj[i])
    }

    val faceDepth = scratch.faceDepth
    val faceOrder = scratch.faceOrder
    var validCount = 0
    for (f in 0 until 5) {
        val idx = BOX_FACES[f]
        val p0 = proj[idx[0]]
        val p1 = proj[idx[1]]
        val p2 = proj[idx[2]]
        val p3 = proj[idx[3]]
        if (p0.visible && p1.visible && p2.visible && p3.visible) {
            faceDepth[f] = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f
            faceOrder[validCount++] = f
        }
    }

    for (i in 1 until validCount) {
        val f = faceOrder[i]
        val dVal = faceDepth[f]
        var j = i - 1
        while (j >= 0 && faceDepth[faceOrder[j]] < dVal) {
            faceOrder[j + 1] = faceOrder[j]
            j--
        }
        faceOrder[j + 1] = f
    }

    val path = scratch.path
    for (i in 0 until validCount) {
        val f = faceOrder[i]
        val idx = BOX_FACES[f]
        val p0 = proj[idx[0]]
        val p1 = proj[idx[1]]
        val p2 = proj[idx[2]]
        val p3 = proj[idx[3]]
        path.rewind()
        path.moveTo(p0.sx, p0.sy)
        path.lineTo(p1.sx, p1.sy)
        path.lineTo(p2.sx, p2.sy)
        path.lineTo(p3.sx, p3.sy)
        path.close()
        drawPath(path, color = shadeColor(baseColor, BOX_FACE_SHADES[f]))
        drawPath(path, color = COLOR_BOX_EDGE, style = STROKE_BOX_EDGE)
    }
}

private fun DrawScope.draw3DPyramidRoof(
    scratch: RenderScratch,
    basis: CameraBasis,
    cx: Float,
    cy: Float,
    cz: Float,
    w: Float,
    h: Float,
    d: Float,
    yaw: Float,
    pitch: Float,
    roll: Float,
    baseColor: Color
) {
    val hw = w * 0.5f
    val hd = d * 0.5f

    val cr = cos(roll); val sr = sin(roll)
    val cp = cos(pitch); val sp = sin(pitch)
    val cyaw = cos(yaw); val syaw = sin(yaw)

    val proj = scratch.pyrProj
    for (i in 0 until 5) {
        val lx: Float
        val ly: Float
        val lz: Float
        when (i) {
            0 -> { lx = -hw; ly = 0f; lz = -hd }
            1 -> { lx = hw; ly = 0f; lz = -hd }
            2 -> { lx = hw; ly = 0f; lz = hd }
            3 -> { lx = -hw; ly = 0f; lz = hd }
            else -> { lx = 0f; ly = h; lz = 0f }
        }
        val x1 = lx * cr - ly * sr
        val y1 = lx * sr + ly * cr
        val y2 = y1 * cp - lz * sp
        val z2 = y1 * sp + lz * cp
        val x3 = x1 * cyaw + z2 * syaw
        val z3 = -x1 * syaw + z2 * cyaw
        basis.projectInto(cx + x3, cy + y2, cz + z3, proj[i])
    }

    val triDepth = scratch.triDepth
    val triOrder = scratch.triOrder
    var validCount = 0
    for (t in 0 until 4) {
        val idx = PYRAMID_TRIS[t]
        val p0 = proj[idx[0]]
        val p1 = proj[idx[1]]
        val p2 = proj[idx[2]]
        if (p0.visible && p1.visible && p2.visible) {
            triDepth[t] = (p0.depth + p1.depth + p2.depth) / 3f
            triOrder[validCount++] = t
        }
    }

    for (i in 1 until validCount) {
        val t = triOrder[i]
        val dVal = triDepth[t]
        var j = i - 1
        while (j >= 0 && triDepth[triOrder[j]] < dVal) {
            triOrder[j + 1] = triOrder[j]
            j--
        }
        triOrder[j + 1] = t
    }

    val path = scratch.path
    for (i in 0 until validCount) {
        val t = triOrder[i]
        val idx = PYRAMID_TRIS[t]
        val p0 = proj[idx[0]]
        val p1 = proj[idx[1]]
        val p2 = proj[idx[2]]
        path.rewind()
        path.moveTo(p0.sx, p0.sy)
        path.lineTo(p1.sx, p1.sy)
        path.lineTo(p2.sx, p2.sy)
        path.close()
        drawPath(path, color = shadeColor(baseColor, PYRAMID_TRI_SHADES[t]))
    }
}

private fun rotate3DInto(
    x: Float,
    y: Float,
    z: Float,
    yaw: Float,
    pitch: Float,
    roll: Float,
    out: FloatArray
) {
    val cr = cos(roll); val sr = sin(roll)
    val x1 = x * cr - y * sr
    val y1 = x * sr + y * cr

    val cp = cos(pitch); val sp = sin(pitch)
    val y2 = y1 * cp - z * sp
    val z2 = y1 * sp + z * cp

    val cy = cos(yaw); val sy = sin(yaw)
    out[0] = x1 * cy + z2 * sy
    out[1] = y2
    out[2] = -x1 * sy + z2 * cy
}

private fun shadeColor(c: Color, factor: Float): Color = Color(
    red = (c.red * factor).coerceIn(0f, 1f),
    green = (c.green * factor).coerceIn(0f, 1f),
    blue = (c.blue * factor).coerceIn(0f, 1f),
    alpha = c.alpha
)

private fun DrawScope.draw3DQuad(
    scratch: RenderScratch,
    basis: CameraBasis,
    x1: Float, y1: Float, z1: Float,
    x2: Float, y2: Float, z2: Float,
    x3: Float, y3: Float, z3: Float,
    x4: Float, y4: Float, z4: Float,
    color: Color
) {
    val p1 = scratch.pt0; val p2 = scratch.pt1; val p3 = scratch.pt2; val p4 = scratch.pt3
    if (!basis.projectInto(x1, y1, z1, p1)) return
    if (!basis.projectInto(x2, y2, z2, p2)) return
    if (!basis.projectInto(x3, y3, z3, p3)) return
    if (!basis.projectInto(x4, y4, z4, p4)) return
    val path = scratch.path
    path.rewind()
    path.moveTo(p1.sx, p1.sy)
    path.lineTo(p2.sx, p2.sy)
    path.lineTo(p3.sx, p3.sy)
    path.lineTo(p4.sx, p4.sy)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.draw3DGroundDisk(
    scratch: RenderScratch,
    basis: CameraBasis,
    wx: Float,
    wy: Float,
    wz: Float,
    radius: Float,
    color: Color
) {
    val path = scratch.path
    val p = scratch.tmpProj
    path.rewind()
    for (i in 0..12) {
        if (!basis.projectInto(wx + RING_COS_12[i] * radius, wy, wz + RING_SIN_12[i] * radius, p)) return
        if (i == 0) path.moveTo(p.sx, p.sy) else path.lineTo(p.sx, p.sy)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.draw3DRing(
    scratch: RenderScratch,
    basis: CameraBasis,
    wx: Float,
    wy: Float,
    wz: Float,
    radius: Float,
    color: Color,
    strokeWidth: Float,
    segments: Int
) {
    val path = scratch.path
    val p = scratch.tmpProj
    path.rewind()
    for (i in 0..segments) {
        val a = (i.toFloat() / segments) * TWO_PI
        if (!basis.projectInto(wx + cos(a) * radius, wy, wz + sin(a) * radius, p)) return
        if (i == 0) path.moveTo(p.sx, p.sy) else path.lineTo(p.sx, p.sy)
    }
    path.close()
    drawPath(path, color = color, style = Stroke(width = strokeWidth))
}
