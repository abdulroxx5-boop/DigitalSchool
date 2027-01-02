package com.digitalschool.app.render3d

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Procedural mesh builder for the 3D pilot — every vertex and normal is generated here, so no
 * external model files, no licensing questions, and nothing to download. Momo is assembled from
 * ellipsoids (head, body, ears, nose, feet); the pilot's question is whether this reads well
 * enough in 3D before any real character model is ever considered.
 */
object MomoMesh {

    /** Indexed triangle mesh with per-vertex unit normals. */
    data class Mesh(val positions: FloatArray, val normals: FloatArray, val indices: ShortArray)

    /** UV sphere: (stacks+1)·(slices+1) vertices, two triangles per quad. */
    fun uvSphere(stacks: Int, slices: Int, radius: Float): Mesh {
        require(stacks >= 2 && slices >= 3) { "sphere needs stacks>=2, slices>=3" }
        require(radius > 0f) { "radius must be positive" }
        val positions = FloatArray((stacks + 1) * (slices + 1) * 3)
        val normals = FloatArray((stacks + 1) * (slices + 1) * 3)
        var v = 0
        for (i in 0..stacks) {
            val phi = PI * i / stacks
            val y = cos(phi).toFloat()
            val r = sin(phi).toFloat()
            for (j in 0..slices) {
                val theta = 2.0 * PI * j / slices
                val x = (r * cos(theta)).toFloat()
                val z = (r * sin(theta)).toFloat()
                positions[v] = x * radius
                positions[v + 1] = y * radius
                positions[v + 2] = z * radius
                normals[v] = x
                normals[v + 1] = y
                normals[v + 2] = z
                v += 3
            }
        }
        val indices = ShortArray(stacks * slices * 6)
        var t = 0
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * (slices + 1) + j).toShort()
                val b = (a + (slices + 1)).toShort()
                indices[t++] = a
                indices[t++] = b
                indices[t++] = (a + 1).toShort()
                indices[t++] = b
                indices[t++] = (b + 1).toShort()
                indices[t++] = (a + 1).toShort()
            }
        }
        return Mesh(positions, normals, indices)
    }

    /** One ellipsoid part of the assembled figure, tinted per part. */
    data class Part(
        val mesh: Mesh,
        val offsetX: Float,
        val offsetY: Float,
        val offsetZ: Float,
        val scaleX: Float,
        val scaleY: Float,
        val scaleZ: Float,
        val colorR: Float,
        val colorG: Float,
        val colorB: Float,
    )

    private const val CREAM_R = 0.98f
    private const val CREAM_G = 0.94f
    private const val CREAM_B = 0.88f

    /** The pilot figure: low-poly Momo from 7 ellipsoids on one shared sphere mesh. */
    fun momoParts(): List<Part> {
        val sphere = uvSphere(stacks = 14, slices = 20, radius = 1f)
        fun part(
            ox: Float, oy: Float, oz: Float,
            sx: Float, sy: Float, sz: Float,
            r: Float = CREAM_R, g: Float = CREAM_G, b: Float = CREAM_B,
        ) = Part(sphere, ox, oy, oz, sx, sy, sz, r, g, b)

        return listOf(
            part(0f, 0.30f, 0f, 0.62f, 0.58f, 0.58f),                       // head
            part(0f, -0.52f, 0f, 0.50f, 0.46f, 0.46f),                      // body
            part(-0.27f, 0.98f, -0.02f, 0.16f, 0.46f, 0.20f),               // left ear
            part(0.27f, 0.98f, -0.02f, 0.16f, 0.46f, 0.20f),               // right ear
            part(0f, 0.16f, 0.52f, 0.09f, 0.07f, 0.07f, 0.95f, 0.62f, 0.64f), // nose
            part(-0.24f, -0.92f, 0.08f, 0.16f, 0.10f, 0.20f),               // left foot
            part(0.24f, -0.92f, 0.08f, 0.16f, 0.10f, 0.20f),               // right foot
        )
    }

    /** Every normal stays unit-length and finite — the lighting depends on it. */
    fun normalsAreUnit(mesh: Mesh): Boolean {
        for (i in mesh.normals.indices step 3) {
            val x = mesh.normals[i]
            val y = mesh.normals[i + 1]
            val z = mesh.normals[i + 2]
            val length = sqrt(x * x + y * y + z * z)
            if (kotlin.math.abs(length - 1f) > 1e-4f) return false
        }
        return true
    }
}
