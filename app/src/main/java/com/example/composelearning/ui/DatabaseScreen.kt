package com.example.composelearning.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composelearning.data.database.UserEntity
import com.example.composelearning.viewmodel.DatabaseViewModel

@Composable
fun DatabaseScreen(vm: DatabaseViewModel = viewModel()) {
    val users by vm.users.collectAsState()
    var inputName by rememberSaveable { mutableStateOf("") }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }
    var editName by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("SQLite 데이터 관리", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = inputName,
            onValueChange = { inputName = it },
            label = { Text("사용자 이름") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                vm.insert(inputName)
                inputName = ""
            },
            enabled = inputName.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("데이터 추가") }
        OutlinedButton(
            onClick = vm::deleteAll,
            enabled = users.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("전체 삭제") }

        Text("저장된 데이터: ${users.size}개", style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(users, key = { it.id }) { user ->
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("번호: ${user.id}")
                    Text("이름: ${user.name}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            editingUser = user
                            editName = user.name
                        }) { Text("수정") }
                        OutlinedButton(onClick = { vm.delete(user) }) { Text("삭제") }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    editingUser?.let { user ->
        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("사용자 이름 수정") },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("새 이름") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.update(user, editName)
                    editingUser = null
                }, enabled = editName.isNotBlank()) { Text("저장") }
            },
            dismissButton = {
                TextButton(onClick = { editingUser = null }) { Text("취소") }
            }
        )
    }
}
