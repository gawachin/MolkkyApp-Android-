package com.example.molkky

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
fun TeamsettingView(
    navController: NavController,
    teamList: MutableList<TeamList>,
    isFoulToggleOn: Boolean,
    onFoulToggleChange: (Boolean) -> Unit,
    selectionWinPoint: Int,
    onWinPointChange: (Int) -> Unit,
    selectionOverPoint: Int,
    onOverPointChange: (Int) -> Unit,
    onResetGame: () -> Unit
) {
    val winPoints = listOf(20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 100)
    val overPoints = (20..50).toList()

    var winExpanded by remember { mutableStateOf(false) }
    var overExpanded by remember { mutableStateOf(false) }
    // タップして開いているチームのインデックスを保存する変数（アコーディオン用）
    var expandedTeamIndex by remember { mutableStateOf<Int?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("STEP4", fontWeight = FontWeight.Bold, color = White01) },
                navigationIcon = {
                    IconButton(onClick = onResetGame) { Icon(Icons.Default.Home, tint = White01, contentDescription = "Home") }
                },
                actions = {
                    TextButton(onClick = { isEditing = !isEditing }) {
                        Text(if (isEditing) stringResource(R.string.done) else stringResource(R.string.edit), color = White01, fontSize = 16.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brown02)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.White)) {

            Text(stringResource(R.string.team_player_shuffle_changes), color = Gray01, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)

            // -----------------------------------------------------
            // チームとメンバーのリスト表示（スクロールエリア）
            // -----------------------------------------------------
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)) {
                itemsIndexed(teamList) { index, team ->
                    Column {
                        // チーム単位の行
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // タップでアコーディオンの開閉を切り替え
                                    expandedTeamIndex = if (expandedTeamIndex == index) null else index
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.team_name, team.team), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                            if (isEditing) {
                                Row {
                                    // チームを上に移動
                                    IconButton(onClick = {
                                        if (index > 0) {
                                            val item = teamList.removeAt(index)
                                            teamList.add(index - 1, item)
                                            expandedTeamIndex = null // 並び替えたら開いている状態をリセット
                                        }
                                    }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up") }
                                    // チームを下に移動
                                    IconButton(onClick = {
                                        if (index < teamList.size - 1) {
                                            val item = teamList.removeAt(index)
                                            teamList.add(index + 1, item)
                                            expandedTeamIndex = null
                                        }
                                    }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down") }
                                    // チームを削除
                                    IconButton(onClick = {
                                        teamList.removeAt(index)
                                        expandedTeamIndex = null
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }
                            }
                        }

                        // 所属メンバーのアコーディオン表示
                        if (expandedTeamIndex == index) {
                            Column(
                                modifier = Modifier
                                    .padding(start = 16.dp, bottom = 8.dp)
                                    .background(Brown04, RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                team.members.forEachIndexed { mIndex, member ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(member.name, fontSize = 16.sp, color = Gray01, fontWeight = FontWeight.Bold)

                                        if (isEditing) {
                                            Row {
                                                // メンバーを上に移動
                                                IconButton(onClick = {
                                                    if (mIndex > 0) {
                                                        val newMembers = team.members.toMutableList()
                                                        val item = newMembers.removeAt(mIndex)
                                                        newMembers.add(mIndex - 1, item)
                                                        teamList[index] = team.copy(members = newMembers)
                                                    }
                                                }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(20.dp)) }
                                                // メンバーを下に移動
                                                IconButton(onClick = {
                                                    if (mIndex < team.members.size - 1) {
                                                        val newMembers = team.members.toMutableList()
                                                        val item = newMembers.removeAt(mIndex)
                                                        newMembers.add(mIndex + 1, item)
                                                        teamList[index] = team.copy(members = newMembers)
                                                    }
                                                }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(20.dp)) }
                                                // メンバーを削除
                                                IconButton(onClick = {
                                                    val newMembers = team.members.toMutableList()
                                                    newMembers.removeAt(mIndex)
                                                    teamList[index] = team.copy(members = newMembers)
                                                }) { Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp)) }
                                            }
                                        }
                                    }
                                    if (mIndex < team.members.size - 1) Divider(color = Color.LightGray)
                                }
                            }
                        }
                        Divider(color = Brown02)
                    }
                }
            } // ★修正箇所：ここで LazyColumn を確実に閉じる！

            // -----------------------------------------------------
            // 固定設定エリア (Switch, Pickerの代用)
            // -----------------------------------------------------
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.disqualified_3mistakes), modifier = Modifier.weight(1f), fontSize = 16.sp)
                    Switch(checked = isFoulToggleOn, onCheckedChange = onFoulToggleChange)
                }
                Spacer(modifier = Modifier.height(10.dp))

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
                        winPoints.forEachIndexed { idx, point ->
                            DropdownMenuItem(text = { Text(point.toString()) }, onClick = { onWinPointChange(idx); winExpanded = false })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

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
                        overPoints.forEachIndexed { idx, point ->
                            DropdownMenuItem(text = { Text(point.toString()) }, onClick = { onOverPointChange(idx); overExpanded = false })
                        }
                    }
                }
            }

            // -----------------------------------------------------
            // 固定下部ボタン
            // -----------------------------------------------------
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(
                    onClick = { teamList.shuffle() },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown02),
                    modifier = Modifier.fillMaxWidth(0.45f).height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.shuffle), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }

                Button(
                    onClick = {
                        if (teamList.isNotEmpty()) {
                            teamList.forEach { it.isChoice = false }
                            teamList[0].isChoice = true
                            navController.navigate(NaviPath.Teamgame.name)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                    modifier = Modifier.fillMaxWidth(0.9f).height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.start), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }
            }
        }
    }
}