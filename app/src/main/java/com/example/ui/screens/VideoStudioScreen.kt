package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarConfig
import com.example.ui.MainViewModel
import com.example.ui.components.AvatarRenderer
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoStudioScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    val scriptText by viewModel.scriptText.collectAsState()
    val scriptLines by viewModel.scriptLines.collectAsState()
    val activeLineIndex by viewModel.activeLineIndex.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val bgType by viewModel.backgroundType.collectAsState()
    val activeAvatar by viewModel.activeAvatarConfig.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()

    val activeLine = if (activeLineIndex >= 0 && activeLineIndex < scriptLines.size) scriptLines[activeLineIndex] else null

    var showSaveDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var projectNameInput by remember { mutableStateOf("") }

    var selectedResolution by remember { mutableStateOf("1080p") }
    var selectedFps by remember { mutableStateOf(30) }
    var selectedFormat by remember { mutableStateOf("MP4") }
    var audioTrack by remember { mutableStateOf("Synthwave Theme") }

    val sceneries = listOf("Green Screen", "Futuristic Neon", "Studio Office", "Cosmic Space", "Village Bangladesh", "Warm Gradient")
    val audioTracks = listOf("Synthwave Theme", "Classical Flute", "Cinematic Beats", "Ambient Calm", "None")

    // Automatic typing or playback runner
    LaunchedEffect(isPlaying, activeLineIndex, scriptLines) {
        if (isPlaying && scriptLines.isNotEmpty()) {
            while (isPlaying && activeLineIndex < scriptLines.size - 1) {
                delay(4500) // Delay per dialog line
                if (isPlaying) {
                    viewModel.activeLineIndex.value = activeLineIndex + 1
                }
            }
            if (activeLineIndex >= scriptLines.size - 1) {
                viewModel.isPlaying.value = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VIDEO STUDIO", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showSaveDialog = true }, modifier = Modifier.testTag("save_draft_button")) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save Project", tint = NeonCyan)
                    }
                    IconButton(onClick = { showExportDialog = true }, modifier = Modifier.testTag("export_studio_button")) {
                        Icon(imageVector = Icons.Default.IosShare, contentDescription = "Export Movie", tint = NeonPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberDarkBg, titleContentColor = WhiteGhost, navigationIconContentColor = WhiteGhost)
            )
        },
        containerColor = CyberDarkBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberDarkBg)
                .verticalScroll(rememberScrollState())
        ) {
            // Screen 1: Playback Canvas Scene
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(getSceneryColorBrush(bgType))
                    .padding(12.dp)
            ) {
                // Background artistic vectors depending on scenery
                RenderSceneryBackgroundDetails(bgType)

                // Characters Row (Draw up to two characters in scene)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Left character (Abdur Rahman/Kabir/Tanvir)
                    val abdurRahmanPreset = AvatarConfig.PRESETS[0]
                    val isLeftSpeaking = activeLine?.speakerId?.lowercase() == "arif" ||
                            activeLine?.speakerId?.lowercase() == "abdur_rahman" ||
                            activeLine?.speakerId?.lowercase() == "rahman" ||
                            activeLine?.speakerId?.lowercase() == "kabir" ||
                            activeLine?.speakerId?.lowercase() == "tanvir"
                    val leftAction = if (isLeftSpeaking) activeLine?.action ?: "Neutral" else "Neutral"
                    AvatarRenderer(
                        config = if (activeAvatar.id == "abdur_rahman") activeAvatar else abdurRahmanPreset,
                        action = leftAction,
                        isSpeaking = isLeftSpeaking,
                        modifier = Modifier
                            .size(170.dp)
                            .align(Alignment.Bottom)
                    )

                    // Right character (Aisha/Nisha)
                    val aishaPreset = AvatarConfig.PRESETS[1]
                    val isRightSpeaking = activeLine?.speakerId?.lowercase() == "nisha" ||
                            activeLine?.speakerId?.lowercase() == "aisha" ||
                            activeLine?.speakerId?.lowercase() == "zara"
                    val rightAction = if (isRightSpeaking) activeLine?.action ?: "Neutral" else "Neutral"
                    AvatarRenderer(
                        config = if (activeAvatar.id == "aisha") activeAvatar else aishaPreset,
                        action = rightAction,
                        isSpeaking = isRightSpeaking,
                        modifier = Modifier
                            .size(170.dp)
                            .align(Alignment.Bottom)
                    )
                }

                // Watermark corner
                if (!isPremium) {
                    Text(
                        text = "Powered by Infinity Motion Lab",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }

                // Floating dialogue box overlay
                if (activeLine != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = activeLine.speakerId.uppercase() + " (${activeLine.action})",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeLine.dialogue,
                                color = WhiteGhost,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Audio Voice Wave procedurally drawn underneath
            VoiceWaveComponent(isSpeaking = isPlaying || activeLineIndex != -1)

            // Playback controls panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberCardBg)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.isPlaying.value = false
                    viewModel.activeLineIndex.value = -1
                }, modifier = Modifier.testTag("reset_button")) {
                    Icon(imageVector = Icons.Default.Replay, contentDescription = "Reset", tint = Color.White)
                }

                IconButton(onClick = {
                    if (activeLineIndex > 0) {
                        viewModel.activeLineIndex.value = activeLineIndex - 1
                    }
                }, enabled = activeLineIndex > 0) {
                    Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = "Prev", tint = if (activeLineIndex > 0) Color.White else Color.Gray)
                }

                Button(
                    onClick = {
                        if (isPlaying) {
                            viewModel.isPlaying.value = false
                        } else {
                            if (scriptLines.isNotEmpty()) {
                                if (activeLineIndex >= scriptLines.size - 1 || activeLineIndex == -1) {
                                    viewModel.activeLineIndex.value = 0
                                }
                                viewModel.isPlaying.value = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("play_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(onClick = {
                    if (scriptLines.isNotEmpty() && activeLineIndex < scriptLines.size - 1) {
                        viewModel.activeLineIndex.value = activeLineIndex + 1
                    }
                }, enabled = scriptLines.isNotEmpty() && activeLineIndex < scriptLines.size - 1) {
                    Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Next", tint = if (scriptLines.isNotEmpty() && activeLineIndex < scriptLines.size - 1) Color.White else Color.Gray)
                }

                IconButton(onClick = { viewModel.isPlaying.value = false }) {
                    Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop", tint = Color.Red)
                }
            }

            // Screen 2: Scripting & Templates Selector
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("স্ক্রিপ্ট এডিটর (Script Builder)", color = WhiteGhost, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "টেমপ্লেট ব্যবহার করুন",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            viewModel.selectPresetScript((0..2).random())
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = scriptText,
                    onValueChange = { viewModel.setScriptText(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("script_input"),
                    textStyle = TextStyle(color = WhiteGhost, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GrayBorder,
                        focusedContainerColor = CyberCardBg,
                        unfocusedContainerColor = CyberCardBg
                    ),
                    placeholder = { Text("abdur_rahman: [Wave] \"আসসালামু আলাইকুম...\"", color = GrayMuted, fontSize = 13.sp) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Screen 3: Scenery Background Selector
                Text("দৃশ্যের পটভূমি (Scenery Background)", color = WhiteGhost, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(sceneries) { scene ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (bgType == scene) NeonPurple else CyberCardBg)
                                .border(1.dp, if (bgType == scene) Color.White else GrayBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.backgroundType.value = scene }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(scene, color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Screen 4: Timeline Simulator Layer View
                Text("মাল্টি-লেয়ার টাইমলাইন (Interactive Timeline)", color = WhiteGhost, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        TimelineRow(layerName = "চরিত্র (Avatars)", active = "Arif & Nisha", color = NeonPurple)
                        TimelineRow(layerName = "সংলাপ (Subtitles)", active = activeLine?.dialogue ?: "কোন সংলাপ নেই", color = NeonCyan)
                        TimelineRow(layerName = "অডিও (Background)", active = audioTrack, color = WarningYellow)
                        TimelineRow(layerName = "রূপান্তর (FX)", active = "Zoom In (Fade)", color = NeonPink)
                    }
                }
            }
        }
    }

    // Save Draft Dialog
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("প্রজেক্ট ড্রাফট সংরক্ষণ করুন", color = WhiteGhost) },
            text = {
                Column {
                    Text("ভবিষ্যতে কাজ করার জন্য একটি সুন্দর নাম দিন।", color = GrayMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = projectNameInput,
                        onValueChange = { projectNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPurple, unfocusedBorderColor = GrayBorder),
                        textStyle = TextStyle(color = WhiteGhost),
                        placeholder = { Text("কৌতুক এনিমেশন", color = GrayMuted) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (projectNameInput.isNotEmpty()) {
                            viewModel.saveProject(projectNameInput)
                            showSaveDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("বাতিল", color = GrayMuted)
                }
            },
            containerColor = CyberCardBgElevated
        )
    }

    // Export Movie Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("রেন্ডার এবং রপ্তানি করুন (Export Movie)", color = WhiteGhost) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("রেন্ডারিং সেটিংস এবং আউটপুট পছন্দ করুন:", color = GrayMuted, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("ভিডিও রেজোলিউশন (Resolution)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("720p", "1080p", "2K", "4K").forEach { res ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedResolution == res) NeonCyan else CyberCardBg)
                                    .clickable { selectedResolution = res }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(res, color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("ফ্রেম রেট (Frame Rate)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(24, 30, 60).forEach { fps ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedFps == fps) NeonPink else CyberCardBg)
                                    .clickable { selectedFps = fps }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$fps FPS", color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("আউটপুট ফরম্যাট (Format)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("MP4", "MOV", "GIF").forEach { fmt ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedFormat == fmt) NeonPurple else CyberCardBg)
                                    .clickable { selectedFormat = fmt }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(fmt, color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.exportItem(selectedFormat, selectedResolution, selectedFps)
                        showExportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                ) {
                    Text("রপ্তানি (Export)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("বাতিল", color = GrayMuted)
                }
            },
            containerColor = CyberCardBgElevated
        )
    }
}

@Composable
fun VoiceWaveComponent(isSpeaking: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing)),
        label = "offset"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(CyberCardBg)
    ) {
        val width = size.width
        val height = size.height
        val midY = height / 2f
        val points = 60
        val step = width / points

        val path = Path()
        path.moveTo(0f, midY)

        for (i in 0..points) {
            val x = i * step
            val amp = if (isSpeaking) {
                // Procedural wave heights
                12f * sin(i * 0.4f + waveOffset) * (sin(i * 0.05f))
            } else {
                1f * sin(i * 0.1f)
            }
            path.lineTo(x, midY + amp)
        }
        drawPath(path, NeonCyan, style = Stroke(width = 4f))
    }
}

