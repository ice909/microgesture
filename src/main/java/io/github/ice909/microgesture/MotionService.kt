package io.github.ice909.microgesture

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.hardware.*
import android.os.PowerManager
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.abs

val axisNames = listOf("短边 · X", "长边 · Y", "屏幕法线 · Z")
val actionNames = listOf("关闭", "返回", "主屏幕", "最近任务", "通知栏", "快捷设置")
fun Context.config() = getSharedPreferences("gestures", Context.MODE_PRIVATE)
fun SharedPreferences.action(axis: Int, count: Int) =
    getInt("action_${axis}_$count", if (count == 2) 0 else listOf(4,1,3)[axis])

class MotionService : AccessibilityService(), SensorEventListener, SharedPreferences.OnSharedPreferenceChangeListener {
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    private val prefs by lazy { config() }
    private var detector = Detector()
    private val thresholds = FloatArray(3)
    private val doubles = BooleanArray(3)
    override fun onServiceConnected() {
        prefs.registerOnSharedPreferenceChangeListener(this)
        reload()
        sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }
    private fun reload() {
        detector = Detector()
        for (axis in 0..2) {
            doubles[axis] = prefs.action(axis, 2) != 0
            thresholds[axis] = (0.9 + prefs.getInt("level_$axis", 10) / 30.0 * 5).toFloat()
        }
    }
    override fun onSharedPreferenceChanged(p: SharedPreferences?, key: String?) = reload()
    override fun onSensorChanged(event: SensorEvent) {
        if (!getSystemService(PowerManager::class.java).isInteractive ||
            getSystemService(KeyguardManager::class.java).isKeyguardLocked) return
        var x = event.values[0]
        var y = event.values[1]
        val rotation = getSystemService(WindowManager::class.java).defaultDisplay.rotation
        val metrics = resources.displayMetrics
        val landscape = metrics.widthPixels > metrics.heightPixels
        if (landscape) {
            when (prefs.getInt("landscape", 0)) {
                0 -> { x = 0f; y = 0f }
                2 -> {
                    val oldX = x
                    if (rotation == 1) { x = -y; y = oldX }
                    if (rotation == 3) { x = y; y = -oldX }
                }
            }
        } else if (rotation == 2) { x = -x; y = -y }
        val z = if (landscape && prefs.getInt("landscape", 0) == 0) 0f else event.values[2]
        val twist = detector.sample(System.currentTimeMillis(), x, y, z, thresholds, doubles) ?: return
        val axis = abs(twist.direction) - 1
        val dir = prefs.getInt("dir_${axis}_${twist.count}", 0)
        if (dir != 0 && dir * twist.direction < 0) return
        val action = prefs.action(axis, twist.count)
        if (action in 1..5) performGlobalAction(action)
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() {
        sensors.unregisterListener(this)
        prefs.unregisterOnSharedPreferenceChangeListener(this)
        super.onDestroy()
    }
}
