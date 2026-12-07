package com.example.domain.engine

import com.example.domain.model.HyderabadEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyderabadRoadGeneratorTest {

    private val generator = HyderabadRoadGenerator()

    @Test
    fun `start pad elevation is flat for all Hyderabad environments`() {
        HyderabadEnvironment.entries.forEach { env ->
            assertEquals(0f, generator.elevationAt(0f, env), 0.001f)
            assertEquals(0f, generator.elevationAt(10f, env), 0.001f)
        }
    }

    @Test
    fun `Deccan Hills ORR has greater elevation variation than Charminar Old City`() {
        var charminarMax = 0f
        var orrMax = 0f
        for (x in 20..400 step 5) {
            charminarMax = maxOf(charminarMax, kotlin.math.abs(generator.elevationAt(x.toFloat(), HyderabadEnvironment.CHARMINAR_OLD_CITY)))
            orrMax = maxOf(orrMax, kotlin.math.abs(generator.elevationAt(x.toFloat(), HyderabadEnvironment.OUTER_RING_ROAD)))
        }
        assertTrue("ORR hills ($orrMax) should have larger amplitude than Charminar ($charminarMax)", orrMax > charminarMax)
    }

    @Test
    fun `generateChunk creates obstacles, collectibles, and Hyderabad traffic with unique IDs`() {
        val chunk = generator.generateChunk(
            fromX = 40f,
            toX = 260f,
            environment = HyderabadEnvironment.CHARMINAR_OLD_CITY,
            startEntityId = 1
        )

        assertFalse("Should generate Indian road obstacles", chunk.obstacles.isEmpty())
        assertFalse("Should generate collectible stars and chai", chunk.collectibles.isEmpty())
        assertFalse("Should generate Hyderabad traffic entities", chunk.traffic.isEmpty())

        val allIds = chunk.obstacles.map { it.id } + chunk.collectibles.map { it.id } + chunk.traffic.map { it.id }
        assertEquals("All entity IDs must be unique", allIds.size, allIds.toSet().size)
        assertTrue(chunk.nextEntityId > allIds.max())
    }

    @Test
    fun `landmarkCallout returns non-blank Hyderabad callouts for every route`() {
        HyderabadEnvironment.entries.forEach { env ->
            for (i in 0 until 6) {
                val callout = generator.landmarkCallout(env, i)
                assertTrue("Callout should not be blank for $env", callout.isNotBlank())
            }
        }
    }
}
