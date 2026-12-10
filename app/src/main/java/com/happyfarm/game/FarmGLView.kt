package com.happyfarm.game

import android.content.Context
import android.opengl.GLSurfaceView

class FarmGLView(context: Context) : GLSurfaceView(context) {
    private val farmRenderer = FarmRenderer()

    init {
        setEGLContextClientVersion(2)
        setRenderer(farmRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
        setOnTouchListener { _, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP) {
                farmRenderer.tap(event.x / width.coerceAtLeast(1), event.y / height.coerceAtLeast(1))
            }
            true
        }
    }

    fun plantCrop() = farmRenderer.plant()
    fun harvestPulse() = farmRenderer.harvest()
}
