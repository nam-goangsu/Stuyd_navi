package com.example.composelearning.ui
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.BufferedReader
import java.io.InputStreamReader

private data class PickedFile(val name: String, val mime: String, val size: String, val text: String)

private fun metadata(context: Context, uri: Uri): Triple<String, String, String> {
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
    return Triple(name, context.contentResolver.getType(uri) ?: "알 수 없는 형식", size)
}

private fun videoDescription(context: Context, uri: Uri): String {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH) ?: "?"
        val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT) ?: "?"
        "동영상 메타데이터\\n재생 시간: ${ms?.div(1000) ?: "알 수 없음"}초\\n해상도: $w x $h"
    } catch (e: Exception) { "동영상 정보 읽기 실패: ${e.localizedMessage}" }
    finally { retriever.release() }
}

private fun contentText(context: Context, uri: Uri, mime: String): String = try {
    when {
        mime.startsWith("text/") -> context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText().take(12000) }
        } ?: "파일을 열 수 없습니다."
        mime == "application/pdf" -> "PDF 파일을 선택했습니다. 파일 정보는 표시하지만 PDF 본문 추출은 별도 PDF 라이브러리가 필요합니다."
        mime.startsWith("video/") -> videoDescription(context, uri)
        else -> "파일 정보는 가져왔습니다. 이 파일 형식의 본문 텍스트는 표시하지 않습니다."
    }
} catch (e: Exception) { "파일 읽기 오류: ${e.localizedMessage}" }

@Composable
fun ExternalFilesScreen() {
    val context = LocalContext.current
    var picked by remember { mutableStateOf<PickedFile?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            val (name, mime, size) = metadata(context, uri)
            picked = PickedFile(name, mime, size, contentText(context, uri, mime))
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("페이지 4 - 외부 앱 파일 연동", style = MaterialTheme.typography.headlineMedium)
        Text("파일 앱, 클라우드 드라이브 등 외부 앱이 제공하는 문서와 동영상을 선택합니다.")
        Button(onClick = { launcher.launch(arrayOf("text/*", "application/pdf", "video/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("문서 / 동영상 선택")
        }
        OutlinedButton(onClick = { launcher.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("모든 파일 형식에서 선택")
        }
        picked?.let { f ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("가져온 파일", style = MaterialTheme.typography.titleMedium)
                    Text("파일명: ${f.name}")
                    Text("형식: ${f.mime}")
                    Text("크기: ${f.size}")
                    Text("내용 / 메타데이터", style = MaterialTheme.typography.titleSmall)
                    Text(f.text)
                }
            }
        }
        Text("텍스트 파일은 UTF-8 본문 최대 12,000자, PDF는 파일 정보, 동영상은 길이와 해상도를 표시합니다. 동영상 음성의 텍스트 변환에는 별도 음성 인식 기능이 필요합니다.", style = MaterialTheme.typography.bodySmall)
    }
}
