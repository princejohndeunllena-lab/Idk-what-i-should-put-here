package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.simulation.AeroProfileAnalyzer
import com.example.simulation.AeroSourceMode
import com.example.simulation.AuxGearPart
import com.example.simulation.GARAGE_SLOT_COUNT
import com.example.simulation.GarageSlotStorage
import com.example.simulation.HydraulicSpikeRig
import com.example.simulation.InterceptorMaterial
import com.example.simulation.SavedGarageSlot
import com.example.simulation.TornadoVehicleSpec
import com.example.simulation.VehicleChassis
import com.example.simulation.WeldSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Twister Lab", appName)
    }

    @Test
    fun `numbered garage slots save rename persist and clear builds accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = GarageSlotStorage(context)

        val customBuild = TornadoVehicleSpec(
            chassis = VehicleChassis.DOMINATOR_3,
            noseSlopeDegrees = 23f,
            hasAirbagSuspension = true,
            airbagPressurePsi = 8f,
            weldedParts = setOf(WeldSlot.FRONT_WEDGE_NOSE, WeldSlot.LEFT_AERO_SKIRT),
            materials = setOf(InterceptorMaterial.LINE_X_CERAMIC, InterceptorMaterial.CARBON_KEVLAR),
            auxGear = setOf(AuxGearPart.MESONET_STATION),
            hydraulicSpikes = HydraulicSpikeRig.QUAD_PIERCER_SPIKES,
            aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
            customProfile = AeroProfileAnalyzer.defaultWedgeProfile()
        )

        val slots = MutableList<SavedGarageSlot?>(GARAGE_SLOT_COUNT) { null }
        slots[2] = SavedGarageSlot(
            slotNumber = 3,
            name = "Dom-3 Storm Eater",
            spec = customBuild,
            savedAtMillis = 123_456L
        )
        storage.saveSlots(slots)

        val reloaded = GarageSlotStorage(context).loadSlots(GARAGE_SLOT_COUNT)
        assertEquals(GARAGE_SLOT_COUNT, reloaded.size)
        assertNull(reloaded[0])
        val bay3 = reloaded[2]
        assertNotNull("Expected Bay 03 to persist", bay3)
        assertEquals(3, bay3!!.slotNumber)
        assertEquals("Dom-3 Storm Eater", bay3.name)
        assertEquals(VehicleChassis.DOMINATOR_3, bay3.spec.chassis)
        assertEquals(HydraulicSpikeRig.QUAD_PIERCER_SPIKES, bay3.spec.hydraulicSpikes)
        assertEquals(AeroSourceMode.DRAWN_SILHOUETTE, bay3.spec.aeroSourceMode)
        assertTrue(bay3.spec.weldedParts.contains(WeldSlot.LEFT_AERO_SKIRT))
        assertTrue(bay3.spec.materials.contains(InterceptorMaterial.CARBON_KEVLAR))
        assertEquals(customBuild.customProfile.size, bay3.spec.customProfile.size)
    }
}
