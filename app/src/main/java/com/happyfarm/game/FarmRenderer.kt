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
    private var cropCount = 3
    private var pulse = 0f
    private var time = 0f
    private var aspect = 1f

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
        val vs = compile(GLES20.GL_VERTEX_SHADER, vertexShader)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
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
        pulse = (sin(time * 2f) * 0.5f + 0.5f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)
        drawBox(0f, -0.55f, 0f, 12f, 0.35f, 10f, 0.28f, 0.62f, 0.27f)
        // Farm paths
        drawBox(0f, -0.34f, 1.1f, 1.2f, 0.08f, 8.5f, 0.72f, 0.58f, 0.39f)
        drawBox(-1.7f, -0.32f, -1.7f, 4.2f, 0.08f, 0.22f, 0.78f, 0.65f, 0.46f)
        // Main farmhouse and roof
        drawBox(-3.3f, 0.15f, -2.6f, 2.0f, 1.5f, 1.8f, 0.96f, 0.79f, 0.55f)
        drawRoof(-3.3f, 1.05f, -2.6f, 2.3f, 1.1f, 2.1f, 0.77f, 0.27f, 0.22f)
        drawBox(-3.3f, -0.2f, -1.66f, 0.55f, 0.9f, 0.08f, 0.35f, 0.22f, 0.14f)
        drawBox(-3.78f, 0.45f, -1.66f, 0.42f, 0.38f, 0.07f, 0.56f, 0.82f, 0.91f)
        // Barn
        drawBox(3.0f, 0.1f, -2.4f, 2.0f, 1.4f, 1.8f, 0.79f, 0.28f, 0.23f)
        drawRoof(3f, 0.98f, -2.4f, 2.3f, 0.9f, 2.1f, 0.51f, 0.16f, 0.16f)
        drawBox(3f, -0.15f, -1.45f, 0.9f, 0.9f, 0.08f, 0.35f, 0.19f, 0.14f)
        // Crop beds
        for (i in 0 until 3) {
            val x = -2.0f + i * 1.8f
            drawBox(x, -0.28f, 2.5f, 1.35f, 0.14f, 1.6f, 0.38f, 0.24f, 0.15f)
            for (row in 0 until 3) for (col in 0 until 4) {
                val px = x - 0.45f + col * 0.3f
                val pz = 1.95f + row * 0.42f
                val h = if (i < cropCount) 0.32f + pulse * 0.035f else 0.06f
                drawPlant(px, -0.16f, pz, h)
            }
        }
        // Trees around the farm
        tree(-5f, -0.1f, -3.4f)
        tree(5f, -0.1f, -3.5f)
        tree(-5.1f, -0.1f, 3.4f)
        tree(5.1f, -0.1f, 3.5f)
        // Decorative fence
        for (i in -4..4) {
            drawBox(i * 1.15f, -0.13f, 4.7f, 0.12f, 0.35f, 0.12f, 0.82f, 0.61f, 0.35f)
        }
        // Tiny chicken wandering near barn
        val cx = 3.6f + sin(time * 0.8f) * 0.35f
        drawBox(cx, 0.05f, 0.1f, 0.28f, 0.28f, 0.3f, 0.96f, 0.92f, 0.79f)
        drawBox(cx + 0.12f, 0.13f, 0.23f, 0.08f, 0.08f, 0.04f, 0.12f, 0.12f, 0.1f)
        drawBox(cx + 0.2f, 0.04f, 0.12f, 0.1f, 0.06f, 0.1f, 0.96f, 0.52f, 0.18f)
    }

    fun plant() { cropCount = (cropCount + 1).coerceAtMost(3) }
    fun harvest() { cropCount = (cropCount - 1).coerceAtLeast(0) }
    fun tap(x: Float, y: Float) { if (x in 0.2f..0.8f && y in 0.2f..0.85f) pulse = 1f }

    private fun tree(x: Float, y: Float, z: Float) {
        drawBox(x, y + 0.55f, z, 0.22f, 1.1f, 0.22f, 0.42f, 0.25f, 0.13f)
        drawBox(x, y + 1.45f, z, 0.9f, 1.05f, 0.9f, 0.18f, 0.55f, 0.25f)
        drawBox(x - 0.25f, y + 1.7f, z + 0.1f, 0.58f, 0.62f, 0.58f, 0.25f, 0.68f, 0.3f)
    }

    private fun drawPlant(x: Float, y: Float, z: Float, h: Float) {
        drawBox(x, y + h * 0.5f, z, 0.055f, h, 0.055f, 0.25f, 0.58f, 0.18f)
        drawBox(x - 0.09f, y + h * 0.45f, z, 0.16f, 0.055f, 0.07f, 0.38f, 0.72f, 0.22f)
        drawBox(x + 0.08f, y + h * 0.7f, z, 0.16f, 0.055f, 0.07f, 0.48f, 0.8f, 0.25f)
    }

    private fun drawRoof(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        drawBox(x, y, z, sx, 0.16f, sz, r, g, b)
        drawBox(x, y + sy * 0.35f, z, sx * 0.7f, 0.16f, sz, r * 0.92f, g * 0.92f, b * 0.92f)
    }

    private fun drawBox(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        val x0 = -sx / 2; val x1 = sx / 2
        val y0 = -sy / 2; val y1 = sy / 2
        val z0 = -sz / 2; val z1 = sz / 2
        val verts = floatArrayOf(
            x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y0,z1, x1,y1,z1, x0,y1,z1,
            x1,y0,z0, x0,y0,z0, x0,y1,z0, x1,y0,z0, x0,y1,z0, x1,y1,z0,
            x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y0,z0, x0,y1,z1, x0,y1,z0,
            x1,y0,z1, x1,y0,z0, x1,y1,z0, x1,y0,z1, x1,y1,z0, x1,y1,z1,
            x0,y1,z1, x1,y1,z1, x1,y1,z0, x0,y1,z1, x1,y1,z0, x0,y1,z0,
            x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z0, x1,y0,z1, x0,y0,z1
        )
        drawMesh(verts, floatArrayOf(r,g,b,1f), x,y,z)
    }

    private fun drawMesh(vertices: FloatArray, color: FloatArray, x: Float, y: Float, z: Float) {
        val buffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buffer.put(vertices).position(0)
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, y, z)
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uMVP"), 1, false, mvp, 0)
        GLES20.glUniform4fv(colorHandle, 1, color, 0)
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 12, buffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertices.size / 3)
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
