package com.example.composelearning.ui
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class FileSummary(val name: String, val mime: String, val size: String, val uri: String)
private fun describeFile(context: Context, uri: Uri): FileSummary {
    var name = uri.lastPathSegment ?: "파일"
    var size = "알 수 없음"
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            val n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val z = c.getColumnIndex(OpenableColumns.SIZE)
            if (n >= 0) name = c.getString(n) ?: name
            if (z >= 0 && !c.isNull(z)) size = "${c.getLong(z)} bytes"
        }
    }
    return FileSummary(name, context.contentResolver.getType(uri) ?: "알 수 없는 형식", size, uri.toString())
}

@Composable
fun FileExplorerScreen() {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<FileSummary?>(null) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            selected = describeFile(context, uri)
            preview = try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } } catch (_: Exception) { null }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("페이지 6 - 파일 탐색기", style = MaterialTheme.typography.headlineMedium)
        Text("Android 시스템 파일 선택기에서 기기 또는 클라우드 파일을 선택합니다.")
        Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) { Text("파일 탐색기 열기") }
        selected?.let { f ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("선택한 파일", style = MaterialTheme.typography.titleMedium)
                    Text("파일명: ${f.name}")
                    Text("종류: ${f.mime}")
                    Text("크기: ${f.size}")
                    Text("URI: ${f.uri}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        preview?.let {
            Text("이미지 미리보기", style = MaterialTheme.typography.titleMedium)
            Image(it.asImageBitmap(), contentDescription = "선택한 이미지", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp))
        }
        Text("이미지는 미리보기로 표시합니다. PDF, 동영상 등 다른 파일은 파일명·MIME 형식·크기를 표시합니다. 전체 저장소 권한 없이 사용자가 선택한 URI에 접근합니다.", style = MaterialTheme.typography.bodySmall)
    }
}
