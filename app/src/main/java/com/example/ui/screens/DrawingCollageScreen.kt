package com.example.ui.screens

import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DrawingPoint
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun DrawingCollageScreen(
    viewModel: MainViewModel,
    mode: String, // "drawing" or "collage"
    onBack: () -> Unit
) {
    val points by viewModel.drawingPoints.collectAsState()
    val activeColorHex by viewModel.drawingColor.collectAsState()
    val brushSize by viewModel.brushSize.collectAsState()
    val isEraser by viewModel.isEraserMode.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()

    var collageStyle by remember { mutableStateOf("Classic Grid") }
    val collageLayouts = listOf("Classic Grid", "Magazine Poster", "Freestyle Scrapbook")

    val brushColors = listOf("#8B5CF6", "#06B6D4", "#EC4899", "#10B981", "#F59E0B", "#EF4444", "#FFFFFF", "#000000")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (mode == "drawing") "DRAWING STUDIO" else "COLLAGE MAKER", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (mode == "drawing") {
                        IconButton(onClick = { viewModel.drawingPoints.value = emptyList() }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear Canvas", tint = Color.Red)
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.exportItem(if (mode == "drawing") "PHOTO" else "COLLAGE", "1080p", 0)
                            viewModel.drawingPoints.value = emptyList()
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_art_button")
                    ) {
                        Text("সেভ করুন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
        ) {
            if (mode == "drawing") {
                // DRAWING CANVAS BOARD
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CyberCardBg)
                        .border(1.dp, GrayBorder, RoundedCornerShape(16.dp))
                        .pointerInteropFilter { event ->
                            val color = if (isEraser) "#14141B" else activeColorHex
                            when (event.action) {
                                MotionEvent.ACTION_DOWN -> {
                                    val newPoints = points + DrawingPoint(event.x, event.y, isStart = true, colorHex = color, size = brushSize)
                                    viewModel.drawingPoints.value = newPoints
                                    true
                                }
                                MotionEvent.ACTION_MOVE -> {
                                    val newPoints = points + DrawingPoint(event.x, event.y, colorHex = color, size = brushSize)
                                    viewModel.drawingPoints.value = newPoints
                                    true
                                }
                                else -> false
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        points.forEachIndexed { index, pt ->
                            if (index > 0 && !pt.isStart) {
                                val prev = points[index - 1]
                                drawLine(
                                    color = Color(android.graphics.Color.parseColor(pt.colorHex)),
                                    start = Offset(prev.x, prev.y),
                                    end = Offset(pt.x, pt.y),
                                    strokeWidth = pt.size,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    if (isPremium) {
                        Text(
                            "Infinity Pro Active • No Ads",
                            color = NeonPink.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        )
                    }
                }

                // Drawing Brush controllers
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberCardBgElevated),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ব্রাশ সাইজ (Brush Size)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${brushSize.toInt()}px", color = NeonCyan, fontSize = 12.sp)
                        }
                        Slider(
                            value = brushSize,
                            onValueChange = { viewModel.brushSize.value = it },
                            valueRange = 2f..50f,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("রঙ পছন্দ করুন (Palette)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(brushColors) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                        .border(
                                            width = if (activeColorHex == hex && !isEraser) 3.dp else 1.dp,
                                            color = if (activeColorHex == hex && !isEraser) NeonPurple else GrayBorder,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            viewModel.drawingColor.value = hex
                                            viewModel.isEraserMode.value = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (activeColorHex == hex && !isEraser) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = if (hex == "#FFFFFF") Color.Black else Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Eraser Toggle Button
                        Button(
                            onClick = { viewModel.isEraserMode.value = !isEraser },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isEraser) Color.Red else CyberCardBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("eraser_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEraser) "ইরেজার অন রয়েছে (Eraser ON)" else "ইরেজার ব্যবহার করুন (Use Eraser)")
                        }
                    }
                }
            } else {
                // COLLAGE MAKER SCREEN
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("লেআউট পছন্দ করুন (Choose Layout)", color = WhiteGhost, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(collageLayouts) { style ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (collageStyle == style) NeonPink else CyberCardBg)
                                    .border(1.dp, if (collageStyle == style) Color.White else GrayBorder, RoundedCornerShape(8.dp))
                                    .clickable { collageStyle = style }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(style, color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Collage dynamic layout rendering simulator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CyberCardBg)
                            .border(1.dp, GrayBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        when (collageStyle) {
                            "Classic Grid" -> {
                                // 4 segment layouts with beautiful placeholders
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(listOf(NeonPurple, NeonCyan, NeonPink, WarningYellow)) { color ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(color.copy(alpha = 0.2f))
                                                .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("ফটো যোগ করুন", color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            "Magazine Poster" -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonPurple.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("প্রধান ব্যানার", color = NeonPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(NeonCyan.copy(alpha = 0.2f))
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(NeonPink.copy(alpha = 0.2f))
                                        )
                                    }
                                }
                            }
                            else -> {
                                // Freestyle scrapbook
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .size(110.dp)
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonPurple.copy(alpha = 0.25f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(130.dp)
                                            .align(Alignment.Center)
                                            .padding(12.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonCyan.copy(alpha = 0.25f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(110.dp)
                                            .align(Alignment.BottomEnd)
                                            .padding(12.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonPink.copy(alpha = 0.25f))
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("কোলাজ রেন্ডার করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
