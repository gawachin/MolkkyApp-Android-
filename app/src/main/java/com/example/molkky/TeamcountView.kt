package com.example.molkky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.molkky.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamcountView(
    navController: NavController,
    onTeamCountSelected: (Int) -> Unit,
    onResetGame: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("STEP2", fontWeight = FontWeight.Bold, color = White01) },
                navigationIcon = {
                    IconButton(onClick = onResetGame) { Icon(Icons.Default.Home, tint = White01, contentDescription = "Home") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Brown02)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().background(Brown04).padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.select_teams),
                color = Gray01,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp).fillMaxWidth(0.7f)
            )

            // 1チーム・2チーム
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TeamCountButton(count = 1, onTeamCountSelected = onTeamCountSelected)
                TeamCountButton(count = 2, onTeamCountSelected = onTeamCountSelected)
            }
            // 3チーム・4チーム
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TeamCountButton(count = 3, onTeamCountSelected = onTeamCountSelected)
                TeamCountButton(count = 4, onTeamCountSelected = onTeamCountSelected)
            }
            // 5チーム・6チーム
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TeamCountButton(count = 5, onTeamCountSelected = onTeamCountSelected)
                TeamCountButton(count = 6, onTeamCountSelected = onTeamCountSelected)
            }
        }
    }
}

@Composable
fun TeamCountButton(count: Int, onTeamCountSelected: (Int) -> Unit) {
    Button(
        onClick = { onTeamCountSelected(count) },
        colors = ButtonDefaults.buttonColors(containerColor = Brown01),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.padding(16.dp).width(150.dp).height(60.dp)
    ) {
        Text(stringResource(R.string.start_team, count), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = White01)
    }
}