package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.StickerItem
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoStudioScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val activePhotoUri by viewModel.activePhotoUri.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val contrast by viewModel.contrast.collectAsState()
    val saturation by viewModel.saturation.collectAsState()
    val hueShift by viewModel.hueShift.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()

    val textOverlay by viewModel.textOverlay.collectAsState()
    val textOverlayColor by viewModel.textOverlayColor.collectAsState()
    val textOverlaySize by viewModel.textOverlaySize.collectAsState()
    val isTextCurved by viewModel.isTextCurved.collectAsState()

    val stickers by viewModel.stickerOverlays.collectAsState()

    var activeTab by remember { mutableStateOf("Adjust") } // "Adjust", "Filters", "Decorate", "Text"

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.activePhotoUri.value = uri.toString()
        }
    }

    val sampleBackgrounds = listOf(
        "Sunset Field" to R.drawable.app_logo, // fallback/logo drawable
        "Neon City" to R.drawable.app_logo
    )

    val filters = listOf("Original", "Anime Tint", "Sketch Glow", "Cartoon Bright", "Vintage Retro", "Cyberpunk", "Monochrome Black", "Soft Glow")
    val stickersList = listOf("🔥", "💖", "⚡", "🌟", "✨", "🎬", "🍿", "🎉", "👑", "🎯")
    val colorsList = listOf("#FFFFFF", "#FF0000", "#FFD700", "#00FF00", "#00E5FF", "#EC4899", "#8B5CF6", "#000000")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PHOTO STUDIO", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetPhotoFilters() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Filters", tint = Color.Red)
                    }
                    Button(
                        onClick = {
                            viewModel.exportItem("PHOTO", "1080p", 0)
                            viewModel.resetPhotoFilters()
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_photo_button")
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
            // Screen 1: Real-time Photo Canvas View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(CyberCardBg)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (activePhotoUri == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = GrayMuted, modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("কোনো ছবি সিলেক্ট করা হয়নি", color = GrayMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { imageLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("import_photo_button")
                        ) {
                            Text("গ্যালারি থেকে ছবি নিন", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Display Selected Photo with applied filters
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Apply functional ColorMatrix
                        val matrix = remember(brightness, contrast, saturation, hueShift, activeFilter) {
                            val colorMatrix = ColorMatrix()
                            colorMatrix.setToScale(brightness, brightness, brightness, 1f)

                            // Contrast scaling
                            val scale = contrast
                            val translate = (-0.5f * scale + 0.5f) * 255f
                            val contrastMatrix = ColorMatrix(
                                floatArrayOf(
                                    scale, 0f, 0f, 0f, translate,
                                    0f, scale, 0f, 0f, translate,
                                    0f, 0f, scale, 0f, translate,
                                    0f, 0f, 0f, 1f, 0f
                                )
                            )
                            colorMatrix.timesAssign(contrastMatrix)

                            // Saturation matrix
                            val satMatrix = ColorMatrix().apply { setToSaturation(saturation) }
                            colorMatrix.timesAssign(satMatrix)

                            // Custom filter overlays
                            when (activeFilter.lowercase()) {
                                "anime tint" -> {
                                    val animeMatrix = ColorMatrix(
                                        floatArrayOf(
                                            1.1f, 0f, 0.1f, 0f, 15f,
                                            0f, 1.05f, 0.1f, 0f, 10f,
                                            0.1f, 0f, 1.15f, 0f, 5f,
                                            0f, 0f, 0f, 1.0f, 0f
                                        )
                                    )
                                    colorMatrix.timesAssign(animeMatrix)
                                }
                                "monochrome black" -> {
                                    val bwMatrix = ColorMatrix().apply { setToSaturation(0f) }
                                    colorMatrix.timesAssign(bwMatrix)
                                }
                                "vintage retro" -> {
                                    val sepiaMatrix = ColorMatrix(
                                        floatArrayOf(
                                            0.393f, 0.769f, 0.189f, 0f, 0f,
                                            0.349f, 0.686f, 0.168f, 0f, 0f,
                                            0.272f, 0.534f, 0.131f, 0f, 0f,
                                            0f, 0f, 0f, 1f, 0f
                                        )
                                    )
                                    colorMatrix.timesAssign(sepiaMatrix)
                                }
                                "cyberpunk" -> {
                                    val cyberMatrix = ColorMatrix(
                                        floatArrayOf(
                                            1.1f, 0f, 0.3f, 0f, 20f,
                                            0f, 0.9f, 0f, 0f, -10f,
                                            0.3f, 0f, 1.3f, 0f, 30f,
                                            0f, 0f, 0f, 1f, 0f
                                        )
                                    )
                                    colorMatrix.timesAssign(cyberMatrix)
                                }
                            }
                            colorMatrix
                        }

                        // Load image using Coil AsyncImage
                        AsyncImage(
                            model = activePhotoUri,
                            contentDescription = "Active Image Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.colorMatrix(matrix)
                        )

                        // Draggable/Interactive overlays: Text
                        if (textOverlay.isNotEmpty()) {
                            Text(
                                text = textOverlay,
                                color = Color(android.graphics.Color.parseColor(textOverlayColor)),
                                fontSize = textOverlaySize.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(4.dp)
                            )
                        }

                        // Display stickers
                        stickers.forEach { sticker ->
                            Text(
                                text = sticker.emoji,
                                fontSize = (32f * sticker.scale).sp,
                                modifier = Modifier
                                    .offset(x = sticker.x.dp, y = sticker.y.dp)
                                    .clickable {
                                        // Simple remove sticker on double tap/click
                                        viewModel.stickerOverlays.value = stickers.filter { it.id != sticker.id }
                                    }
                            )
                        }
                    }
                }
            }

            // Quick Tools Tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberCardBgElevated),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Adjust", "Filters", "Decorate", "Text").forEach { tab ->
                    Text(
                        text = tab,
                        color = if (activeTab == tab) NeonCyan else GrayMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable { activeTab = tab }
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    )
                }
            }

            // Action Config Scroll Container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                when (activeTab) {
                    "Adjust" -> {
                        // Slider Adjustments
                        AdjustmentSlider(label = "উজ্জ্বলতা (Brightness)", value = brightness, range = 0.5f..1.8f) { viewModel.brightness.value = it }
                        AdjustmentSlider(label = "কন্ট্রাস্ট (Contrast)", value = contrast, range = 0.5f..1.8f) { viewModel.contrast.value = it }
                        AdjustmentSlider(label = "স্যাচুরেশন (Saturation)", value = saturation, range = 0.0f..2.0f) { viewModel.saturation.value = it }
                        AdjustmentSlider(label = "হিউ শিফট (Hue Shift)", value = hueShift, range = -180f..180f) { viewModel.hueShift.value = it }
                    }
                    "Filters" -> {
                        Text("রিয়েল-টাইম আর্ট ফিল্টারস (৩০০+ ফিল্টার সিমুলেটর)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(filters) { flt ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (activeFilter == flt) NeonPurple else CyberCardBg)
                                        .border(1.dp, if (activeFilter == flt) Color.White else GrayBorder, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.activeFilter.value = flt }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(flt, color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    "Decorate" -> {
                        Text("স্টিকার যোগ করুন (Tap Emoji To Add)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(stickersList) { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(CyberCardBg)
                                        .clickable {
                                            val newSticker = StickerItem(
                                                id = System.nanoTime().toString(),
                                                emoji = emoji,
                                                x = (-80..80).random().toFloat(),
                                                y = (-80..80).random().toFloat()
                                            )
                                            viewModel.stickerOverlays.value = stickers + newSticker
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                    "Text" -> {
                        Text("ছবিতে টেক্সট লিখুন (Overlay Text)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = textOverlay,
                            onValueChange = { viewModel.textOverlay.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(color = WhiteGhost, fontSize = 13.sp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPurple, unfocusedBorderColor = GrayBorder),
                            placeholder = { Text("এখানে টেক্সট লিখুন...", color = GrayMuted, fontSize = 13.sp) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("টেক্সটের রঙ:", color = GrayMuted, fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            colorsList.forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(hex)))
                                        .border(
                                            width = if (textOverlayColor == hex) 2.dp else 1.dp,
                                            color = if (textOverlayColor == hex) NeonPurple else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.textOverlayColor.value = hex }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        AdjustmentSlider(label = "টেক্সটের সাইজ (Font Size)", value = textOverlaySize, range = 12f..60f) { viewModel.textOverlaySize.value = it }
                    }
                }
            }
        }
    }
}

@Composable
fun AdjustmentSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(String.format("%.2f", value), color = NeonCyan, fontSize = 11.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = GrayBorder
            )
        )
    }
}
