package com.happyfarm.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class FarmRenderer : GLSurfaceView.Renderer {
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val vp = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0
    private var positionHandle = 0
    private var colorHandle = 0
    private var mvpHandle = 0
    private var cubeBuffer: FloatBuffer? = null
    @Volatile private var pulse = 0f
    private var time = 0f
    private var aspect = 1f

    private val cubeVertices = floatArrayOf(
        -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f,
        0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,
        -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,
        0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,
        -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
        -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
    )

    private val vertexShader = """
        uniform mat4 uMVP;
        attribute vec3 aPosition;
        void main() { gl_Position = uMVP * vec4(aPosition, 1.0); }
    """
    private val fragmentShader = """
        precision mediump float;
        uniform vec4 uColor;
        void main() { gl_FragColor = uColor; }
    """

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.56f, 0.78f, 0.91f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        val vs = compile(GLES20.GL_VERTEX_SHADER, vertexShader)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { GLES20.glGetProgramInfoLog(program) }
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMVP")
        cubeBuffer = ByteBuffer.allocateDirect(cubeVertices.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply { put(cubeVertices); position(0) }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspect = width.toFloat() / height.coerceAtLeast(1)
        val halfH = 5.2f
        Matrix.orthoM(projection, 0, -halfH * aspect, halfH * aspect, -halfH, halfH, 1f, 40f)
        Matrix.setLookAtM(view, 0, 8f, 10f, 12f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
    }

    override fun onDrawFrame(gl: GL10?) {
        time += 0.016f
        val bob = sin(time * 2f) * 0.025f
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Floating island and soft layered ground.
        drawBox(0f, -0.55f, 0f, 12f, 0.35f, 10f, 0.27f, 0.59f, 0.25f)
        drawBox(0f, -0.76f, 0f, 11.6f, 0.12f, 9.6f, 0.48f, 0.31f, 0.19f)
        drawBox(0f, -0.34f, 1.1f, 1.2f, 0.08f, 8.5f, 0.72f, 0.58f, 0.39f)
        drawBox(-1.7f, -0.32f, -1.7f, 4.2f, 0.08f, 0.22f, 0.78f, 0.65f, 0.46f)
        drawBox(1.7f, -0.32f, -1.7f, 2.4f, 0.08f, 0.22f, 0.78f, 0.65f, 0.46f)

        // Farmhouse with windows, door, porch and roof trim.
        drawBox(-3.3f, 0.15f, -2.6f, 2.0f, 1.5f, 1.8f, 0.96f, 0.79f, 0.55f)
        drawRoof(-3.3f, 1.05f, -2.6f, 2.3f, 1.1f, 2.1f, 0.77f, 0.27f, 0.22f)
        drawBox(-3.3f, -0.2f, -1.66f, 0.55f, 0.9f, 0.08f, 0.35f, 0.22f, 0.14f)
        drawBox(-3.78f, 0.45f, -1.66f, 0.42f, 0.38f, 0.07f, 0.56f, 0.82f, 0.91f)
        drawBox(-2.82f, 0.45f, -1.66f, 0.42f, 0.38f, 0.07f, 0.56f, 0.82f, 0.91f)
        drawBox(-3.3f, -0.48f, -1.35f, 1.2f, 0.08f, 0.55f, 0.73f, 0.51f, 0.32f)

        // Barn and silo.
        drawBox(3.0f, 0.1f, -2.4f, 2.0f, 1.4f, 1.8f, 0.79f, 0.28f, 0.23f)
        drawRoof(3f, 0.98f, -2.4f, 2.3f, 0.9f, 2.1f, 0.51f, 0.16f, 0.16f)
        drawBox(3f, -0.15f, -1.45f, 0.9f, 0.9f, 0.08f, 0.35f, 0.19f, 0.14f)
        drawBox(4.35f, 0.15f, -2.5f, 0.62f, 1.6f, 0.62f, 0.82f, 0.72f, 0.55f)
        drawBox(4.35f, 1.0f, -2.5f, 0.72f, 0.18f, 0.72f, 0.65f, 0.57f, 0.43f)

        // Three cultivated beds, with rows and crop leaves.
        for (i in 0 until 3) {
            val x = -2.0f + i * 1.8f
            drawBox(x, -0.28f, 2.5f, 1.35f, 0.14f, 1.6f, 0.35f, 0.20f, 0.13f)
            for (row in 0 until 3) {
                val z = 1.98f + row * 0.42f
                drawBox(x, -0.18f, z, 1.12f, 0.035f, 0.035f, 0.23f, 0.13f, 0.09f)
                for (col in 0 until 4) {
                    val px = x - 0.45f + col * 0.3f
                    val h = 0.22f + (sin(time * 2f + px + z) * 0.5f + 0.5f) * 0.08f
                    drawPlant(px, -0.16f, z, h)
                }
            }
        }

        // Trees, bushes, flower patches and fence.
        tree(-5f, -0.1f, -3.4f)
        tree(5f, -0.1f, -3.5f)
        tree(-5.1f, -0.1f, 3.4f)
        tree(5.1f, -0.1f, 3.5f)
        bush(-4.2f, -0.15f, 1.8f)
        bush(4.2f, -0.15f, 1.8f)
        for (i in -4..4) {
            drawBox(i * 1.15f, -0.13f, 4.7f, 0.12f, 0.35f, 0.12f, 0.82f, 0.61f, 0.35f)
            if (i < 4) drawBox(i * 1.15f + 0.57f, 0.02f, 4.7f, 1.15f, 0.08f, 0.08f, 0.82f, 0.61f, 0.35f)
        }
        for (i in 0..5) {
            val fx = -4.4f + i * 1.65f
            drawBox(fx, -0.08f, 0.65f + (i % 2) * 0.35f, 0.09f, 0.22f, 0.09f, 0.96f, 0.78f, 0.25f)
        }

        // Little chicken with a gentle idle bob.
        val cx = 3.6f + sin(time * 0.8f) * 0.35f
        drawBox(cx, 0.05f + bob, 0.1f, 0.28f, 0.28f, 0.3f, 0.96f, 0.92f, 0.79f)
        drawBox(cx + 0.12f, 0.13f + bob, 0.23f, 0.08f, 0.08f, 0.04f, 0.12f, 0.12f, 0.1f)
        drawBox(cx + 0.2f, 0.04f + bob, 0.12f, 0.1f, 0.06f, 0.1f, 0.96f, 0.52f, 0.18f)
        drawBox(cx - 0.03f, -0.11f, 0.02f, 0.05f, 0.16f, 0.05f, 0.92f, 0.58f, 0.19f)
        drawBox(cx + 0.08f, -0.11f, 0.02f, 0.05f, 0.16f, 0.05f, 0.92f, 0.58f, 0.19f)
    }

    fun plant() { pulse = 1f }
    fun harvest() { pulse = 1f }
    fun tap(x: Float, y: Float) { if (x in 0.2f..0.8f && y in 0.2f..0.85f) pulse = 1f }

    private fun tree(x: Float, y: Float, z: Float) {
        drawBox(x, y + 0.55f, z, 0.22f, 1.1f, 0.22f, 0.42f, 0.25f, 0.13f)
        drawBox(x, y + 1.45f, z, 0.9f, 1.05f, 0.9f, 0.18f, 0.55f, 0.25f)
        drawBox(x - 0.25f, y + 1.7f, z + 0.1f, 0.58f, 0.62f, 0.58f, 0.25f, 0.68f, 0.3f)
        drawBox(x + 0.27f, y + 1.35f, z - 0.08f, 0.5f, 0.55f, 0.5f, 0.15f, 0.48f, 0.21f)
    }

    private fun bush(x: Float, y: Float, z: Float) {
        drawBox(x, y + 0.22f, z, 0.55f, 0.42f, 0.48f, 0.17f, 0.48f, 0.2f)
        drawBox(x + 0.2f, y + 0.28f, z + 0.12f, 0.35f, 0.32f, 0.34f, 0.22f, 0.58f, 0.22f)
    }

    private fun drawPlant(x: Float, y: Float, z: Float, h: Float) {
        drawBox(x, y + h * 0.5f, z, 0.055f, h, 0.055f, 0.25f, 0.58f, 0.18f)
        drawBox(x - 0.09f, y + h * 0.45f, z, 0.16f, 0.055f, 0.07f, 0.38f, 0.72f, 0.22f)
        drawBox(x + 0.08f, y + h * 0.7f, z, 0.16f, 0.055f, 0.07f, 0.48f, 0.8f, 0.25f)
    }

    private fun drawRoof(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        drawBox(x, y, z, sx, 0.16f, sz, r, g, b)
        drawBox(x, y + sy * 0.35f, z, sx * 0.7f, 0.16f, sz, r * 0.92f, g * 0.92f, b * 0.92f)
        drawBox(x, y + sy * 0.35f, z + sz * 0.42f, sx * 0.7f, 0.12f, 0.12f, r * 0.82f, g * 0.82f, b * 0.82f)
    }

    private fun drawBox(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        val buffer = cubeBuffer ?: return
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.scaleM(model, 0, sx, sy, sz)
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0)
        GLES20.glUniform4f(colorHandle, r, g, b, 1f)
        GLES20.glEnableVertexAttribArray(positionHandle)
        buffer.position(0)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    private fun compile(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { GLES20.glGetShaderInfoLog(shader) }
        return shader
    }
}
