package com.example.composelearning.ui
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.composelearning.R

@Composable
fun Page3Screen() {
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("페이지 3 - 이미지 표시", style = MaterialTheme.typography.headlineMedium)
        Text("버튼을 누르면 화면의 절반가량을 이미지로 표시합니다.")
        Button(onClick = { visible = !visible }) { Text(if (visible) "이미지 숨기기" else "이미지 표시") }
        if (visible) {
            Image(
                painterResource(R.drawable.sample_landscape),
                contentDescription = "샘플 풍경 이미지",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f).clip(RoundedCornerShape(16.dp))
            )
        } else {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("이미지가 여기에 표시됩니다.")
            }
        }
    }
}
