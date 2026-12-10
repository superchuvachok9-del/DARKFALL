package com.happyfarm.game

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class FarmRenderer : GLSurfaceView.Renderer {
    private data class Mesh(val vertices: FloatBuffer, val count: Int)
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val vp = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private var program = 0
    private var posHandle = 0
    private var normalHandle = 0
    private var colorHandle = 0
    private var mvpHandle = 0
    private var modelHandle = 0
    private var cube: Mesh? = null
    private var sphere: Mesh? = null
    private var time = 0f
    @Volatile private var planted = 3
    @Volatile private var ready = 0
    @Volatile private var animalCount = 1

    private val vertexShader = """
        uniform mat4 uMVP;
        uniform mat4 uModel;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying float vLight;
        void main() {
            vec3 n = normalize(mat3(uModel) * aNormal);
            vec3 lightDir = normalize(vec3(-0.45, 0.85, 0.55));
            vLight = 0.62 + 0.38 * max(dot(n, lightDir), 0.0);
            gl_Position = uMVP * vec4(aPosition, 1.0);
        }
    """
    private val fragmentShader = """
        precision mediump float;
        uniform vec4 uColor;
        varying float vLight;
        void main() { gl_FragColor = vec4(uColor.rgb * vLight, uColor.a); }
    """

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.62f, 0.82f, 0.94f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        val vs = compile(GLES20.GL_VERTEX_SHADER, vertexShader)
        val fs = compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { GLES20.glGetProgramInfoLog(program) }
        posHandle = GLES20.glGetAttribLocation(program, "aPosition")
        normalHandle = GLES20.glGetAttribLocation(program, "aNormal")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMVP")
        modelHandle = GLES20.glGetUniformLocation(program, "uModel")
        cube = makeCube()
        sphere = makeSphere(12, 16)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val h = 6.5f
        val aspect = width.toFloat() / height.coerceAtLeast(1)
        Matrix.orthoM(projection, 0, -h * aspect, h * aspect, -h, h, 1f, 50f)
        Matrix.setLookAtM(view, 0, 10f, 12f, 14f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
    }

    fun setFarmState(plantedPlots: Int, readyPlots: Int, animals: Int) {
        planted = plantedPlots.coerceIn(0, 6)
        ready = readyPlots.coerceIn(0, planted)
        animalCount = animals.coerceIn(1, 3)
    }
    fun plant() { planted = (planted + 1).coerceAtMost(6) }
    fun harvest() { planted = (planted - 1).coerceAtLeast(0); ready = (ready - 1).coerceAtLeast(0) }
    fun tap(x: Float, y: Float) { if (x in 0.2f..0.8f && y in 0.2f..0.85f) ready = (ready + 1).coerceAtMost(planted) }

    override fun onDrawFrame(gl: GL10?) {
        time += 0.016f
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Island with layered soil and a soft green top.
        box(0f,-0.65f,0f,13.2f,0.42f,11.3f,0.43f,0.27f,0.16f)
        box(0f,-0.38f,0f,13.0f,0.24f,11.1f,0.38f,0.68f,0.30f)
        box(0f,-0.24f,0f,12.7f,0.10f,10.8f,0.48f,0.77f,0.35f)

        // Main gravel path and little stepping stones.
        box(0f,-0.16f,0.6f,1.05f,0.055f,9.3f,0.78f,0.66f,0.48f)
        box(-0.65f,-0.15f,-2.5f,5.3f,0.05f,0.75f,0.78f,0.66f,0.48f)
        for (i in 0..5) box(-0.18f,-0.11f,-1.7f+i*0.68f,0.16f,0.035f,0.18f,0.88f,0.78f,0.62f)

        // Cozy farmhouse, porch, windows and a four-slope roof.
        box(-3.55f,0.35f,-2.9f,2.25f,1.55f,1.95f,0.98f,0.78f,0.54f)
        box(-3.55f,-0.22f,-1.86f,2.65f,0.12f,0.82f,0.69f,0.48f,0.29f)
        box(-3.55f,1.18f,-2.9f,2.55f,0.18f,2.25f,0.72f,0.22f,0.18f)
        roofSlope(-3.55f,1.65f,-2.9f,2.55f,1.0f,0.16f,-28f,0.68f,0.18f,0.15f)
        roofSlope(-3.55f,1.65f,-2.9f,2.55f,1.0f,0.16f,28f,0.68f,0.18f,0.15f)
        roofSlope(-3.55f,1.65f,-2.9f,2.25f,1.0f,0.16f,28f,0.61f,0.15f,0.13f, true)
        box(-3.55f,0.08f,-1.89f,0.55f,0.92f,0.09f,0.35f,0.21f,0.13f)
        box(-4.22f,0.72f,-1.88f,0.46f,0.48f,0.08f,0.42f,0.78f,0.91f)
        box(-2.87f,0.72f,-1.88f,0.46f,0.48f,0.08f,0.42f,0.78f,0.91f)
        box(-4.22f,0.72f,-1.82f,0.05f,0.52f,0.05f,0.95f,0.91f,0.75f)
        box(-2.87f,0.72f,-1.82f,0.05f,0.52f,0.05f,0.95f,0.91f,0.75f)

        // Barn and grain silo.
        box(3.35f,0.25f,-2.8f,2.25f,1.45f,2.0f,0.78f,0.25f,0.22f)
        box(3.35f,1.12f,-2.8f,2.55f,0.18f,2.3f,0.42f,0.12f,0.13f)
        roofSlope(3.35f,1.55f,-2.8f,2.55f,0.92f,0.18f,-28f,0.42f,0.12f,0.13f)
        roofSlope(3.35f,1.55f,-2.8f,2.55f,0.92f,0.18f,28f,0.42f,0.12f,0.13f)
        box(3.35f,-0.02f,-1.76f,0.82f,0.95f,0.08f,0.31f,0.16f,0.12f)
        sphereShape(4.85f,0.45f,-3.0f,0.48f,1.35f,0.48f,0.83f,0.76f,0.57f)
        box(4.85f,1.16f,-3.0f,0.56f,0.16f,0.56f,0.67f,0.59f,0.47f)

        // Six actual-looking crop beds; growth stage follows farm state.
        for (i in 0 until 6) {
            val x = -2.35f + (i % 3) * 1.85f
            val z = 2.15f + (i / 3) * 1.9f
            box(x,-0.12f,z,1.48f,0.14f,1.38f,0.29f,0.16f,0.10f)
            box(x,-0.035f,z,1.34f,0.035f,1.24f,0.37f,0.22f,0.13f)
            val growing = i < planted
            val height = if (!growing) 0.05f else if (i < ready) 0.64f else 0.25f + (sin(time*2f+i)*0.03f)
            for (row in 0..2) for (col in 0..3) {
                val px=x-0.48f+col*0.32f
                val pz=z-0.42f+row*0.42f
                if (growing) {
                    box(px,-0.01f+height*0.38f,pz,0.075f,height*0.76f,0.075f,0.25f,0.53f,0.16f)
                    sphereShape(px-0.09f,height*0.44f,pz,0.15f,0.055f,0.07f,if(i<ready)0.91f else 0.43f,if(i<ready)0.75f else 0.72f,0.24f)
                    sphereShape(px+0.08f,height*0.64f,pz,0.15f,0.055f,0.07f,0.31f,0.69f,0.22f)
                    if (i < ready) sphereShape(px, height+0.03f,pz,0.12f,0.13f,0.12f,0.96f,0.78f,0.25f)
                }
            }
        }

        // Pond, reeds and stepping bridge.
        sphereShape(-4.75f,-0.08f,1.65f,1.15f,0.10f,0.82f,0.24f,0.68f,0.82f)
        sphereShape(-4.75f,-0.02f,1.65f,0.88f,0.035f,0.58f,0.43f,0.82f,0.91f)
        for(i in 0..3) box(-4.95f+i*0.22f,0.16f,2.25f,0.04f,0.42f,0.04f,0.25f,0.55f,0.21f)

        // Rounded trees, bushes, flowers and fence.
        tree(-5.1f,-0.1f,-3.8f)
        tree(5.25f,-0.1f,-3.75f)
        tree(-5.3f,-0.1f,3.8f)
        tree(5.25f,-0.1f,3.85f)
        for(i in 0..6) {
            val x=-4.5f+i*1.5f
            sphereShape(x,-0.02f,4.85f,0.18f,0.25f,0.18f,0.76f,0.52f,0.29f)
            if(i<6) box(x+0.75f,0.08f,4.85f,1.5f,0.07f,0.07f,0.76f,0.52f,0.29f)
        }
        for(i in 0..8) {
            val x=-4.4f+i*1.1f
            sphereShape(x,-0.02f,0.45f+(i%2)*0.35f,0.08f,0.10f,0.08f,0.98f,0.73f,0.29f)
        }

        // Chicken coop and animated chickens.
        box(3.9f,-0.02f,1.65f,1.5f,0.72f,1.25f,0.88f,0.78f,0.59f)
        box(3.9f,0.37f,1.65f,1.65f,0.12f,1.4f,0.68f,0.25f,0.18f)
        box(3.9f,-0.13f,1.02f,0.52f,0.43f,0.08f,0.35f,0.2f,0.14f)
        for(i in 0 until animalCount) {
            val cx=2.8f+i*0.56f+sin(time*0.9f+i)*0.12f
            val bob=sin(time*3f+i)*0.035f
            sphereShape(cx,0.10f+bob,2.55f,0.25f,0.22f,0.30f,0.97f,0.93f,0.80f)
            sphereShape(cx+0.13f,0.23f+bob,2.34f,0.15f,0.15f,0.16f,0.98f,0.94f,0.82f)
            sphereShape(cx+0.18f,0.24f+bob,2.20f,0.045f,0.045f,0.035f,0.08f,0.08f,0.07f)
            sphereShape(cx+0.25f,0.17f+bob,2.30f,0.07f,0.045f,0.05f,0.96f,0.48f,0.15f)
            box(cx-0.07f,-0.04f,2.54f,0.035f,0.16f,0.04f,0.92f,0.57f,0.18f)
        }
    }

    private fun tree(x:Float,y:Float,z:Float) {
        box(x,y+0.48f,z,0.25f,0.95f,0.25f,0.43f,0.25f,0.12f)
        sphereShape(x,y+1.35f,z,0.72f,0.88f,0.72f,0.17f,0.52f,0.22f)
        sphereShape(x-0.34f,y+1.52f,z+0.12f,0.48f,0.55f,0.48f,0.25f,0.65f,0.27f)
        sphereShape(x+0.32f,y+1.28f,z-0.1f,0.45f,0.52f,0.45f,0.13f,0.46f,0.18f)
    }
    private fun roofSlope(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,angle:Float,r:Float,g:Float,b:Float,other:Boolean=false) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.rotateM(model,0,if(other) -angle else angle,0f,0f,1f)
        Matrix.scaleM(model,0,sx,sy,sz)
        draw(cube ?: return,model,r,g,b)
    }
    private fun box(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.scaleM(model,0,sx,sy,sz)
        draw(cube ?: return,model,r,g,b)
    }
    private fun sphereShape(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.scaleM(model,0,sx,sy,sz)
        draw(sphere ?: return,model,r,g,b)
    }
    private fun draw(mesh:Mesh,m:FloatArray,r:Float,g:Float,b:Float) {
        Matrix.multiplyMM(mvp,0,vp,0,m,0)
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0)
        GLES20.glUniformMatrix4fv(modelHandle,1,false,m,0)
        GLES20.glUniform4f(colorHandle,r,g,b,1f)
        mesh.vertices.position(0)
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,24,mesh.vertices)
        mesh.vertices.position(3)
        GLES20.glEnableVertexAttribArray(normalHandle)
        GLES20.glVertexAttribPointer(normalHandle,3,GLES20.GL_FLOAT,false,24,mesh.vertices)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,mesh.count)
        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(normalHandle)
    }
    private fun makeCube():Mesh {
        val p=floatArrayOf(
            -1f,-1f,1f, 1f,-1f,1f, 1f,1f,1f, -1f,-1f,1f, 1f,1f,1f, -1f,1f,1f,
            1f,-1f,-1f, -1f,-1f,-1f, -1f,1f,-1f, 1f,-1f,-1f, -1f,1f,-1f, 1f,1f,-1f,
            -1f,-1f,-1f, -1f,-1f,1f, -1f,1f,1f, -1f,-1f,-1f, -1f,1f,1f, -1f,1f,-1f,
            1f,-1f,1f, 1f,-1f,-1f, 1f,1f,-1f, 1f,-1f,1f, 1f,1f,-1f, 1f,1f,1f,
            -1f,1f,1f, 1f,1f,1f, 1f,1f,-1f, -1f,1f,1f, 1f,1f,-1f, -1f,1f,-1f,
            -1f,-1f,-1f, 1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,-1f, 1f,-1f,1f, -1f,-1f,1f
        )
        val n=floatArrayOf(0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,
            0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,
            -1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,
            1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,
            0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,0f,1f,0f,
            0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f)
        for (i in p.indices) p[i] *= 0.5f
        return mesh(p,n)
    }
    private fun makeSphere(rings:Int,sectors:Int):Mesh {
        val out=ArrayList<Float>()
        for(i in 0 until rings) {
            val a0=PI*i/rings; val a1=PI*(i+1)/rings
            for(j in 0 until sectors) {
                val b0=2*PI*j/sectors; val b1=2*PI*(j+1)/sectors
                val pts=listOf(point(a0,b0),point(a1,b0),point(a1,b1),point(a0,b0),point(a1,b1),point(a0,b1))
                pts.forEach { p -> out.add(p[0]);out.add(p[1]);out.add(p[2]);out.add(p[0]);out.add(p[1]);out.add(p[2]) }
            }
        }
        val a=out.toFloatArray()
        return mesh(a,a)
    }
    private fun point(a:Double,b:Double)=floatArrayOf((sin(a)*cos(b)).toFloat(),cos(a).toFloat(),(sin(a)*sin(b)).toFloat())
    private fun mesh(p:FloatArray,n:FloatArray):Mesh {
        val inter=FloatArray(p.size/3*6)
        for(i in p.indices step 3) {
            val j=(i/3)*6
            inter[j]=p[i];inter[j+1]=p[i+1];inter[j+2]=p[i+2]
            inter[j+3]=n[i];inter[j+4]=n[i+1];inter[j+5]=n[i+2]
        }
        val buf=ByteBuffer.allocateDirect(inter.size*4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buf.put(inter).position(0)
        return Mesh(buf,p.size/3)
    }
    private fun compile(type:Int,source:String):Int {
        val shader=GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader,source);GLES20.glCompileShader(shader)
        val status=IntArray(1);GLES20.glGetShaderiv(shader,GLES20.GL_COMPILE_STATUS,status,0)
        check(status[0]==GLES20.GL_TRUE){GLES20.glGetShaderInfoLog(shader)}
        return shader
    }
}
