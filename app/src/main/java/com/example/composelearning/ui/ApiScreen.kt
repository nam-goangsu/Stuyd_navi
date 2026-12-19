package com.example.composelearning.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composelearning.viewmodel.ApiViewModel

@Composable
fun ApiScreen(vm: ApiViewModel = viewModel()) {
    val post by vm.post.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var postId by rememberSaveable { mutableStateOf("1") }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("인터넷 REST API", style = MaterialTheme.typography.headlineMedium)
        Text("JSONPlaceholder에서 게시글을 가져옵니다.")
        OutlinedTextField(
            value = postId,
            onValueChange = { postId = it.filter(Char::isDigit).take(3) },
            label = { Text("게시글 번호 (1~100)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { postId.toIntOrNull()?.let { if (it in 1..100) vm.loadData(it) } },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) { Text("서버 데이터 가져오기") }

        if (loading) CircularProgressIndicator()
        error?.let { Text("오류: $it", color = MaterialTheme.colorScheme.error) }
        post?.let {
            Text("게시글 번호: ${it.id}", style = MaterialTheme.typography.titleMedium)
            Text("제목: ${it.title}")
            Text("내용: ${it.body}")
        }
    }
}
