package com.digitalschool.app.render3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Real OpenGL ES 2.0 renderer for the Momo 3D pilot: perspective projection, depth test and
 * per-fragment Lambert lighting over procedurally generated ellipsoids. No external renderer
 * dependency — this pilot exists to decide whether one is ever justified. Frame timing is
 * measured, not estimated; the reported FPS is a real counter.
 */
class MomoRenderer(private val onFps: (Int) -> Unit) : GLSurfaceView.Renderer {

    @Volatile var yawDegrees: Float = -18f
    @Volatile var pitchDegrees: Float = 8f
    @Volatile var distance: Float = 3.4f
    @Volatile private var surfaceAspect: Float = 1f

    private val parts = MomoMesh.momoParts()

    private var program = 0
    private var positionHandle = 0
    private var normalHandle = 0
    private var mvpHandle = 0
    private var normalMatrixHandle = 0
    private var colorHandle = 0
    private var lightHandle = 0

    private var positionBuffer: FloatBuffer? = null
    private var normalBuffer: FloatBuffer? = null
    private var indexBuffer: ShortBuffer? = null
    private var bufferVertexCount = 0
    private var bufferIndexCount = 0

    private var frameCount = 0
    private var frameWindowStart = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.87f, 0.94f, 0.98f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)

        val vertexShader = compile(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fragmentShader = compile(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }

        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        normalHandle = GLES20.glGetAttribLocation(program, "aNormal")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        normalMatrixHandle = GLES20.glGetUniformLocation(program, "uNormalMatrix")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        lightHandle = GLES20.glGetUniformLocation(program, "uLightDir")

        // All parts share one sphere mesh; buffers are uploaded once.
        val first = parts.first().mesh
        positionBuffer = floatBuffer(first.positions)
        normalBuffer = floatBuffer(first.normals)
        indexBuffer = shortBuffer(first.indices)
        bufferVertexCount = first.positions.size / 3
        bufferIndexCount = first.indices.size
        frameWindowStart = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        surfaceAspect = if (width > 0 && height > 0) width.toFloat() / height.toFloat() else 1f
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        GLES20.glUniform3f(lightHandle, 0.4f, 0.7f, 0.6f)

        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glEnableVertexAttribArray(normalHandle)
        positionBuffer?.let { GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, it) }
        normalBuffer?.let { GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT, false, 0, it) }

        val aspect = surfaceAspect
        val projection = Momo3DMath.perspective(45f, aspect, 0.5f, 12f)
        val view = Momo3DMath.translate(0f, -0.1f, -distance)
        val viewRotation = Momo3DMath.multiply(Momo3DMath.rotateY(yawDegrees), Momo3DMath.rotateX(pitchDegrees))

        for (part in parts) {
            val model = Momo3DMath.multiply(
                Momo3DMath.multiply(
                    Momo3DMath.translate(part.offsetX, part.offsetY, part.offsetZ),
                    viewRotation,
                ),
                Momo3DMath.scale(part.scaleX, part.scaleY, part.scaleZ),
            )
            val mvp = Momo3DMath.multiply(projection, Momo3DMath.multiply(view, model))
            GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
            GLES20.glUniformMatrix3fv(
                normalMatrixHandle, 1, false,
                Momo3DMath.normalMatrix(yawDegrees, pitchDegrees, part.scaleX, part.scaleY, part.scaleZ), 0,
            )
            GLES20.glUniform3f(colorHandle, part.colorR, part.colorG, part.colorB)
            indexBuffer?.let {
                GLES20.glDrawElements(GLES20.GL_TRIANGLES, bufferIndexCount, GLES20.GL_UNSIGNED_SHORT, it)
            }
        }

        GLES20.glDisableVertexAttribArray(positionHandle)
        GLES20.glDisableVertexAttribArray(normalHandle)

        measureFps()
    }

    /** Real frame-rate counter over a ~1 second window — reported, never invented. */
    private fun measureFps() {
        frameCount++
        val now = System.nanoTime()
        val elapsed = (now - frameWindowStart) / 1_000_000_000.0
        if (elapsed >= 1.0) {
            onFps((frameCount / elapsed).toInt())
            frameCount = 0
            frameWindowStart = now
        }
    }

    private fun floatBuffer(values: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(values.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(values); position(0) }

    private fun shortBuffer(values: ShortArray): ShortBuffer =
        ByteBuffer.allocateDirect(values.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply { put(values); position(0) }

    private fun compile(type: Int, source: String): Int =
        GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
        }

    private companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat3 uNormalMatrix;
            attribute vec4 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            void main() {
                vNormal = normalize(uNormalMatrix * aNormal);
                gl_Position = uMvp * aPosition;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uColor;
            uniform vec3 uLightDir;
            varying vec3 vNormal;
            void main() {
                vec3 light = normalize(uLightDir);
                float diffuse = max(dot(normalize(vNormal), light), 0.0);
                float ambient = 0.42;
                float rim = 0.08 * pow(1.0 - abs(dot(normalize(vNormal), vec3(0.0, 0.0, 1.0))), 2.0);
                gl_FragColor = vec4(uColor * (ambient + diffuse * 0.75) + rim, 1.0);
            }
        """
    }
}
