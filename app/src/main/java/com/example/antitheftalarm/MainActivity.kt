package com.example.antitheftalarm

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), SensorEventListener {

    lateinit var sensorManager: SensorManager
    var accelerometer: Sensor? = null

    lateinit var txtEstado: TextView
    lateinit var btnActivar: Button
    lateinit var btnDesactivar: Button

    var alarmaActiva = false

    var xInicial = 0f
    var yInicial = 0f
    var zInicial = 0f

    lateinit var mediaPlayer: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtEstado = findViewById(R.id.txtEstado)
        btnActivar = findViewById(R.id.btnActivar)
        btnDesactivar = findViewById(R.id.btnDesactivar)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        mediaPlayer = MediaPlayer.create(this, Settings.System.DEFAULT_ALARM_ALERT_URI)

        btnActivar.setOnClickListener {
            alarmaActiva = true
            xInicial = 0f
            yInicial = 0f
            zInicial = 0f
            txtEstado.text = "Alarma activada"
        }

        btnDesactivar.setOnClickListener {
            alarmaActiva = false
            txtEstado.text = "Alarma desactivada"

            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                mediaPlayer.seekTo(0)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {

        if (!alarmaActiva) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        if (xInicial == 0f && yInicial == 0f && zInicial == 0f) {
            xInicial = x
            yInicial = y
            zInicial = z
            return
        }

        val diferencia = kotlin.math.abs(x - xInicial) +
                kotlin.math.abs(y - yInicial) +
                kotlin.math.abs(z - zInicial)

        if (diferencia > 3) {
            if (!mediaPlayer.isPlaying) {
                mediaPlayer.start()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se usa
    }
}
