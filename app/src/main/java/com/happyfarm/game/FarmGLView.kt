package com.happyfarm.game

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent

class FarmGLView(context: Context) : GLSurfaceView(context) {
    private val farmRenderer = FarmRenderer()
    init {
        setEGLContextClientVersion(2)
        setRenderer(farmRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val nx = event.x / width.coerceAtLeast(1)
                val ny = event.y / height.coerceAtLeast(1)
                queueEvent { farmRenderer.tap(nx, ny) }
            }
            true
        }
    }
    fun plantCrop() = queueEvent { farmRenderer.plant() }
    fun harvestPulse() = queueEvent { farmRenderer.harvest() }
    fun setFarmState(planted: Int, ready: Int, animals: Int) =
        queueEvent { farmRenderer.setFarmState(planted, ready, animals) }
}
