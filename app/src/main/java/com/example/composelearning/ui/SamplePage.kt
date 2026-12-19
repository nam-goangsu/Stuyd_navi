package com.example.composelearning.ui

import android.R.attr.onClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.composelearning.navigation.AppScreen

@Composable
fun SamplePage(
    pageNumber: Int,
    title: String,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {


    var count by rememberSaveable { mutableIntStateOf(0) }
    var message by rememberSaveable { mutableStateOf("초기 화면입니다.") }

    val isPage1 = pageNumber == 1
    val targetPageNumber = if (isPage1) 2 else 1
    val movePage = if (isPage1) AppScreen.Page2.route else AppScreen.Page1.route


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {


        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text("버튼 클릭 횟수: $count", style = MaterialTheme.typography.titleLarge)
        Text(message)
        Button(
            onClick = {
                count++
                message = "화면 내부 데이터가 갱신되었습니다."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("화면 내부 갱신") }
        OutlinedButton(
            onClick = {
                count = 0
                message = "초기 상태로 변경되었습니다."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("초기화") }
        Button(
            onClick = { onNavigate(movePage) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("페이지 ${targetPageNumber}로 이동") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("이전 화면")
        }
    }
}
