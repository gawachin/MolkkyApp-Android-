package com.example.molkky

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.molkky.ui.theme.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.android.gms.ads.MobileAds
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Brown04
                ) {
                    MolkkyApp()
                }
            }
        }
    }
}

// --- 永続化（ローカルストレージ保存・読み込み）用ヘルパー関数 ---
fun savePlayerAndroid(context: Context, log: List<LogList>) {
    val sharedPreferences = context.getSharedPreferences("MolkkyPrefs", Context.MODE_PRIVATE)
    val editor = sharedPreferences.edit()
    val jsonString = Gson().toJson(log)
    editor.putString("logList", jsonString)
    editor.apply()
}

fun loadPlayerAndroid(context: Context): List<LogList> {
    val sharedPreferences = context.getSharedPreferences("MolkkyPrefs", Context.MODE_PRIVATE)
    val jsonString = sharedPreferences.getString("logList", null) ?: return emptyList()
    val type = object : TypeToken<List<LogList>>() {}.type
    return Gson().fromJson(jsonString, type)
}

@Composable
fun MolkkyApp() {
    val navController = rememberNavController()
    val context = LocalContext.current // 端末保存に必要なContextを取得

    var turnCount by remember { mutableStateOf(1) }
    var gameCount by remember { mutableStateOf(1) }
    var teamCount by remember { mutableStateOf(1) }
    var isFoulToggleOn by remember { mutableStateOf(true) }
    var selectionWinPoint by remember { mutableStateOf(6) }
    var selectionOverPoint by remember { mutableStateOf(5) }

    val soloList = remember { mutableStateListOf<SoloList>() }
    val teamList = remember { mutableStateListOf<TeamList>() }

    // ★アプリ起動時に端末から保存データを読み込んでlogListを初期化
    val logList = remember {
        mutableStateListOf<LogList>().apply {
            addAll(loadPlayerAndroid(context))
        }
    }

    val resetGame = {
        turnCount = 1
        gameCount = 1
        teamCount = 1
        isFoulToggleOn = true
        selectionWinPoint = 6
        selectionOverPoint = 5
        soloList.clear()
        teamList.clear()
        navController.popBackStack(NaviPath.Select.name, inclusive = false)
    }

    NavHost(navController = navController, startDestination = NaviPath.Select.name) {

        composable(NaviPath.Select.name) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-5).dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(7, 9, 8).forEach { num -> CircleButton(num, false) {  } } }
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(5, 11, 12, 6).forEach { num -> CircleButton(num, false) {  } } }
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(3, 10, 4).forEach { num -> CircleButton(num, false) {  } } }
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) { listOf(1, 2).forEach { num -> CircleButton(num, false) { } } }
                    Spacer(modifier = Modifier.height(20.dp))
//                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
//                        Button(onClick = { if (turnCount > 1) undoPoint() }, colors = ButtonDefaults.buttonColors(containerColor = Brown02), modifier = Modifier.width(btnWidth).height(50.dp), shape = RoundedCornerShape(10.dp)) { Text(stringResource(R.string.back), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White) }
//                        Button(onClick = { calculateButtonPressed() }, colors = ButtonDefaults.buttonColors(containerColor = Brown01), modifier = Modifier.width(btnWidth).height(50.dp), shape = RoundedCornerShape(10.dp)) { Text(stringResource(R.string.confirm), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White) }
//                    }
                }

                Button(
                    onClick = { navController.navigate(NaviPath.Solo.name) },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown01),
                    modifier = Modifier.size(width = 230.dp, height = 60.dp)
                ) { Text((stringResource(R.string.individual_match)), fontSize = 20.sp, color = White01) }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(NaviPath.Teamcount.name) },
                    colors = ButtonDefaults.buttonColors(containerColor = Brown02),
                    modifier = Modifier.size(width = 230.dp, height = 60.dp)
                ) { Text((stringResource(R.string.team_match)), fontSize = 20.sp, color = White01) }
            }
        }

        composable(NaviPath.Solo.name) {
            SoloView(navController, soloList, logList, onResetGame = { resetGame() })
        }

        composable(NaviPath.Solosetting.name) {
            SolosettingView(
                navController = navController,
                soloList = soloList,
                isFoulToggleOn = isFoulToggleOn,
                onFoulToggleChange = { isFoul -> isFoulToggleOn = isFoul },
                selectionWinPoint = selectionWinPoint,
                onWinPointChange = { point -> selectionWinPoint = point },
                selectionOverPoint = selectionOverPoint,
                onOverPointChange = { point -> selectionOverPoint = point },
                onResetGame = { resetGame() }
            )
        }

        composable(NaviPath.Sologame.name) {
            SologameView(
                navController = navController,
                soloList = soloList,
                turnCount = turnCount,
                onTurnCountChange = { turn -> turnCount = turn },
                gameCount = gameCount,
                isFoulToggleOn = isFoulToggleOn,
                selectionWinPoint = selectionWinPoint,
                selectionOverPoint = selectionOverPoint,
                onResetGame = { resetGame() }
            )
        }

        composable(NaviPath.Soloresult.name) {
            SoloresultView(
                navController = navController,
                soloList = soloList,
                logList = logList,
                gameCount = gameCount,
                onGameCountChange = { count -> gameCount = count },
                onTurnCountChange = { turn -> turnCount = turn },
                onResetGame = { resetGame() }
            )
        }

        // チーム戦: チーム数選択画面
        composable(NaviPath.Teamcount.name) {
            TeamcountView(
                navController = navController,
                onTeamCountSelected = { count ->
                    teamCount = count
                    navController.navigate(NaviPath.Team.name)
                },
                onResetGame = { resetGame() }
            )
        }

        // チーム戦: チーム編成画面
        composable(NaviPath.Team.name) {
            TeamView(
                navController = navController,
                teamCount = teamCount,
                teamList = teamList,
                logList = logList,
                onResetGame = { resetGame() }
            )
        }
        // チーム戦: チーム設定・並び替え画面
        composable(NaviPath.Teamsetting.name) {
            TeamsettingView(
                navController = navController,
                teamList = teamList,
                isFoulToggleOn = isFoulToggleOn,
                onFoulToggleChange = { isFoul -> isFoulToggleOn = isFoul },
                selectionWinPoint = selectionWinPoint,
                onWinPointChange = { point -> selectionWinPoint = point },
                selectionOverPoint = selectionOverPoint,
                onOverPointChange = { point -> selectionOverPoint = point },
                onResetGame = { resetGame() }
            )
        }
        // チーム戦: ゲーム本編画面
        composable(NaviPath.Teamgame.name) {
            TeamgameView(
                navController = navController,
                teamList = teamList,
                turnCount = turnCount,
                onTurnCountChange = { turn -> turnCount = turn },
                gameCount = gameCount,
                isFoulToggleOn = isFoulToggleOn,
                selectionWinPoint = selectionWinPoint,
                selectionOverPoint = selectionOverPoint,
                onResetGame = { resetGame() }
            )
        }
        // チーム戦: 結果画面
        composable(NaviPath.Teamresult.name) {
            TeamresultView(
                navController = navController,
                teamList = teamList,
                logList = logList,
                turnCount = turnCount,
                gameCount = gameCount,
                onGameCountChange = { count -> gameCount = count },
                onTurnCountChange = { turn -> turnCount = turn },
                onResetGame = { resetGame() }
            )
        }
    }
}