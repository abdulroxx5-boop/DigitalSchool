package com.digitalschool.app.render3d

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Momo3DMathTest {

    @Test
    fun `identity leaves vectors untouched`() {
        val m = Momo3DMath.identity()
        val v = floatArrayOf(1f, 2f, 3f, 1f)
        val out = FloatArray(4)
        for (r in 0 until 4) {
            out[r] = m[r] * v[0] + m[4 + r] * v[1] + m[8 + r] * v[2] + m[12 + r] * v[3]
        }
        assertEquals(1f, out[0], 1e-6f)
        assertEquals(2f, out[1], 1e-6f)
        assertEquals(3f, out[2], 1e-6f)
        assertEquals(1f, out[3], 1e-6f)
    }

    @Test
    fun `multiplying with identity is a no-op`() {
        val a = Momo3DMath.rotateY(30f)
        assertEquals(a.contentEquals(Momo3DMath.multiply(a, Momo3DMath.identity())), true)
        assertEquals(a.contentEquals(Momo3DMath.multiply(Momo3DMath.identity(), a)), true)
    }

    @Test
    fun `rotateY turns +x towards -z`() {
        val m = Momo3DMath.rotateY(90f)
        val out = FloatArray(4)
        for (r in 0 until 4) {
            out[r] = m[r] * 1f + m[4 + r] * 0f + m[8 + r] * 0f + m[12 + r] * 1f
        }
        assertEquals(0f, out[0], 1e-4f)
        assertEquals(0f, out[1], 1e-4f)
        assertEquals(-1f, out[2], 1e-4f)
    }

    @Test
    fun `perspective matches the standard projection entries`() {
        val m = Momo3DMath.perspective(45f, 2f, 1f, 3f)
        val f = 1f / kotlin.math.tan(Math.toRadians(22.5)).toFloat()
        assertEquals(f / 2f, m[0], 1e-4f)
        assertEquals(f, m[5], 1e-4f)
        assertEquals(-2f, m[10], 1e-4f) // (far+near)/(near-far)
        assertEquals(-1f, m[11], 1e-6f)
        assertEquals(-3f, m[14], 1e-4f) // 2·far·near/(near-far)
        assertEquals(0f, m[15], 1e-6f)
    }

    @Test
    fun `normal matrix rescales by the inverse scale`() {
        val n = Momo3DMath.normalMatrix(0f, 0f, 2f, 1f, 1f)
        assertEquals(0.5f, n[0], 1e-6f)
        assertEquals(1f, n[4], 1e-6f)
        assertEquals(1f, n[8], 1e-6f)
    }

    @Test
    fun `clamp honours bounds`() {
        assertEquals(2f, Momo3DMath.clamp(1f, 2f, 5f), 0f)
        assertEquals(6f, Momo3DMath.clamp(9f, 2f, 6f), 0f)
        assertEquals(3.5f, Momo3DMath.clamp(3.5f, 2f, 6f), 0f)
    }
}

class MomoMeshTest {

    @Test
    fun `uv sphere has the promised vertex and index counts`() {
        val mesh = MomoMesh.uvSphere(stacks = 4, slices = 6, radius = 1f)
        assertEquals(5 * 7 * 3, mesh.positions.size)
        assertEquals(4 * 6 * 6, mesh.indices.size)
    }

    @Test
    fun `every normal is unit length`() {
        val mesh = MomoMesh.uvSphere(stacks = 14, slices = 20, radius = 1.7f)
        assertTrue(MomoMesh.normalsAreUnit(mesh))
    }

    @Test
    fun `sphere positions lie on the requested radius`() {
        val mesh = MomoMesh.uvSphere(stacks = 6, slices = 8, radius = 2f)
        for (i in mesh.positions.indices step 3) {
            val x = mesh.positions[i]
            val y = mesh.positions[i + 1]
            val z = mesh.positions[i + 2]
            assertEquals(2f, kotlin.math.sqrt(x * x + y * y + z * z), 1e-3f)
        }
    }

    @Test
    fun `the momo figure is seven tinted parts sharing one mesh`() {
        val parts = MomoMesh.momoParts()
        assertEquals(7, parts.size)
        parts.forEach { part ->
            assertEquals(14 * 20, part.mesh.indices.size / 6)
            assertTrue(part.scaleX > 0f && part.scaleY > 0f && part.scaleZ > 0f)
            assertTrue(part.colorR in 0f..1f && part.colorG in 0f..1f && part.colorB in 0f..1f)
        }
    }
}
