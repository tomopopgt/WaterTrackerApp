package com.example.watertrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 給水ログのデータモデル
data class WaterLogItem(
    val id: Int,
    val amountMl: Int,
    val timeString: String,
    val containerType: String // "コップ", "ペットボトル" など
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WaterTrackerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackerScreen() {
    var targetWaterMl by remember { mutableStateOf(2000) } // 1日の目標（ml）
    var logs by remember {
        mutableStateOf(
            listOf(
                WaterLogItem(1, 200, "08:30", "🥤 コップ"),
                WaterLogItem(2, 500, "12:15", "🧴 ペットボトル")
            )
        )
    }

    var showTargetDialog by remember { mutableStateOf(false) }
    var tempTargetText by remember { mutableStateOf(targetWaterMl.toString()) }
    var nextId by remember { mutableStateOf(3) }

    // 集計計算
    val totalWaterMl = logs.sumOf { it.amountMl }
    val progressPercent = if (targetWaterMl > 0) (totalWaterMl.toFloat() / targetWaterMl.toFloat()).coerceIn(0f, 1f) else 0f
    val isGoalReached = totalWaterMl >= targetWaterMl

    // 給水ログ追加用の共通関数
    fun addWater(amount: Int, type: String) {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val currentTime = timeFormat.format(Date())
        logs = listOf(WaterLogItem(nextId++, amount, currentTime, type)) + logs
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💧 水分補給トラッカー", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. 今日の達成率メインカード
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isGoalReached) Color(0xFFE0F7FA) else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("目標: ${targetWaterMl}ml", fontSize = 13.sp, color = Color.Gray)
                        TextButton(
                            onClick = {
                                tempTargetText = targetWaterMl.toString()
                                showTargetDialog = true
                            }
                        ) {
                            Text("目標変更 ⚙️", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${totalWaterMl} / ${targetWaterMl} ml",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isGoalReached) "🎉 本日の目標達成！素晴らしい！" else "あと ${targetWaterMl - totalWaterMl}ml で目標達成",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGoalReached) Color(0xFF00796B) else Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        color = Color(0xFF0288D1),
                        trackColor = Color.LightGray.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. クイック給水ボタンエリア
            Text("⚡ ワンタップで記録", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { addWater(200, "🥤 コップ") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🥤 コップ", fontSize = 12.sp)
                        Text("+200ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { addWater(350, "☕ マグカップ") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("☕ マグ", fontSize = 12.sp)
                        Text("+350ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { addWater(500, "🧴 ペットボトル") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧴 ボトル", fontSize = 12.sp)
                        Text("+500ml", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. 今日の記録履歴
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📋 今日の給水ログ (${logs.size}件)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(log.containerType, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("+${log.amountMl} ml", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("記録時刻: ${log.timeString}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }

                            TextButton(
                                onClick = { logs = logs.filter { it.id != log.id } }
                            ) {
                                Text("削除", color = Color.Red, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // ⚙️ 目標設定ダイアログ
    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text("⚙️ 1日の目標水分量") },
            text = {
                OutlinedTextField(
                    value = tempTargetText,
                    onValueChange = { tempTargetText = it.filter { char -> char.isDigit() } },
                    label = { Text("目標量 (ml)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newTarget = tempTargetText.toIntOrNull()
                        if (newTarget != null && newTarget > 0) {
                            targetWaterMl = newTarget
                        }
                        showTargetDialog = false
                    }
                ) {
                    Text("保存する")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) {
                    Text("キャンセル")
                }
            }
        )
    }
}