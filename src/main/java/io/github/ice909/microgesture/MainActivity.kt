package io.github.ice909.microgesture

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val preview by lazy { GyroPreview(getSystemService(SensorManager::class.java)) }
    private var enabled by mutableStateOf(false)
    override fun onResume() {
        super.onResume()
        preview.start()
        enabled = getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }
    }
    override fun onPause() {
        preview.stop()
        super.onPause()
    }
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge()
        val gyro = getSystemService(SensorManager::class.java).getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val prefs = config()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
                        GyroCard(preview)
                        FilledTonalButton(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
                            Text(if (gyro == null) "设备缺少陀螺仪" else if (enabled) "手势服务已开启 · 管理" else "开启无障碍手势服务")
                        }
                        Text("绕选定轴快速转动手机，再回到原位。", style = MaterialTheme.typography.bodyLarge)
                        axisNames.forEachIndexed { axis, title ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(title, style = MaterialTheme.typography.titleLarge)
                                    for (count in 1..2) {
                                        Row {
                                            Choice(if (count == 1) "单次" else "连续两次", actionNames, prefs.action(axis,count)) {
                                                prefs.edit().putInt("action_${axis}_$count",it).apply()
                                            }
                                            val key = "dir_${axis}_$count"
                                            Choice("起始方向", listOf("双向","正向","反向"), listOf(0,1,-1).indexOf(prefs.getInt(key,0))) {
                                                prefs.edit().putInt(key,listOf(0,1,-1)[it]).apply()
                                            }
                                        }
                                    }
                                    val key = "level_$axis"
                                    var level by remember { mutableIntStateOf(prefs.getInt(key,10)) }
                                    Text("触发阈值 $level · 越小越灵敏")
                                    Slider(value = level.toFloat(), onValueChange = { level = it.roundToInt() },
                                        onValueChangeFinished = { prefs.edit().putInt(key,level).apply() }, valueRange = 0f..40f, steps = 39)
                                }
                            }
                        }
                        Choice("横屏", listOf("停用","按机身轴","随屏幕旋转"), prefs.getInt("landscape",0)) {
                            prefs.edit().putInt("landscape",it).apply()
                        }
                        UpdateCard()
                    }
                }
            }
        }
    }
}
@Composable
private fun Choice(label: String, options: List<String>, initial: Int, save: (Int)->Unit) {
    var selected by remember { mutableIntStateOf(initial) }
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text("$label · ${options[selected]}") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { index, name ->
                DropdownMenuItem(text = { Text(name) }, onClick = { selected = index; save(index); open = false })
            }
        }
    }
}