@Composable
fun TimelineRow(layerName: String, active: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = layerName,
            color = GrayMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(90.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.15f))
                .border(0.5.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = active,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

fun getSceneryColorBrush(bgType: String): Brush {
    return when (bgType.lowercase()) {
        "green screen" -> Brush.verticalGradient(listOf(Color(0xFF00FF00), Color(0xFF00E600)))
        "futuristic neon" -> Brush.linearGradient(listOf(Color(0xFF0A0214), Color(0xFF1E0B36)))
        "studio office" -> Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
        "cosmic space" -> Brush.radialGradient(listOf(Color(0xFF090D1A), Color(0xFF020408)))
        "village bangladesh" -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1)))
        else -> Brush.linearGradient(listOf(Color(0xFFD946EF), Color(0xFF8B5CF6)))
    }
}

@Composable
fun BoxScope.RenderSceneryBackgroundDetails(bgType: String) {
    when (bgType.lowercase()) {
        "futuristic neon" -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Neon glowing grids
                val cols = 8
                val step = size.width / cols
                for (i in 0..cols) {
                    val x = i * step
                    drawLine(NeonPurple.copy(alpha = 0.3f), start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = 1.5f)
                }
                val rows = 5
                val rStep = size.height / rows
                for (j in 0..rows) {
                    val y = j * rStep
                    drawLine(NeonPurple.copy(alpha = 0.3f), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.5f)
                }
            }
        }
        "cosmic space" -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Sparkling tiny stars
                val list = listOf(
                    Offset(50f, 60f), Offset(350f, 80f), Offset(550f, 40f),
                    Offset(120f, 180f), Offset(280f, 150f), Offset(480f, 220f)
                )
                list.forEach { offset ->
                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 2.5f, center = offset)
                }
            }
        }
        "village bangladesh" -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Green land fields at the bottom
                drawRect(
                    color = Color(0xFF15803D),
                    topLeft = Offset(0f, size.height * 0.72f),
                    size = Size(size.width, size.height * 0.28f)
                )
                // Draw a simple warm orange procedural sun
                drawCircle(Color(0xFFEA580C), radius = 32f, center = Offset(size.width * 0.8f, size.height * 0.38f))
            }
        }
    }
}
