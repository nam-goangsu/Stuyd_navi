package com.example.composelearning.ui

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File

private fun saveImage(context: android.content.Context, bitmap: Bitmap): Boolean {
    val values = ContentValues().apply {
        put(
            MediaStore.Images.Media.DISPLAY_NAME,
            "ComposeLearning_${System.currentTimeMillis()}.jpg"
        )
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= 29) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ComposeLearning")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return false
    return try {
        context.contentResolver.openOutputStream(uri)?.use {
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it))
        } ?: error("저장 스트림을 열 수 없습니다.")
        if (Build.VERSION.SDK_INT >= 29) {
            context.contentResolver.update(
                uri,
                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                null,
                null
            )
        }
        true
    } catch (_: Exception) {
        context.contentResolver.delete(uri, null, null)
        false
    }
}

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var status by rememberSaveable { mutableStateOf("카메라로 촬영하면 미리보기가 표시됩니다.") }
    val camera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { result ->
            bitmap = result
            status = if (result == null) "촬영이 취소되었습니다." else "촬영 완료. 저장 여부를 선택하세요."
        }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("페이지 5 - 카메라 촬영", style = MaterialTheme.typography.headlineMedium)
        Button(
            onClick = { camera.launch(null) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("카메라 실행 및 촬영") }


        bitmap?.let { photo ->
            Image(
                photo.asImageBitmap(),
                contentDescription = "촬영 사진 미리보기",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            )
            Text("이 사진을 갤러리에 저장할까요?")
            Button(onClick = {
                val ok = saveImage(context, photo)
                status = if (ok) "Pictures/ComposeLearning에 저장했습니다." else "저장에 실패했습니다."
                Toast.makeText(context, status, Toast.LENGTH_LONG).show()
                if (ok) bitmap = null
            }, modifier = Modifier.fillMaxWidth()) { Text("사진 저장") }
            OutlinedButton(
                onClick = { bitmap = null; status = "저장하지 않고 취소했습니다." },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("저장하지 않고 취소")
            }
        }
        Text(status,
                Modifier.padding(top = 10.dp))
        Text(
            "기본 카메라 앱의 미리보기 Bitmap을 저장하는 학습용 구현입니다. 고해상도 원본 촬영은 FileProvider와 TakePicture 방식으로 확장할 수 있습니다.",
            Modifier.padding(bottom =  10.dp),
            style = MaterialTheme.typography.bodySmall

        )

        Button(
            onClick = { camera.launch(null) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("고 해상도 카메라 실행 및 촬영") }
    }
}

@Composable
fun CameraScreen1() {

    val context = LocalContext.current

    var photoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var previewBitmap by remember {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }

    var status by remember {
        mutableStateOf("사진을 촬영해 주세요.")
    }

    // 임시 사진 파일 생성
    fun createPhotoUri(): Uri {

        val directory = File(
            context.cacheDir,
            "camera"
        )

        if (!directory.exists()) {
            directory.mkdirs()
        }

        val photoFile = File(
            directory,
            "photo_${System.currentTimeMillis()}.jpg"
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    // 고해상도 카메라 실행 결과
    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->

            if (success) {

                photoUri?.let { uri ->

                    val bitmap =
                        context.contentResolver
                            .openInputStream(uri)
                            ?.use {
                                BitmapFactory.decodeStream(it)
                            }

                    previewBitmap = bitmap

                    status = "촬영 완료. 저장 여부를 선택하세요."
                }

            } else {

                status = "촬영이 취소되었습니다."
            }
        }

    // 카메라 실행
    fun takePhoto() {

        val uri = createPhotoUri()

        photoUri = uri

        cameraLauncher.launch(uri)
    }

    // 갤러리에 원본 사진 저장
    fun savePhoto() {

        val sourceUri = photoUri ?: return

        try {

            val values = ContentValues().apply {

                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    "Photo_${System.currentTimeMillis()}.jpg"
                )

                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/jpeg"
                )

                if (Build.VERSION.SDK_INT >= 29) {

                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "Pictures/MyCamera"
                    )

                    put(
                        MediaStore.Images.Media.IS_PENDING,
                        1
                    )
                }
            }

            val destinationUri =
                context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                )

            if (destinationUri == null) {
                status = "저장 위치 생성 실패"
                return
            }

            context.contentResolver.openInputStream(sourceUri)
                ?.use { input ->

                    context.contentResolver
                        .openOutputStream(destinationUri)
                        ?.use { output ->

                            input.copyTo(output)
                        }
                } ?: throw Exception("사진 파일 읽기 실패")

            if (Build.VERSION.SDK_INT >= 29) {

                val updateValues = ContentValues().apply {
                    put(
                        MediaStore.Images.Media.IS_PENDING,
                        0
                    )
                }

                context.contentResolver.update(
                    destinationUri,
                    updateValues,
                    null,
                    null
                )
            }

            status = "갤러리에 원본 사진 저장 완료"

            previewBitmap = null

            photoUri?.let {
                File(it.path ?: "").delete()
            }

            photoUri = null

        } catch (e: Exception) {

            status = "저장 실패: ${e.message}"
        }
    }

    // 촬영 취소
    fun cancelPhoto() {

        photoUri?.let { uri ->

            val path = File(
                context.cacheDir,
                "camera"
            )

            path.listFiles()?.forEach {
                if (it.name.startsWith("photo_")) {
                    // 현재 촬영 파일만 삭제하도록 실제 파일 경로 확인
                    val current = File(
                        context.cacheDir,
                        "camera/${it.name}"
                    )
                    if (current.exists()) current.delete()
                }
            }
        }

        previewBitmap = null
        photoUri = null

        status = "촬영 사진을 취소했습니다."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "고해상도 카메라 촬영",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = { takePhoto() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("카메라 촬영")
        }

        previewBitmap?.let { bitmap ->

            Text(
                "촬영 이미지 미리보기",
                style = MaterialTheme.typography.titleMedium
            )

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "촬영 사진",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp)
            )

            Text("사진을 저장하시겠습니까?")

            Button(
                onClick = { savePhoto() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("사진 저장")
            }

            OutlinedButton(
                onClick = { cancelPhoto() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("취소")
            }
        }

        Text(status)
    }
}