package com.example.molkky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.molkky.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SologameView(
    navController: NavController,
    soloList: MutableList<SoloList>,
    turnCount: Int,
    onTurnCountChange: (Int) -> Unit,
    gameCount: Int,
    isFoulToggleOn: Boolean,
    selectionWinPoint: Int,
    selectionOverPoint: Int,
    onResetGame: () -> Unit
) {
    val winPoints = listOf(20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 100)
    val overPoints = (20..50).toList()
    val selectedNumbers = remember { mutableStateListOf<Int>() }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val nameWidth = screenWidth * 0.44f
    val foulWidth = screenWidth * 0.15f
    val scoreWidth = screenWidth * 0.18f
    val markerWidth = screenWidth * 0.02f
    val nameTextWidth = screenWidth * 0.38f
    val btnWidth = screenWidth * 0.4f

    fun toggleSelection(number: Int) {
        if (selectedNumbers.contains(number)) selectedNumbers.remove(number) else selectedNumbers.add(number)
    }

    fun pointSet() {
        for (i in soloList.indices) { soloList[i].setresult.add(soloList[i].resulttotalfoul.last().result) }
        val isAllFoul = soloList.all { p -> p.resulttotalfoul.all { it.result == 0 } }
        if (!isAllFoul) {
            val maxResult = soloList.maxOfOrNull { it.resulttotalfoul.last().result } ?: 0
            val winIndex = soloList.indexOfFirst { it.resulttotalfoul.last().result == maxResult }
            if (winIndex != -1) {
                soloList[winIndex].win += 1
                if (winIndex == 0) soloList[winIndex].winone += 1
            }
        }
        for (i in soloList.indices) { soloList[i].pitching += soloList[i].resulttotalfoul.size - 1 }
        for (i in soloList.indices) {
            for (n in 0 until soloList[i].resulttotalfoul.size - 1) {
                if (soloList[i].resulttotalfoul[n].result == soloList[i].resulttotalfoul[n+1].result) soloList[i].zero += 1
            }
        }
        for (i in soloList.indices) { soloList[i].sum += soloList[i].resulttotalfoul.last().result }
    }

    fun calculateButtonPressed() {
        var localTurnCount = turnCount

        if (isFoulToggleOn) {
            while (soloList[(localTurnCount - 1) % soloList.size].resulttotalfoul.last().foul >= 3) {
                val p = soloList[(localTurnCount - 1) % soloList.size]
                val lastRec = p.resulttotalfoul.last()
                p.resulttotalfoul.add(ResultTotalFoul(result = lastRec.result, total = lastRec.total, foul = lastRec.foul + 1))
                localTurnCount += 1
            }
        }

        if (selectedNumbers.isNotEmpty()) {
            val i = (localTurnCount - 1) % soloList.size
            val p = soloList[i]
            val scoreToAdd = if (selectedNumbers.size == 1) selectedNumbers.first() else selectedNumbers.size

            p.resulttotalfoul.add(ResultTotalFoul(
                result = p.resulttotalfoul.last().result + scoreToAdd,
                total = p.resulttotalfoul.last().total + scoreToAdd,
                foul = if (isFoulToggleOn) 0 else p.resulttotalfoul.last().foul
            ))

            val newLastRec = p.resulttotalfoul.last()
            if (newLastRec.result > winPoints[selectionWinPoint]) {
                // ★修正箇所：removeLast() を removeAt(lastIndex) に変更
                p.resulttotalfoul.removeAt(p.resulttotalfoul.lastIndex)
                p.resulttotalfoul.add(ResultTotalFoul(
                    result = overPoints[selectionOverPoint],
                    total = p.lastPoint + overPoints[selectionOverPoint],
                    foul = if (isFoulToggleOn) 0 else p.resulttotalfoul.last().foul
                ))
            }
            if (p.resulttotalfoul.last().result == winPoints[selectionWinPoint]) {
                pointSet()
                onTurnCountChange(localTurnCount)
                navController.navigate(NaviPath.Soloresult.name)
            }
            selectedNumbers.clear()
            localTurnCount += 1
        } else {
            val i = (localTurnCount - 1) % soloList.size
            val p = soloList[i]
            val lastRec = p.resulttotalfoul.last()

            if (isFoulToggleOn) {
                if (lastRec.foul in 0..2) p.resulttotalfoul.add(ResultTotalFoul(result = lastRec.result, total = lastRec.total, foul = lastRec.foul + 1))
                if (p.resulttotalfoul.last().foul >= 3) {
                    // ★修正箇所：removeLast() を removeAt(lastIndex) に変更
                    p.resulttotalfoul.removeAt(p.resulttotalfoul.lastIndex)
                    p.resulttotalfoul.add(ResultTotalFoul(result = 0, total = p.lastPoint, foul = lastRec.foul + 1))
                }
            } else {
                p.resulttotalfoul.add(ResultTotalFoul(result = lastRec.result, total = lastRec.total, foul = lastRec.foul + 1))
            }
            localTurnCount += 1
        }

        if (isFoulToggleOn) {
            if (soloList.all { it.resulttotalfoul.last().foul >= 3 }) {
                pointSet()
                onTurnCountChange(localTurnCount)
                navController.navigate(NaviPath.Soloresult.name)
            } else {
                var choice = localTurnCount - 1
                while (soloList[choice % soloList.size].resulttotalfoul.last().foul >= 3) choice += 1
                soloList.forEach { it.isChoice = false }
                soloList[choice % soloList.size].isChoice = true
            }
        } else {
            val choice = localTurnCount - 1
            soloList.forEach { it.isChoice = false }
            soloList[choice % soloList.size].isChoice = true
        }

        onTurnCountChange(localTurnCount)
    }

    fun undoPoint() {
        var localTurnCount = turnCount
        var turn = localTurnCount - 2

        if (isFoulToggleOn) {
            while (soloList[turn % soloList.size].resulttotalfoul.last().foul >= 4) {
                // ★修正箇所：removeLast() を removeAt(lastIndex) に変更
                val list = soloList[turn % soloList.size].resulttotalfoul
                list.removeAt(list.lastIndex)
                turn -= 1
                localTurnCount -= 1
            }
            val list = soloList[turn % soloList.size].resulttotalfoul
            list.removeAt(list.lastIndex)
            localTurnCount -= 1
        } else {
            val list = soloList[turn % soloList.size].resulttotalfoul
            list.removeAt(list.lastIndex)
            localTurnCount -= 1
        }
        val choice = localTurnCount - 1
        soloList.forEach { it.isChoice = false }
        soloList[choice % soloList.size].isChoice = true

        onTurnCountChange(localTurnCount)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_nth, gameCount), fontWeight = FontWeight.Bold, color = White01) },
                navigationIcon = { IconButton(onClick = onResetGame) { Icon(Icons.Default.Home, contentDescription = "Home", tint = White01) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brown02)
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().background(Brown04).padding(paddingValues)) {
            // ★修正箇所：スクロール対応（verticalScroll）
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(stringResource(R.string.player_name), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(nameWidth))
                    Text(stringResource(R.string.foul), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(foulWidth))
                    Text(stringResource(R.string.total_header), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(scoreWidth))
                    Text(stringResource(R.string.point_header), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(scoreWidth))
                }
                soloList.forEachIndexed { _, player ->
                    val lastRec = player.resulttotalfoul.lastOrNull() ?: ResultTotalFoul(result = 0, total = 0, foul = 0)
                    val isFoulOut = isFoulToggleOn && lastRec.foul >= 3
                    val rowBgColor = if (isFoulOut) Color.White else Brown02
                    val textColor = if (isFoulOut) Foul01 else Gray01

                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(nameWidth).height(45.dp).clip(RoundedCornerShape(8.dp)).background(rowBgColor), contentAlignment = Alignment.CenterStart) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.width(markerWidth).height(45.dp).clip(RoundedCornerShape(8.dp)).background(if (player.isChoice) Color.Red else Brown02))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(player.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(nameTextWidth))
                            }
                        }
                        if (isFoulToggleOn) { Box(modifier = Modifier.width(foulWidth), contentAlignment = Alignment.Center) { FoulCircles(foul = lastRec.foul) } }
                        else { Box(modifier = Modifier.width(foulWidth).height(45.dp).clip(RoundedCornerShape(8.dp)).background(Brown02), contentAlignment = Alignment.Center) { Text("${lastRec.foul}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gray01) } }
                        Box(modifier = Modifier.width(scoreWidth).height(45.dp).clip(RoundedCornerShape(8.dp)).background(color = Brown03)) {
//                            Text(stringResource(R.string.total_header), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(2.dp))
                            Text("${lastRec.total}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.align(Alignment.Center))
                        }
                        Box(modifier = Modifier.width(scoreWidth).height(45.dp).clip(RoundedCornerShape(8.dp)).background(color = Brown03)) {
//                            Text("Score", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.padding(2.dp))
                            Text("${lastRec.result}", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = textColor, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-5).dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(7, 9, 8).forEach { num -> CircleButton(num, selectedNumbers.contains(num)) { toggleSelection(num) } } }
                Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(5, 11, 12, 6).forEach { num -> CircleButton(num, selectedNumbers.contains(num)) { toggleSelection(num) } } }
                Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(3, 10, 4).forEach { num -> CircleButton(num, selectedNumbers.contains(num)) { toggleSelection(num) } } }
                Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(1, 2).forEach { num -> CircleButton(num, selectedNumbers.contains(num)) { toggleSelection(num) } } }
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { if (turnCount > 1) undoPoint() }, colors = ButtonDefaults.buttonColors(containerColor = Brown02), modifier = Modifier.width(btnWidth).height(50.dp), shape = RoundedCornerShape(10.dp)) { Text(stringResource(R.string.back), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                    Button(onClick = { calculateButtonPressed() }, colors = ButtonDefaults.buttonColors(containerColor = Brown01), modifier = Modifier.width(btnWidth).height(50.dp), shape = RoundedCornerShape(10.dp)) { Text(stringResource(R.string.confirm), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
                AdMobBannerView()
            }
        }
    }
}