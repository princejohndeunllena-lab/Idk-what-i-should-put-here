package com.example.simulation

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GarageSlotStorage(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSlots(slotCount: Int = GARAGE_SLOT_COUNT): List<SavedGarageSlot?> {
        val raw = prefs.getString(KEY_SLOTS_JSON, null) ?: return List(slotCount) { null }
        return deserializeSlots(raw, slotCount)
    }

    fun saveSlots(slots: List<SavedGarageSlot?>) {
        prefs.edit().putString(KEY_SLOTS_JSON, serializeSlots(slots)).apply()
    }

    companion object {
        private const val PREFS_NAME = "twister_lab_garage_bays"
        private const val KEY_SLOTS_JSON = "saved_garage_slots_v1"

        fun serializeSlots(slots: List<SavedGarageSlot?>): String {
            val arr = JSONArray()
            slots.forEach { slot ->
                if (slot == null) {
                    arr.put(JSONObject.NULL)
                } else {
                    arr.put(
                        JSONObject().apply {
                            put("slotNumber", slot.slotNumber)
                            put("name", slot.name)
                            put("savedAtMillis", slot.savedAtMillis)
                            put("spec", serializeSpec(slot.spec))
                        }
                    )
                }
            }
            return arr.toString()
        }

        fun deserializeSlots(rawJson: String, slotCount: Int = GARAGE_SLOT_COUNT): List<SavedGarageSlot?> {
            val result = MutableList<SavedGarageSlot?>(slotCount) { null }
            return try {
                val arr = JSONArray(rawJson)
                for (i in 0 until minOf(arr.length(), slotCount)) {
                    val item = arr.optJSONObject(i) ?: continue
                    val slotNum = item.optInt("slotNumber", i + 1).coerceIn(1, slotCount)
                    val specObj = item.optJSONObject("spec") ?: continue
                    val spec = deserializeSpec(specObj)
                    val defaultName = "${spec.chassis.title} #$slotNum"
                    val name = item.optString("name", defaultName).ifBlank { defaultName }
                    val savedAt = item.optLong("savedAtMillis", System.currentTimeMillis())
                    result[slotNum - 1] = SavedGarageSlot(
                        slotNumber = slotNum,
                        name = name,
                        spec = spec,
                        savedAtMillis = savedAt
                    )
                }
                result
            } catch (_: Exception) {
                List(slotCount) { null }
            }
        }

        fun serializeSpec(spec: TornadoVehicleSpec): JSONObject {
            return JSONObject().apply {
                put("chassis", spec.chassis.name)
                put("pod", spec.pod.name)
                put("radarTier", spec.radarTier.name)
                put("livery", spec.livery.name)
                put("noseSlopeDegrees", spec.noseSlopeDegrees.toDouble())
                put("frameStanceWidth", spec.frameStanceWidth.toDouble())
                put("rideHeightClearance", spec.rideHeightClearance.toDouble())
                put("hasAirbagSuspension", spec.hasAirbagSuspension)
                put("airbagPressurePsi", spec.airbagPressurePsi.toDouble())
                put("dashboardTheme", spec.dashboardTheme.name)
                put("dashLedPalette", spec.dashLedPalette.name)
                put("steeringWheelStyle", spec.steeringWheelStyle.name)
                put("driverEyeOffset", spec.driverEyeOffset.toDouble())
                put("selectedProbeType", spec.selectedProbeType.name)
                put("weldedParts", JSONArray(spec.weldedParts.map { it.name }))
                put("materials", JSONArray(spec.materials.map { it.name }))
                put("auxGear", JSONArray(spec.auxGear.map { it.name }))
                put("hydraulicSpikes", spec.hydraulicSpikes.name)
                put("hydraulicPressurePsi", spec.hydraulicPressurePsi.toDouble())
                put("aeroSourceMode", spec.aeroSourceMode.name)
                val profileArr = JSONArray()
                spec.customProfile.forEach { pt ->
                    profileArr.put(
                        JSONObject().apply {
                            put("x", pt.x.toDouble())
                            put("y", pt.y.toDouble())
                        }
                    )
                }
                put("customProfile", profileArr)
                spec.photoLabel?.let { put("photoLabel", it) }
                spec.photoPrimaryArgb?.let { put("photoPrimaryArgb", it) }
                spec.photoAccentArgb?.let { put("photoAccentArgb", it) }
            }
        }

        fun deserializeSpec(obj: JSONObject): TornadoVehicleSpec {
            val welds = mutableSetOf<WeldSlot>()
            obj.optJSONArray("weldedParts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    enumOrNull<WeldSlot>(arr.optString(i))?.let { welds.add(it) }
                }
            }
            val mats = mutableSetOf<InterceptorMaterial>()
            obj.optJSONArray("materials")?.let { arr ->
                for (i in 0 until arr.length()) {
                    enumOrNull<InterceptorMaterial>(arr.optString(i))?.let { mats.add(it) }
                }
            }
            val gear = mutableSetOf<AuxGearPart>()
            obj.optJSONArray("auxGear")?.let { arr ->
                for (i in 0 until arr.length()) {
                    enumOrNull<AuxGearPart>(arr.optString(i))?.let { gear.add(it) }
                }
            }
            val profile = mutableListOf<ProfilePoint>()
            obj.optJSONArray("customProfile")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val pObj = arr.optJSONObject(i) ?: continue
                    profile.add(
                        ProfilePoint(
                            x = pObj.optDouble("x", 0.0).toFloat(),
                            y = pObj.optDouble("y", 0.5).toFloat()
                        )
                    )
                }
            }

            return TornadoVehicleSpec(
                chassis = enumOrDefault(obj.optString("chassis"), VehicleChassis.STARTER_PICKUP),
                pod = enumOrDefault(obj.optString("pod"), InstrumentPod.ANEMOMETER),
                radarTier = enumOrDefault(obj.optString("radarTier"), RadarSystemTier.BASIC_SCANNER),
                livery = enumOrDefault(obj.optString("livery"), VehicleLivery.STORM_TEAL),
                noseSlopeDegrees = obj.optDouble("noseSlopeDegrees", 52.0).toFloat(),
                frameStanceWidth = obj.optDouble("frameStanceWidth", 1.0).toFloat(),
                rideHeightClearance = obj.optDouble("rideHeightClearance", 0.14).toFloat(),
                hasAirbagSuspension = obj.optBoolean("hasAirbagSuspension", false),
                airbagPressurePsi = obj.optDouble("airbagPressurePsi", 45.0).toFloat(),
                dashboardTheme = enumOrDefault(obj.optString("dashboardTheme"), DashboardTheme.STOCK_CHARCOAL),
                dashLedPalette = enumOrDefault(obj.optString("dashLedPalette"), DashLedPalette.CYAN),
                steeringWheelStyle = enumOrDefault(obj.optString("steeringWheelStyle"), SteeringWheelStyle.CLASSIC_RUGGED),
                driverEyeOffset = obj.optDouble("driverEyeOffset", 0.0).toFloat(),
                selectedProbeType = enumOrDefault(obj.optString("selectedProbeType"), ProbeType.TURTLE_DISK),
                weldedParts = welds,
                materials = mats,
                auxGear = gear,
                hydraulicSpikes = enumOrDefault(obj.optString("hydraulicSpikes"), HydraulicSpikeRig.NONE),
                hydraulicPressurePsi = obj.optDouble("hydraulicPressurePsi", 20_000.0).toFloat(),
                aeroSourceMode = enumOrDefault(obj.optString("aeroSourceMode"), AeroSourceMode.PRESET_FRAME),
                customProfile = profile,
                photoLabel = if (obj.has("photoLabel") && !obj.isNull("photoLabel")) obj.optString("photoLabel") else null,
                photoPrimaryArgb = if (obj.has("photoPrimaryArgb") && !obj.isNull("photoPrimaryArgb")) obj.optLong("photoPrimaryArgb") else null,
                photoAccentArgb = if (obj.has("photoAccentArgb") && !obj.isNull("photoAccentArgb")) obj.optLong("photoAccentArgb") else null
            )
        }

        private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T {
            return enumOrNull<T>(name) ?: default
        }

        private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? {
            if (name.isBlank()) return null
            return try {
                enumValueOf<T>(name)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}
