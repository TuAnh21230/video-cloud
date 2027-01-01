package com.example.videoquiz

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

data class QuizVideoItem(
    val id: String,
    val category: String,
    val title: String,
    val videoUrl: String,
    val question: String,
    val options: List<String>,
    val answerIndex: Int
)

private val sampleVideos = listOf(
    QuizVideoItem(
        id = "1",
        category = "Khoa học",
        title = "Hành tinh đỏ",
        videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
        question = "Hành tinh nào được gọi là Hành tinh Đỏ?",
        options = listOf("A. Sao Kim", "B. Sao Hỏa", "C. Sao Mộc"),
        answerIndex = 1
    ),
    QuizVideoItem(
        id = "2",
        category = "Đố vui",
        title = "Nhanh trí mỗi ngày",
        videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
        question = "Tháng nào trong năm có ít ngày nhất?",
        options = listOf("A. Tháng 1", "B. Tháng 2", "C. Tháng 12"),
        answerIndex = 1
    ),
    QuizVideoItem(
        id = "3",
        category = "Lịch sử",
        title = "Khám phá nhanh",
        videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
        question = "Văn Miếu - Quốc Tử Giám nằm ở đâu?",
        options = listOf("A. Huế", "B. TP.HCM", "C. Hà Nội"),
        answerIndex = 2
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F172A)) {
                    VideoQuizScreen()
                }
            }
        }
    }
}

@Composable
fun VideoQuizScreen() {
    val categories = listOf("Tất cả", "Khoa học", "Đố vui", "Lịch sử")
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    val filteredVideos = remember(selectedCategory) {
        if (selectedCategory == "Tất cả") sampleVideos
        else sampleVideos.filter { it.category == selectedCategory }
    }
    var currentVideo by remember(filteredVideos) { mutableStateOf(filteredVideos.first()) }
    var customQuestion by remember(currentVideo) { mutableStateOf(currentVideo.question) }
    var selectedAnswer by remember(currentVideo) { mutableStateOf<Int?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            text = "Video Quiz Studio",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black, RoundedCornerShape(16.dp))
        ) {
            VideoPlayer(
                videoUrl = currentVideo.videoUrl,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xAA000000), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = customQuestion,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                currentVideo.options.forEachIndexed { index, option ->
                    val bgColor = when {
                        selectedAnswer == null -> Color(0x33FFFFFF)
                        index == currentVideo.answerIndex -> Color(0xCC16A34A)
                        index == selectedAnswer -> Color(0xCCDC2626)
                        else -> Color(0x33FFFFFF)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(bgColor, RoundedCornerShape(10.dp))
                            .clickable { selectedAnswer = index }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(text = option, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showEditor = !showEditor },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (showEditor) "Ẩn sửa chữ" else "Sửa câu hỏi")
            }
            OutlinedButton(
                onClick = {
                    val idx = filteredVideos.indexOf(currentVideo)
                    currentVideo = filteredVideos[(idx + 1) % filteredVideos.size]
                    selectedAnswer = null
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Video tiếp theo", color = Color.White)
            }
        }

        if (showEditor) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = customQuestion,
                onValueChange = { customQuestion = it },
                label = { Text("Nội dung câu hỏi đè lên video") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF38BDF8),
                    unfocusedBorderColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun VideoPlayer(videoUrl: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = {
            PlayerView(it).apply {
                player = exoPlayer
                useController = true
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { it.player = exoPlayer },
        modifier = modifier
    )
}
