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
fun SoloView(
    navController: NavController,
    soloList: MutableList<SoloList>,
    logList: MutableList<LogList>,
    onResetGame: () -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }

    fun createNewPlayer() {
        if (playerName.isNotBlank()) {
            soloList.add(SoloList(name = playerName))
            playerName = ""
        }
        if (soloList.size > 5) {
            navController.navigate(NaviPath.Solosetting.name)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("STEP2", fontWeight = FontWeight.Bold, color = White01) },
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
            Text(stringResource(R.string.player_list), color = Gray01, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(250.dp).padding(horizontal = 16.dp)) {
                itemsIndexed(soloList) { index, player ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(player.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)

                        if (isEditing) {
                            Row {
                                IconButton(onClick = {
                                    if (index > 0) {
                                        val item = soloList.removeAt(index)
                                        soloList.add(index - 1, item)
                                    }
                                }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up") }
                                IconButton(onClick = {
                                    if (index < soloList.size - 1) {
                                        val item = soloList.removeAt(index)
                                        soloList.add(index + 1, item)
                                    }
                                }) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down") }
                                IconButton(onClick = { soloList.removeAt(index) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                        }
                    }
                    Divider()
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    placeholder = { Text(stringResource(R.string.add_new_player)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { createNewPlayer() }) { Text(stringResource(R.string.add), fontWeight = FontWeight.Bold) }
            }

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
                            .clickable {
                                soloList.add(SoloList(name = log.player))
                                if (soloList.size > 5) navController.navigate(NaviPath.Solosetting.name)
                            }
                            .padding(vertical = 12.dp)
                    )
                    Divider()
                }
            }

            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                Button(
                    onClick = { navController.navigate(NaviPath.Solosetting.name) },
                    enabled = soloList.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Brown01, disabledContainerColor = Gray02),
                    modifier = Modifier.fillMaxWidth(0.65f).height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(stringResource(R.string.go_setting), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = White01)
                }
            }
        }
    }
}