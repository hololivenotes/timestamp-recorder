package jp.example.timestamprecorder

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

private val Bg = Color(0xFF10131A)
private val Panel = Color(0xFF1B202B)
private val Panel2 = Color(0xFF252C39)
private val TextMain = Color(0xFFF2F4F8)
private val TextSub = Color(0xFFAAB3C2)
private val Blue = Color(0xFF3978D4)
private val Green = Color(0xFF248B68)
private val Orange = Color(0xFFB86B36)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RecorderApp() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
    }
}

private enum class WorkMode { NORMAL, LAP }
private enum class Screen { TIMER, HISTORY }
private data class Lap(val number: Int, val lapMs: Long, val totalMs: Long)
private data class Entry(
    val id: Long,
    val mode: String,
    val startedAt: String,
    val savedAt: String,
    val elapsedMs: Long,
    val memo: String,
    val laps: List<Lap>
)

@Composable
private fun RecorderApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val view = LocalView.current
    val prefs = remember { context.getSharedPreferences("recorder_data", 0) }
    var mode by remember { mutableStateOf(WorkMode.NORMAL) }
    var screen by remember { mutableStateOf(Screen.TIMER) }
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var baseMs by remember { mutableLongStateOf(0L) }
    var anchor by remember { mutableLongStateOf(0L) }
    var sessionStart by remember { mutableStateOf("") }
    var memo by remember { mutableStateOf("") }
    var memoExpanded by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var laps by remember { mutableStateOf(listOf<Lap>()) }
    var lastLapTotal by remember { mutableLongStateOf(0L) }
    var entries by remember { mutableStateOf(loadEntries(prefs.getString("entries", "[]") ?: "[]")) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Long?>(null) }

    fun persist() {
        prefs.edit().putString("entries", entriesToJson(entries)).apply()
    }
    fun currentTime() = System.currentTimeMillis()
    fun startTimer() {
        if (sessionStart.isBlank()) sessionStart = dateTime(currentTime())
        anchor = SystemClock.elapsedRealtime()
        running = true
    }
    fun stopTimer() {
        if (running) {
            val delta = SystemClock.elapsedRealtime() - anchor
            baseMs += (delta * speed).roundToLong()
            elapsedMs = baseMs
            running = false
        }
    }
    fun saveEntry(resetAfter: Boolean = false) {
        if (running) stopTimer()
        if (elapsedMs <= 0L && memo.isBlank() && laps.isEmpty()) return
        val item = Entry(
            id = currentTime(), mode = if (mode == WorkMode.NORMAL) "normal" else "lap",
            startedAt = sessionStart.ifBlank { dateTime(currentTime()) },
            savedAt = dateTime(currentTime()), elapsedMs = elapsedMs,
            memo = if (mode == WorkMode.NORMAL) memo.trim() else "", laps = laps
        )
        entries = listOf(item) + entries
        persist()
        memo = ""
        if (resetAfter) {
            laps = emptyList()
            lastLapTotal = 0L
            elapsedMs = 0L
            baseMs = 0L
            sessionStart = ""
        } else if (mode == WorkMode.LAP) {
            laps = emptyList()
            lastLapTotal = elapsedMs
        }
    }
    fun resetWithoutSaving() {
        running = false
        elapsedMs = 0L
        baseMs = 0L
        anchor = 0L
        sessionStart = ""
        memo = ""
        laps = emptyList()
        lastLapTotal = 0L
    }
    LaunchedEffect(running, speed) {
        while (running) {
            elapsedMs = baseMs + ((SystemClock.elapsedRealtime() - anchor) * speed).roundToLong()
            kotlinx.coroutines.delay(40)
        }
    }
    SideEffect {
        view.keepScreenOn = running
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Blue, onBackground = TextMain,
        onSurface = TextMain, secondary = Green
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("タイムスタンプ記録", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    TextButton(onClick = { screen = if (screen == Screen.TIMER) Screen.HISTORY else Screen.TIMER }) {
                        Text(if (screen == Screen.TIMER) "履歴を見る" else "計測に戻る", color = Color(0xFF9CC5FF))
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (screen == Screen.TIMER) {
                    ModeSelector(mode, enabled = !running && elapsedMs == 0L && laps.isEmpty()) { mode = it }
                    Spacer(Modifier.height(18.dp))
                    Text(formatTime(elapsedMs), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                        fontSize = 43.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace,
                        color = TextMain, maxLines = 1)
                    Text(if (running) "計測中" else if (elapsedMs > 0L) "一時停止中" else "待機中",
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = TextSub, fontSize = 13.sp)
                    Spacer(Modifier.height(14.dp))
                    SpeedSelector(speed, enabled = !running) { speed = it }
                    Spacer(Modifier.height(20.dp))
                    if (mode == WorkMode.NORMAL) {
                        Button(onClick = { if (running) stopTimer() else startTimer() },
                            modifier = Modifier.fillMaxWidth().height(76.dp), shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (running) Orange else Green)) {
                            Text(if (running) "STOP" else if (elapsedMs > 0L) "再開" else "START", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { saveEntry() }, enabled = !running && (elapsedMs > 0L || memo.isNotBlank()),
                            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
                            Text("記録を保存", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("メモ", color = TextMain, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { memoExpanded = !memoExpanded }) { Text(if (memoExpanded) "閉じる" else "開く") }
                        }
                        if (memoExpanded) {
                            BasicTextField(value = memo, onValueChange = { memo = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp, max = 150.dp)
                                    .background(Panel, RoundedCornerShape(14.dp)).padding(13.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(color = TextMain, fontSize = 15.sp),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                decorationBox = { inner ->
                                    Box {
                                        if (memo.isEmpty()) Text("作業メモを入力できます", color = TextSub)
                                        inner()
                                    }
                                })
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { showResetDialog = true }, modifier = Modifier.fillMaxWidth(),
                            enabled = elapsedMs > 0L || memo.isNotBlank(), shape = RoundedCornerShape(14.dp)) { Text("リセット") }
                    } else {
                        Button(onClick = { if (!running) startTimer() else {
                            val total = elapsedMs
                            val lapMs = total - lastLapTotal
                            laps = laps + Lap(laps.size + 1, lapMs, total)
                            lastLapTotal = total
                        } }, modifier = Modifier.fillMaxWidth().height(76.dp), shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (running) Blue else Green)) {
                            Text(if (running) "LAP" else if (elapsedMs > 0L) "再開" else "START", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { stopTimer() }, enabled = running, modifier = Modifier.weight(1f).height(46.dp)) { Text("STOP", color = TextSub) }
                            OutlinedButton(onClick = { showResetDialog = true }, enabled = elapsedMs > 0L || laps.isNotEmpty(), modifier = Modifier.weight(1f).height(46.dp)) { Text("RESET", color = TextSub) }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("ラップ履歴", color = TextMain, fontWeight = FontWeight.SemiBold)
                        LazyColumn(Modifier.weight(1f, fill = false).fillMaxWidth()) {
                            items(laps.reversed()) { lap ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp).background(Panel, RoundedCornerShape(10.dp)).padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("LAP ${lap.number}", color = TextSub)
                                    Text(formatTime(lap.lapMs), color = TextMain, fontFamily = FontFamily.Monospace)
                                    Text(formatTime(lap.totalMs), color = TextSub, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                        if (laps.isNotEmpty()) {
                            val fastest = laps.minOf { it.lapMs }
                            val slowest = laps.maxOf { it.lapMs }
                            val average = laps.sumOf { it.lapMs } / laps.size
                            Text("最速 ${formatTime(fastest)}　最遅 ${formatTime(slowest)}　平均 ${formatTime(average)}",
                                color = TextSub, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { saveEntry() }, enabled = !running && laps.isNotEmpty(), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("ラップ記録を保存") }
                    }
                } else {
                    Text("保存した履歴", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    Spacer(Modifier.height(12.dp))
                    if (entries.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("まだ履歴はありません", color = TextSub) }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(entries, key = { it.id }) { item ->
                                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(if (item.mode == "normal") "通常記録" else "ラップ記録", color = Color(0xFF9CC5FF), fontWeight = FontWeight.Bold)
                                        TextButton(onClick = { showDeleteDialog = item.id }) { Text("削除", color = Color(0xFFFF9A9A)) }
                                    }
                                    Text("開始日時：${item.startedAt}", color = TextSub, fontSize = 12.sp)
                                    Text(formatTime(item.elapsedMs), color = TextMain, fontSize = 22.sp, fontFamily = FontFamily.Monospace)
                                    if (item.laps.isNotEmpty()) Text("ラップ ${item.laps.size}件　最速 ${formatTime(item.laps.minOf { it.lapMs })}　平均 ${formatTime(item.laps.sumOf { it.lapMs } / item.laps.size)}", color = TextSub, fontSize = 12.sp)
                                    if (item.memo.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Text("メモ", color = TextSub, fontSize = 12.sp)
                                        Text(item.memo, color = TextMain)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(onDismissRequest = { showResetDialog = false }, title = { Text("計測をリセット") },
            text = { Text("現在の記録を保存してからリセットしますか？") },
            confirmButton = { TextButton(onClick = { saveEntry(resetAfter = true); showResetDialog = false }) { Text("保存してリセット") } },
            dismissButton = { Row {
                TextButton(onClick = { resetWithoutSaving(); showResetDialog = false }) { Text("保存せずリセット") }
                TextButton(onClick = { showResetDialog = false }) { Text("キャンセル") }
            } })
    }
    showDeleteDialog?.let { id ->
        AlertDialog(onDismissRequest = { showDeleteDialog = null }, title = { Text("履歴を削除") },
            text = { Text("この履歴を削除しますか？") },
            confirmButton = { TextButton(onClick = { entries = entries.filterNot { it.id == id }; persist(); showDeleteDialog = null }) { Text("削除") } },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("キャンセル") } })
    }
}

@Composable
private fun ModeSelector(mode: WorkMode, enabled: Boolean, onSelect: (WorkMode) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(4.dp)) {
        listOf(WorkMode.NORMAL to "通常記録", WorkMode.LAP to "ラップモード").forEach { (value, label) ->
            Box(Modifier.weight(1f).background(if (mode == value) Panel2 else Color.Transparent, RoundedCornerShape(11.dp))
                .clickable(enabled = enabled) { onSelect(value) }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Text(label, color = if (mode == value) TextMain else TextSub, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SpeedSelector(speed: Float, enabled: Boolean, onSelect: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text("速度", color = TextSub, fontSize = 12.sp)
        Spacer(Modifier.width(8.dp))
        listOf(1f, 1.25f, 1.5f, 2f).forEach { value ->
            TextButton(onClick = { onSelect(value) }, enabled = enabled, contentPadding = PaddingValues(horizontal = 7.dp)) {
                Text("${value}x", color = if (speed == value) Color(0xFF9CC5FF) else TextSub, fontSize = 12.sp,
                    fontWeight = if (speed == value) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val safe = ms.coerceAtLeast(0L)
    val hours = safe / 3_600_000
    val minutes = (safe / 60_000) % 60
    val seconds = (safe / 1_000) % 60
    val millis = safe % 1_000
    return String.format(Locale.JAPAN, "%02d:%02d:%02d.%03d", hours, minutes, seconds, millis)
}

private fun dateTime(epoch: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.JAPAN).format(Date(epoch))

private fun entriesToJson(items: List<Entry>): String {
    val array = JSONArray()
    items.forEach { item ->
        val obj = JSONObject().put("id", item.id).put("mode", item.mode).put("startedAt", item.startedAt)
            .put("savedAt", item.savedAt).put("elapsedMs", item.elapsedMs).put("memo", item.memo)
        val lapArray = JSONArray()
        item.laps.forEach { lap -> lapArray.put(JSONObject().put("number", lap.number).put("lapMs", lap.lapMs).put("totalMs", lap.totalMs)) }
        obj.put("laps", lapArray)
        array.put(obj)
    }
    return array.toString()
}

private fun loadEntries(raw: String): List<Entry> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { index ->
        val obj = array.getJSONObject(index)
        val lapArray = obj.optJSONArray("laps") ?: JSONArray()
        val lapItems = (0 until lapArray.length()).map { i ->
            val lap = lapArray.getJSONObject(i)
            Lap(lap.optInt("number"), lap.optLong("lapMs"), lap.optLong("totalMs"))
        }
        Entry(obj.optLong("id"), obj.optString("mode", "normal"), obj.optString("startedAt"),
            obj.optString("savedAt"), obj.optLong("elapsedMs"), obj.optString("memo"), lapItems)
    }
} catch (_: Exception) { emptyList() }
