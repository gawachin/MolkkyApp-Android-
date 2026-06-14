package com.example.molkky

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.molkky.ui.theme.*

// ゲームViewの丸ボタンのデザイン（モルックのピン）
@Composable
fun CircleButton(number: Int, isSelected: Boolean, action: () -> Unit) {
    val gradationColor = Brush.horizontalGradient(
        colors = listOf(Brown02, Brown01)
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.clickable { action() }
    ) {
        // ピンの下部の影と土台
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.size(width = 55.dp, height = 79.dp))
            Box(modifier = Modifier
                .size(width = 70.dp, height = 13.dp)
                .clip(RoundedCornerShape(50))
                .background(Gray02)
            )
        }
        // ピンの胴体（グラデーション）
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.size(width = 55.dp, height = 27.5.dp))
            Box(modifier = Modifier
                .size(width = 55.dp, height = 55.dp)
                .background(gradationColor)
            )
        }
        // ピンの上面（数字）
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 55.dp, height = 63.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isSelected) Color.Blue else Brown03)
        ) {
            Text(
                text = number.toString(),
                color = Gray01,
                fontSize = 35.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ゲームViewのファウルの3つの丸のデザイン
@Composable
fun FoulCircles(foul: Int) {
    // 画面幅を取得し、SwiftUIの width * 1.5/10 を再現
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val rectWidth = screenWidth * 0.15f

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (foul > 2) {
            repeat(3) {
                Box(modifier = Modifier
                    .width(rectWidth)
                    .height(13.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Foul01)
                )
            }
        } else {
            repeat(3) { index ->
                Box(modifier = Modifier
                    .width(rectWidth)
                    .height(13.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (index < foul) Gray01 else Brown02)
                )
            }
        }
    }
}