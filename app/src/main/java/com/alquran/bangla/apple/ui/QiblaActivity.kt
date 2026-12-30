package com.alquran.bangla.apple.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.databinding.ActivityQiblaBinding
import com.alquran.bangla.apple.utils.FontHelper
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Qibla

class QiblaActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityQiblaBinding
    private lateinit var sensorManager: SensorManager
    private var qiblaBearing = 277.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQiblaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FontHelper.applyBanglaFont(this, binding.root)

        val prefs = PrefsManager(this)
        qiblaBearing = Qibla(Coordinates(prefs.latitude, prefs.longitude)).direction
        binding.tvQiblaDegree.text = "${qiblaBearing.toInt()}°"
        binding.btnBack.setOnClickListener { finish() }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        super.onResume()
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION)
        sensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val azimuth = if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rot = FloatArray(9)
            val orient = FloatArray(3)
            SensorManager.getRotationMatrixFromVector(rot, event.values)
            SensorManager.getOrientation(rot, orient)
            ((Math.toDegrees(orient[0].toDouble()) + 360) % 360).toFloat()
        } else {
            event.values[0]
        }
        binding.ivCompassNeedle.rotation = (qiblaBearing.toFloat() - azimuth)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
