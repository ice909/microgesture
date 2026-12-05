package io.github.ice909.microgesture

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import java.util.Locale

internal data class Rates(val x: Float = 0f, val y: Float = 0f, val z: Float = 0f)

internal class GyroPreview(private val manager: SensorManager) : SensorEventListener {
    private val gyro = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    var available by mutableStateOf(false)
        private set
    var rates by mutableStateOf(Rates())
        private set
    fun start() {
        available = gyro?.let { manager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) } == true
    }
    fun stop() {
        manager.unregisterListener(this)
        rates = Rates()
    }
    override fun onSensorChanged(event: SensorEvent) {
        rates = Rates(event.values[0], event.values[1], event.values[2])
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
internal fun GyroCard(preview: GyroPreview) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("实时陀螺仪", style = MaterialTheme.typography.titleMedium)
            if (preview.available) {
                Text("角速度 · rad/s", style = MaterialTheme.typography.labelMedium)
                val rates = preview.rates
                AxisMeter("X", rates.x)
                AxisMeter("Y", rates.y)
                AxisMeter("Z", rates.z)
            } else Text("陀螺仪数据不可用")
        }
    }
}

@Composable
private fun AxisMeter(axis: String, speed: Float) {
    val fraction by animateFloatAsState((speed / 6f).coerceIn(-1f, 1f), tween(60), label = axis)
    val active = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outlineVariant
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(axis)
        Canvas(Modifier.weight(1f).height(20.dp)) {
            drawLine(guide, Offset(0f, center.y), Offset(size.width, center.y), 2.dp.toPx())
            drawLine(active, center, Offset(center.x * (1 + fraction), center.y), 6.dp.toPx(), StrokeCap.Round)
            drawLine(active, Offset(center.x, 2.dp.toPx()), Offset(center.x, size.height - 2.dp.toPx()))
        }
        Text(String.format(Locale.ROOT, "%+.2f", speed), modifier = Modifier.width(58.dp))
    }
}
