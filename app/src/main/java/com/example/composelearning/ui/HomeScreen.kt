package com.example.composelearning.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.composelearning.navigation.AppScreen

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Compose 학습 앱", style = MaterialTheme.typography.headlineMedium)
        Text("하단 탭 11개, 화면 간 이동, 상태 갱신, REST API, Room(SQLite) CRUD 예제입니다.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("빠른 이동", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { onNavigate(AppScreen.Page1.route) }, modifier = Modifier.fillMaxWidth()) {
                    Text("페이지 1 열기")
                }
                Button(onClick = { onNavigate(AppScreen.Page5.route) }, modifier = Modifier.fillMaxWidth()) {
                    Text("페이지 5 열기")
                }
                Button(onClick = { onNavigate(AppScreen.Api.route) }, modifier = Modifier.fillMaxWidth()) {
                    Text("인터넷 API 실습")
                }
                Button(onClick = { onNavigate(AppScreen.Database.route) }, modifier = Modifier.fillMaxWidth()) {
                    Text("SQLite 데이터 관리")
                }
            }
        }
    }
}
