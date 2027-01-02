package com.digitalschool.app.render3d

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Minimal column-major 4x4 matrix toolkit for the Momo 3D pilot — pure, JVM-tested, and
 * dependency-free by design: the POC must prove the interaction quality BEFORE any big
 * renderer dependency is even considered. Conventions match GLES uniforms (column-major).
 */
object Momo3DMath {

    fun identity(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f,
        0f, 0f, 1f, 0f,
        0f, 0f, 0f, 1f,
    )

    /** Column-major multiply: out = a · b. */
    fun multiply(a: FloatArray, b: FloatArray): FloatArray {
        val out = FloatArray(16)
        for (c in 0 until 4) {
            for (r in 0 until 4) {
                var sum = 0f
                for (k in 0 until 4) sum += a[k * 4 + r] * b[c * 4 + k]
                out[c * 4 + r] = sum
            }
        }
        return out
    }

    fun perspective(fovyDegrees: Float, aspect: Float, near: Float, far: Float): FloatArray {
        val f = 1f / tan(Math.toRadians(fovyDegrees.toDouble()) / 2.0).toFloat()
        val nf = 1f / (near - far)
        return floatArrayOf(
            f / aspect, 0f, 0f, 0f,
            0f, f, 0f, 0f,
            0f, 0f, (far + near) * nf, -1f,
            0f, 0f, 2f * far * near * nf, 0f,
        )
    }

    fun rotateX(degrees: Float): FloatArray {
        val r = Math.toRadians(degrees.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        return floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, c, s, 0f,
            0f, -s, c, 0f,
            0f, 0f, 0f, 1f,
        )
    }

    fun rotateY(degrees: Float): FloatArray {
        val r = Math.toRadians(degrees.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        return floatArrayOf(
            c, 0f, -s, 0f,
            0f, 1f, 0f, 0f,
            s, 0f, c, 0f,
            0f, 0f, 0f, 1f,
        )
    }

    fun translate(x: Float, y: Float, z: Float): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f,
        0f, 0f, 1f, 0f,
        x, y, z, 1f,
    )

    fun scale(sx: Float, sy: Float, sz: Float): FloatArray = floatArrayOf(
        sx, 0f, 0f, 0f,
        0f, sy, 0f, 0f,
        0f, 0f, sz, 0f,
        0f, 0f, 0f, 1f,
    )

    /**
     * Upper-3x3 normal matrix for a rotateY·rotateX·scale transform: rotation part composed,
     * then axes rescaled by 1/s — the inverse-transpose for axis-aligned scales with pure
     * rotations (enough for this pilot's lighting).
     */
    fun normalMatrix(yawDegrees: Float, pitchDegrees: Float, sx: Float, sy: Float, sz: Float): FloatArray {
        val rot = multiply(rotateY(yawDegrees), rotateX(pitchDegrees))
        val inv = floatArrayOf(1f / sx, 1f / sy, 1f / sz)
        val out = FloatArray(9)
        for (c in 0 until 3) {
            for (r in 0 until 3) {
                out[c * 3 + r] = rot[c * 4 + r] * inv[c]
            }
        }
        return out
    }

    fun clamp(value: Float, min: Float, max: Float): Float =
        when {
            value < min -> min
            value > max -> max
            else -> value
        }
}
