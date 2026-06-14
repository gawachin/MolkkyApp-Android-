package com.example.molkky

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.molkky.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamresultView(
    navController: NavController,
    teamList: MutableList<TeamList>,
    logList: MutableList<LogList>,
    turnCount: Int,
    gameCount: Int,
    onGameCountChange: (Int) -> Unit,
    onTurnCountChange: (Int) -> Unit,
    onResetGame: () -> Unit
) {
    val context = LocalContext.current
    val isDraw = teamList.all { t -> t.resulttotalfoul.all { it.result == 0 } }
    val winner = if (!isDraw) teamList.maxByOrNull { it.resulttotalfoul.last().result }?.team else ""

    // ★追加：広告ヘルパーを準備
    val interstitialHelper = remember { InterstitialAdHelper() }

    // ★追加：画面が開いた瞬間に裏で広告をロードしておく
    LaunchedEffect(Unit) {
        interstitialHelper.loadInterstitial(context)
    }

//    fun shareResult() {
//        // 1. シェアするメインのテキストを組み立てる（context.getString を使う）
//        val shareMessage = if (isDraw) {
//            context.getString(R.string.share_text_draw, gameCount)
//        } else {
//            context.getString(R.string.share_text_winner, gameCount, winner)
//        }
//
//        // 2. チームごとの点数リストを組み立てる
//        val details = teamList.joinToString("\n") {
//            "${it.team} : ${it.resulttotalfoul.last().result}点 (Total: ${it.resulttotalfoul.last().total})"
//        }
//
//        val shareText = shareMessage + details
//
//        val sendIntent = Intent().apply {
//            action = Intent.ACTION_SEND
//            putExtra(Intent.EXTRA_TEXT, shareText)
//            type = "text/plain"
//        }
//
//        // 3. 共有ダイアログのタイトルも context.getString で取得する
//        context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_result)))
//    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_result), fontWeight = FontWeight.Bold, color = White01) },
//                actions = {
//                    IconButton(onClick = { shareResult() }) { Icon(Icons.Default.Share, tint = White01, contentDescription = "Share") }
//                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brown02)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(White01),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(stringResource(R.string.game_nth_finished, gameCount), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Gray01)

            Text(
                text = if (isDraw) stringResource(R.string.draw) else stringResource(R.string.winner_is, winner ?: ""),
                fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Gray01,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                item {
                    Row(modifier = Modifier.fillMaxWidth().background(Brown03).padding(8.dp)) {
                        Text(" ", modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.point_header), modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.total_header), modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                    }
                }
                itemsIndexed(teamList) { _, team ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(team.team, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            team.setresult.forEachIndexed { idx, res ->
                                Text(stringResource(R.string.result_game_count, idx+1, res), fontSize = 10.sp, color = Gray01)
                            }
                        }
                        Text("${team.resulttotalfoul.last().result}", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
                        Text("${team.resulttotalfoul.last().total}", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
                    }
                    Divider()
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // ゲームを続ける
                Button(
                    onClick = {
                        interstitialHelper.showInterstitial(context) {
                            onTurnCountChange(1)
                            onGameCountChange(gameCount + 1)
                            teamList.sortBy { it.resulttotalfoul.last().result }
                            teamList.forEach {
                                it.lastPoint = it.resulttotalfoul.last().total
                                it.resulttotalfoul.clear()
                                it.resulttotalfoul.add(ResultTotalFoul(result = 0, total = it.lastPoint, foul = 0))
                                it.order = 0
                                it.isChoice = false
                            }
                            if (teamList.isNotEmpty()) teamList[0].isChoice = true
                            navController.popBackStack(NaviPath.Teamgame.name, inclusive = false)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown02),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.continue_game), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = White01) }

                // 記録して終了
                Button(
                    onClick = {
                        interstitialHelper.showInterstitial(context) {
                            teamList.forEach { team ->
                                team.members.forEach { m ->
                                    val existing = logList.find { it.player == m.name }
                                    if (existing != null) {
                                        existing.playlog += gameCount
                                        existing.win += m.win
                                        existing.winone += m.winone
                                        existing.pitching += m.pitching
                                        existing.sum += m.sum
                                        existing.zero += m.zero
                                    } else {
                                        logList.add(LogList(player = m.name, playlog = gameCount, win = m.win, winone = m.winone, pitching = m.pitching, sum = m.sum, zero = m.zero))
                                    }
                                }
                            }
                            savePlayerAndroid(context, logList)
                            onResetGame()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.record_and_exit), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = White01) }

                // 記録せず終了
                Button(
                    onClick = {
                        interstitialHelper.showInterstitial(context) {
                            onResetGame()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gray02),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(stringResource(R.string.exit_without_record), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = White01) }
            }

            Box(modifier = Modifier.fillMaxWidth().height(50.dp), contentAlignment = Alignment.Center) {
                AdMobBannerView()
            }
        }
    }
}