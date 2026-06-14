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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.molkky.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamView(
    navController: NavController,
    teamCount: Int,
    teamList: MutableList<TeamList>,
    logList: MutableList<LogList>,
    onResetGame: () -> Unit
) {
    // 現在入力中のチームに関するローカル状態
    var teamName by remember { mutableStateOf("Team1") }
    var playerName by remember { mutableStateOf("") }
    val playerList = remember { mutableStateListOf<String>() }
    var isEditing by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun createNewPlayer2() {
        if (playerName.isNotBlank()) {
            playerList.add(playerName)
            playerName = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("STEP3", fontWeight = FontWeight.Bold, color = White01) },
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

            // チーム名入力
            Text(
                stringResource(R.string.select_team_player_name, teamList.size + 1),
                color = Gray01,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, start = 16.dp)
            )
            OutlinedTextField(
                value = teamName,
                onValueChange = { teamName = it },
                placeholder = { Text(stringResource(R.string.enter_team_name)) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            // プレイヤーリスト
            Text(stringResource(R.string.player_list), color = Gray01, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(200.dp).padding(horizontal = 16.dp)) {
                itemsIndexed(playerList) { index, player ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(player, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

                        if (isEditing) {
                            Row {
                                IconButton(onClick = {
                                    if (index > 0) {
                                        val item = playerList.removeAt(index)
                                        playerList.add(index - 1, item)
                                    }
                                }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up") }
                                IconButton(onClick = {
                                    if (index < playerList.size - 1) {
                                        val item = playerList.removeAt(index)
                                        playerList.add(index + 1, item)
                                    }
                                }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down") }
                                IconButton(onClick = { playerList.removeAt(index) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                    Divider()
                }
            }

            // 新規プレイヤー追加
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    placeholder = { Text(stringResource(R.string.enter_new_player)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { createNewPlayer2() }) { Text(stringResource(R.string.add), fontWeight = FontWeight.Bold) }
            }

            // 履歴から追加
            Text(stringResource(R.string.add_player_history), color = Gray01, fontWeight = FontWeight.Bold)
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)) {
                itemsIndexed(logList) { _, log ->
                    Text(
                        text = log.player,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Blue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { playerList.add(log.player) }
                            .padding(vertical = 12.dp)
                    )
                    Divider()
                }
            }

            // 下部ボタン（チーム数に応じた条件分岐ループ）
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                if (teamCount > teamList.size + 1) {
                    // まだ登録するチームが残っている場合
                    Button(
                        onClick = {
                            if (playerList.isNotEmpty() && teamName.isNotBlank()) {
                                val memberObjects = playerList.map { Members(name = it) }.toMutableList()
                                teamList.add(TeamList(team = teamName, members = memberObjects))
                                teamName = context.getString(R.string.team_count, teamList.size + 1)
                                playerList.clear()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                        modifier = Modifier.fillMaxWidth(0.65f).height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(stringResource(R.string.next), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }
                } else {
                    // 全チームの登録が完了した場合
                    Button(
                        onClick = {
                            if (playerList.isNotEmpty() && teamName.isNotBlank()) {
                                val memberObjects = playerList.map { Members(name = it) }.toMutableList()
                                teamList.add(TeamList(team = teamName, members = memberObjects))
                                teamName = "Team1"
                                playerList.clear()
                                navController.navigate(NaviPath.Teamsetting.name)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                        modifier = Modifier.fillMaxWidth(0.65f).height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text(stringResource(R.string.go_setting), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01) }
                }
            }
        }
    }
}