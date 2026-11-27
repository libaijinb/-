package com.example

import androidx.compose.ui.geometry.Offset
import com.example.ui.computeMindMapConnector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MindMapConnectorGeometryTest {

    @Test
    fun `connector endpoints match measured root and branch anchors without gaps`() {
        val rootAnchor = Offset(120f, 180f)
        val branchAnchors = listOf(
            Offset(210f, 64f),
            Offset(210f, 180f),
            Offset(210f, 320f)
        )

        branchAnchors.forEach { branchAnchor ->
            val curve = computeMindMapConnector(rootAnchor, branchAnchor)
            assertEquals("Start X must match root anchor", rootAnchor.x, curve.start.x, 0.001f)
            assertEquals("Start Y must match root anchor", rootAnchor.y, curve.start.y, 0.001f)
            assertEquals("End X must match branch anchor", branchAnchor.x, curve.end.x, 0.001f)
            assertEquals("End Y must match branch anchor", branchAnchor.y, curve.end.y, 0.001f)
            assertTrue("Control1 X must advance to the right", curve.control1.x > curve.start.x)
            assertTrue("Control2 X must precede branch anchor", curve.control2.x < curve.end.x)
        }
    }

    @Test
    fun `connector stays finite and maintains minimum horizontal bend on narrow viewports`() {
        val rootAnchor = Offset(80f, 100f)
        val tightBranchAnchor = Offset(84f, 240f)

        val curve = computeMindMapConnector(rootAnchor, tightBranchAnchor)

        assertEquals(rootAnchor, curve.start)
        assertEquals(tightBranchAnchor, curve.end)
        assertFalse(curve.control1.x.isNaN() || curve.control1.y.isNaN())
        assertFalse(curve.control2.x.isNaN() || curve.control2.y.isNaN())
        assertTrue("Minimum horizontal bend prevents kink", curve.control1.x - curve.start.x >= 12f)
        assertTrue("Minimum horizontal bend prevents kink", curve.end.x - curve.control2.x >= 12f)
    }
}
