package com.example.molkky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.molkky.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolosettingView(
    navController: NavController,
    soloList: MutableList<SoloList>,
    isFoulToggleOn: Boolean,
    onFoulToggleChange: (Boolean) -> Unit,
    selectionWinPoint: Int,
    onWinPointChange: (Int) -> Unit,
    selectionOverPoint: Int,
    onOverPointChange: (Int) -> Unit,
    onResetGame: () -> Unit
) {
    // iOS版の配列を完全再現
    val winPoints = listOf(20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 100)
    val overPoints = (20..50).toList()

    var winExpanded by remember { mutableStateOf(false) }
    var overExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("STEP3", fontWeight = FontWeight.Bold, color = White01) },
                navigationIcon = {
                    IconButton(onClick = onResetGame) { Icon(Icons.Default.Home, tint = White01, contentDescription = "Home") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brown02)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.White)) {

            Text(stringResource(R.string.player_shuffle_changes), color = Gray01, modifier = Modifier.padding(16.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)) {
                items(soloList) { player ->
                    Text(player.name, fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp))
                    Divider()
                }
            }

            // --- 設定エリア ---
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                // ファウルのON/OFFトグル
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.disqualified_3mistakes), modifier = Modifier.weight(1f), fontSize = 16.sp)
                    Switch(checked = isFoulToggleOn, onCheckedChange = onFoulToggleChange)
                }
                Spacer(modifier = Modifier.height(10.dp))

                // 勝利得点数のドロップダウン（iOSのPickerの代わり）
                ExposedDropdownMenuBox(expanded = winExpanded, onExpandedChange = { winExpanded = !winExpanded }) {
                    OutlinedTextField(
                        value = winPoints[selectionWinPoint].toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.win_point)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = winExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = winExpanded, onDismissRequest = { winExpanded = false }) {
                        winPoints.forEachIndexed { index, point ->
                            DropdownMenuItem(
                                text = { Text(point.toString()) },
                                onClick = { onWinPointChange(index); winExpanded = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // 超過時のドロップダウン（iOSのPickerの代わり）
                ExposedDropdownMenuBox(expanded = overExpanded, onExpandedChange = { overExpanded = !overExpanded }) {
                    OutlinedTextField(
                        value = overPoints[selectionOverPoint].toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.over_point)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = overExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = overExpanded, onDismissRequest = { overExpanded = false }) {
                        overPoints.forEachIndexed { index, point ->
                            DropdownMenuItem(
                                text = { Text(point.toString()) },
                                onClick = { onOverPointChange(index); overExpanded = false }
                            )
                        }
                    }
                }
            }

            // --- 下部ボタン群 ---
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                // シャッフルボタン
                Button(
                    onClick = { soloList.shuffle() },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown02),
                    modifier = Modifier.fillMaxWidth(0.45f).height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.shuffle), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }

                // ゲーム開始ボタン
                Button(
                    onClick = {
                        if (soloList.isNotEmpty()) {
                            // 誰に手番マーカーをつけるかをリセットし、0番目の人に設定
                            soloList.forEach { it.isChoice = false }
                            soloList[0].isChoice = true
                            navController.navigate(NaviPath.Sologame.name)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                    modifier = Modifier.fillMaxWidth(0.9f).height(50.dp), // SpaceEvenlyの中で残りの幅を使う
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.start), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }
            }
        }
    }
}