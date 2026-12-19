package com.redmagic.tester

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF08090B)
private val Panel = Color(0xFF15171B)
private val Red = Color(0xFFFF3038)
private val Muted = Color(0xFF9A9DA5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RedMagicApp() }
    }
}

@Composable
fun RedMagicApp() {
    val context = LocalContext.current
    var selected by remember { mutableStateOf("Главная") }
    var report by remember { mutableStateOf("Диагностика ещё не запускалась.") }
    val battery = remember { batteryInfo(context) }
    val sensorCount = remember { sensorCount(context) }
    val thermal = remember { thermalInfo(context) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Red,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("REDMAGIC", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("11 AIR  •  TESTER", color = Red, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Text("● ONLINE", color = Color(0xFF55D68B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Главная", "Вентилятор", "Система").forEach { tab ->
                    Box(Modifier.weight(1f).background(if (selected == tab) Red.copy(alpha = .18f) else Panel, RoundedCornerShape(10.dp))
                        .border(1.dp, if (selected == tab) Red else Color(0xFF292C32), RoundedCornerShape(10.dp))
                        .clickable { selected = tab }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(tab, color = if (selected == tab) Color.White else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            when (selected) {
                "Вентилятор" -> FanPanel(context)
                "Система" -> SystemPanel(battery, sensorCount, thermal)
                else -> {
                    Text("ЦЕНТР ДИАГНОСТИКИ", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(10.dp))
                    CardBox {
                        Text("ПОЛНАЯ ПРОВЕРКА", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("Базовая проверка доступных Android-компонентов", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            report = "Проверка выполнена.\n• Батарея: ${battery}\n• Датчики: найдено $sensorCount\n• Термосостояние Android: $thermal\n\nПроверка вентилятора требует штатного интерфейса REDMAGIC."
                        }, colors = ButtonDefaults.buttonColors(containerColor = Red), modifier = Modifier.fillMaxWidth()) {
                            Text("ЗАПУСТИТЬ ДИАГНОСТИКУ", fontWeight = FontWeight.Black)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoTile("АККУМУЛЯТОР", battery, Modifier.weight(1f))
                        InfoTile("ДАТЧИКИ", "$sensorCount найдено", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    InfoTile("ТЕПЛОВОЙ СТАТУС", thermal, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(14.dp))
                    CardBox {
                        Text("РЕЗУЛЬТАТ", color = Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(report, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("Неофициальная диагностическая утилита. Не является продуктом Nubia/REDMAGIC.",
                color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun FanPanel(context: Context) {
    var note by remember { mutableStateOf("Вентилятор пока не запускался.") }
    CardBox {
        Text("ТУРБОВЕНТИЛЯТОР", color = Red, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(8.dp))
        Text("Проверка штатного охлаждения", fontSize = 20.sp, fontWeight = FontWeight.Black)
        Text("Прямое управление оборотами может быть закрыто прошивкой. Приложение не подменяет реальное включение вентилятора.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            note = "Откройте штатное игровое пространство REDMAGIC и включите охлаждение там. После включения вернитесь сюда для фиксации результата."
            try { context.startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) {}
        }, colors = ButtonDefaults.buttonColors(containerColor = Red), modifier = Modifier.fillMaxWidth()) {
            Text("ОТКРЫТЬ НАСТРОЙКИ ТЕЛЕФОНА", fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { note = "Тест остановлен. Если вентилятор включён штатными средствами, выключите его в игровом пространстве REDMAGIC." },
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
            Text("ЗАВЕРШИТЬ ТЕСТ")
        }
        Spacer(Modifier.height(12.dp))
        Text(note, color = Color.White, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Text("Важно: приложение не может достоверно измерить RPM без доступа производителя к интерфейсу вентилятора.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun SystemPanel(battery: String, sensors: Int, thermal: String) {
    Text("СВЕДЕНИЯ ОБ УСТРОЙСТВЕ", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
    Spacer(Modifier.height(12.dp))
    InfoTile("АККУМУЛЯТОР", battery, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    InfoTile("ДАТЧИКИ", "$sensors доступно системе", Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    InfoTile("ТЕПЛОВОЙ СТАТУС", thermal, Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    InfoTile("ANDROID", "API ${Build.VERSION.SDK_INT} • ${Build.VERSION.RELEASE}", Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    InfoTile("МОДЕЛЬ", "${Build.MANUFACTURER} ${Build.MODEL}", Modifier.fillMaxWidth())
}

@Composable
fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp))
        .border(1.dp, Color(0xFF30333A), RoundedCornerShape(16.dp)).padding(16.dp), content = content)
}

@Composable
fun InfoTile(title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(14.dp)).border(1.dp, Color(0xFF30333A), RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(5.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun batteryInfo(context: Context): String {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    return if (level in 0..100) "$level%" else "Нет данных"
}

fun sensorCount(context: Context): Int {
    val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    return sm.getSensorList(Sensor.TYPE_ALL).size
}

fun thermalInfo(context: Context): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return when (pm.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Норма"
            PowerManager.THERMAL_STATUS_LIGHT -> "Небольшой нагрев"
            PowerManager.THERMAL_STATUS_MODERATE -> "Умеренный нагрев"
            PowerManager.THERMAL_STATUS_SEVERE -> "Высокий нагрев"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Критический нагрев"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Аварийный нагрев"
            else -> "Неизвестно"
        }
    }
    return "Не поддерживается Android"
}
