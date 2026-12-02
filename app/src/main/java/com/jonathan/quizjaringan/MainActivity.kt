package com.jonathan.quizjaringan

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class Question(val text: String, val choices: List<String>, val correct: Int, val explanations: List<String>)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizTheme {
                QuizApp()
            }
        }
    }
}

private fun saveResult(context: Context, level: Int, score: Int) {
    val prefs = context.getSharedPreferences("quiz_progress", Context.MODE_PRIVATE)
    val old = try { JSONArray(prefs.getString("history", "[]")) } catch (_: Exception) { JSONArray() }
    val history = JSONArray()
    val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
    history.put(JSONObject().put("level", levels[level].title).put("score", score).put("date", date))
    for (i in 0 until minOf(old.length(), 29)) history.put(old.getJSONObject(i))
    prefs.edit().putInt("played", prefs.getInt("played", 0) + 1)
        .putInt("best", maxOf(prefs.getInt("best", 0), score))
        .putString("history", history.toString()).apply()
}

@Composable
private fun QuizApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("quiz_progress", Context.MODE_PRIVATE) }
    var screen by rememberSaveable { mutableIntStateOf(0) } // dashboard, kuis, hasil
    var level by rememberSaveable { mutableIntStateOf(0) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var answers by rememberSaveable { mutableStateOf("") }
    var scenarioIds by rememberSaveable { mutableStateOf("") }
    var showReview by rememberSaveable { mutableStateOf(false) }
    var revision by remember { mutableIntStateOf(0) }
    val questions = remember(scenarioIds, level) {
        scenarioIds.split(",").mapNotNull { it.toIntOrNull() }.filter { (it in 0 until SCENARIOS_PER_LEVEL || it in -50..-1) }.map { makeQuestion(level, it) }
    }
    fun start() {
        index = 0; selected = -1; answers = ""; showReview = false
        scenarioIds = sessionIds(level).joinToString(",")
        screen = 1
    }
    val played = remember(revision) { prefs.getInt("played", 0) }
    val best = remember(revision) { prefs.getInt("best", 0) }
    val history = remember(revision) { try { JSONArray(prefs.getString("history", "[]")) } catch (_: Exception) { JSONArray() } }

    Scaffold(topBar = {
        Surface(color = AppStyle.header) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("KUIS JARINGAN", color = AppStyle.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Belajar jaringan komputer", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Text("OFFLINE", color = AppStyle.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().background(AppStyle.background).padding(padding).verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (screen) {
                0 -> {
                    Card(Modifier.fillMaxWidth(), shape = AppStyle.heroShape, colors = CardDefaults.cardColors(containerColor = AppStyle.primary)) {
                        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("LATIHAN MANDIRI", color = AppStyle.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("Siap latihan hari ini?", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                            Text("Pilih kelas, kerjakan soal, lalu pelajari pembahasannya.", color = AppStyle.pale, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text("Ringkasanmu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = AppStyle.surface)) { Column(Modifier.padding(16.dp)) { Text("Kuis selesai", style = MaterialTheme.typography.bodySmall, color = AppStyle.muted); Spacer(Modifier.height(6.dp)); Text("$played", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold) } }
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = AppStyle.surface)) { Column(Modifier.padding(16.dp)) { Text("Nilai terbaik", style = MaterialTheme.typography.bodySmall, color = AppStyle.muted); Spacer(Modifier.height(6.dp)); Text("$best", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold) } }
                    }
                    Text("Pilih kelas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Pilih tingkat latihan yang ingin dikerjakan.", style = MaterialTheme.typography.bodyMedium, color = AppStyle.muted)
                    levels.forEachIndexed { i, item ->
                        Card(onClick = { level = i }, shape = AppStyle.cardShape, colors = CardDefaults.cardColors(containerColor = if (level == i) AppStyle.selected else AppStyle.surface), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Surface(shape = AppStyle.cardShape, color = if (level == i) AppStyle.primary else AppStyle.background) {
                                    Text("0${i + 1}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), color = if (level == i) Color.White else AppStyle.primary, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.Bold)
                                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = AppStyle.muted)
                                }
                                if (level == i) Text("✓", color = AppStyle.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("Setiap sesi: 5 soal konsep + 5 soal subnet acak.", style = MaterialTheme.typography.bodySmall, color = AppStyle.muted)
                    Button(onClick = { start() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = AppStyle.cardShape) { Text("Mulai latihan · ${levels[level].title}", fontWeight = FontWeight.SemiBold) }
                    Spacer(Modifier.height(4.dp))
                    Text("Riwayat terbaru", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (history.length() == 0) Text("Belum ada hasil. Mulai latihan pertamamu!", color = AppStyle.muted, style = MaterialTheme.typography.bodyMedium)
                    for (i in 0 until history.length()) {
                        val item = history.optJSONObject(i) ?: continue
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AppStyle.surface)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) { Text(item.optString("level"), fontWeight = FontWeight.Bold); Text(item.optString("date"), style = MaterialTheme.typography.bodySmall) }
                                Text("${item.optInt("score")}/100", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                1 -> {
                    if (questions.size == 10) {
                        val q = questions[index]
                        Text("${levels[level].title.uppercase()} • SOAL ${index + 1} DARI 10", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { (index + 1) / 10f }, modifier = Modifier.fillMaxWidth())
                        Text(q.text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        q.choices.forEachIndexed { choiceIndex, choice ->
                            Card(onClick = { selected = choiceIndex }, colors = CardDefaults.cardColors(containerColor = if (selected == choiceIndex) AppStyle.selected else AppStyle.surface), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("${('A'.code + choiceIndex).toChar()}.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(choice)
                                }
                            }
                        }
                        Button(onClick = {
                            val newAnswers = answers + selected.toString()
                            answers = newAnswers
                            selected = -1
                            if (index == questions.lastIndex) {
                                val correct = questions.indices.count { newAnswers.getOrNull(it)?.digitToIntOrNull() == questions[it].correct }
                                saveResult(context, level, correct * 10)
                                revision++
                                screen = 2
                            } else index++
                        }, enabled = selected >= 0, modifier = Modifier.fillMaxWidth()) { Text(if (index == 9) "Lihat hasil" else "Berikutnya") }
                        TextButton(onClick = { screen = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Keluar ke dashboard") }
                    } else {
                        Text("Sesi tidak tersedia. Kembali ke dashboard dan mulai lagi.")
                        Button(onClick = { screen = 0 }) { Text("Dashboard") }
                    }
                }
                else -> {
                    val correct = questions.indices.count { answers.getOrNull(it)?.digitToIntOrNull() == questions[it].correct }
                    Text("Kuis selesai!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AppStyle.selected)) {
                        Column(Modifier.padding(20.dp)) {
                            Text("${levels[level].title.uppercase()} • NILAI KAMU", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${correct * 10}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                            Text("$correct benar dari ${questions.size} soal")
                        }
                    }
                    Button(onClick = { showReview = !showReview }, modifier = Modifier.fillMaxWidth()) { Text(if (showReview) "Sembunyikan pembahasan" else "Lihat pembahasan") }
                    OutlinedButton(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text("Main lagi") }
                    TextButton(onClick = { screen = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke dashboard") }
                    if (showReview) questions.forEachIndexed { i, q ->
                        val answer = answers.getOrNull(i)?.digitToIntOrNull()
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = AppStyle.surface)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${i + 1}. ${q.text}", fontWeight = FontWeight.Bold)
                                Text("Jawabanmu: ${answer?.let { q.choices.getOrNull(it) } ?: "Tidak dijawab"}", color = if (answer == q.correct) AppStyle.success else AppStyle.error)
                                Text("Jawaban benar: ${q.choices[q.correct]}", fontWeight = FontWeight.Bold)
                                q.choices.forEachIndexed { choiceIndex, choice ->
                                    Text("${('A'.code + choiceIndex).toChar()}. $choice", fontWeight = FontWeight.SemiBold)
                                    Text(q.explanations[choiceIndex], style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
