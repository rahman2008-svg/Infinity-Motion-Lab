package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarConfig
import com.example.ui.MainViewModel
import com.example.ui.components.AvatarRenderer
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarStudioScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val activeAvatar by viewModel.activeAvatarConfig.collectAsState()

    var gender by remember { mutableStateOf(activeAvatar.gender) }
    var skinColor by remember { mutableStateOf(activeAvatar.skinColorHex) }
    var eyeStyle by remember { mutableStateOf(activeAvatar.eyeStyle) }
    var hairStyle by remember { mutableStateOf(activeAvatar.hairStyle) }
    var hairColor by remember { mutableStateOf(activeAvatar.hairColorHex) }
    var clothingStyle by remember { mutableStateOf(activeAvatar.clothingStyle) }
    var clothingColor by remember { mutableStateOf(activeAvatar.clothingColorHex) }
    var accessory by remember { mutableStateOf(activeAvatar.accessory) }
    var accessoryColor by remember { mutableStateOf(activeAvatar.accessoryColorHex) }

    var activeAction by remember { mutableStateOf("Neutral") }
    var isSpeaking by remember { mutableStateOf(false) }
    var isFullBodyView by remember { mutableStateOf(true) } // Default to full body view!
    var activeTab by remember { mutableStateOf(1) } // Default to Asset Library for showcasing 400+ characters!

    // Browse states
    var searchQuery by remember { mutableStateOf("") }
    var selectedEthnicity by remember { mutableStateOf("All") }
    var selectedGenderFilter by remember { mutableStateOf("All") }
    var currentPage by remember { mutableStateOf(0) }
    val pageSize = 12

    val skinPalettes = listOf("#F5C396", "#E8AC7D", "#E59E6E", "#F2D2A9", "#F8D1B4", "#7E5131")
    val hairPalettes = listOf("#1C1C1C", "#3E2723", "#FF4081", "#00E5FF", "#7B1FA2", "#FFEB3B")
    val clothPalettes = listOf("#E0F2F1", "#D32F2F", "#1E293B", "#7B1FA2", "#FF9100", "#4CAF50")

    val hairStylesList = listOf("Short Crop", "Long Flow", "Bangs", "Modern Spikes", "Curly", "Bald")
    val clothingStylesList = listOf("Panjabi", "Saree", "Suit", "Hoodie", "Shirt", "T-shirt")
    val accessoriesList = listOf("None", "Glasses", "Hat", "Earrings", "Watch")
    val eyeStylesList = listOf("Classic", "Cute", "Cool", "Manga")

    val actionsList = listOf("Neutral", "Smile", "Nod", "Wave", "Blink", "Talk", "Jump", "Laugh", "Surprised")

    // Filtered list from the 420-avatar library
    val filteredAvatars = remember(searchQuery, selectedEthnicity, selectedGenderFilter) {
        val library = AvatarConfig.generateFourHundredLibrary()
        library.filter { avatar ->
            val matchesSearch = avatar.name.contains(searchQuery, ignoreCase = true) ||
                                avatar.clothingStyle.contains(searchQuery, ignoreCase = true)
            val matchesGender = when (selectedGenderFilter) {
                "All" -> true
                else -> avatar.gender.equals(selectedGenderFilter, ignoreCase = true)
            }
            val index = avatar.id.removePrefix("lib_char_").toIntOrNull() ?: 0
            val matchesEthnicity = when (selectedEthnicity) {
                "All" -> true
                "South Asian" -> {
                    (index - 1) % 4 == 0 || avatar.id == "abdur_rahman" || avatar.id == "kabir" || avatar.id == "tanvir" || avatar.id == "aisha"
                }
                "Western" -> (index - 1) % 4 == 1
                "African" -> (index - 1) % 4 == 2
                "East Asian" -> (index - 1) % 4 == 3
                else -> true
            }
            matchesSearch && matchesGender && matchesEthnicity
        }
    }

    val totalPages = (filteredAvatars.size + pageSize - 1) / pageSize
    val pagedAvatars = remember(filteredAvatars, currentPage) {
        val start = currentPage * pageSize
        val end = (start + pageSize).coerceAtMost(filteredAvatars.size)
        if (start < filteredAvatars.size) {
            filteredAvatars.subList(start, end)
        } else {
            emptyList()
        }
    }

    // Reset current page when filters change
    LaunchedEffect(searchQuery, selectedEthnicity, selectedGenderFilter) {
        currentPage = 0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AVATAR STUDIO", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            // Upper Preview panel (Avatar Rendering)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .background(CyberCardBg)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Glow / Circle
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(NeonPurple.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )
                )

                // Live avatar rendering with current configs
                AvatarRenderer(
                    config = AvatarConfig(
                        id = activeAvatar.id,
                        name = activeAvatar.name,
                        gender = gender,
                        skinColorHex = skinColor,
                        eyeStyle = eyeStyle,
                        hairStyle = hairStyle,
                        hairColorHex = hairColor,
                        clothingStyle = clothingStyle,
                        clothingColorHex = clothingColor,
                        accessory = accessory,
                        accessoryColorHex = accessoryColor
                    ),
                    action = activeAction,
                    isSpeaking = isSpeaking || activeAction.lowercase() == "talk",
                    isFullBody = isFullBodyView,
                    modifier = Modifier.size(240.dp)
                )

                // Speak & View Toggles Row (Bento style)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // View Toggle (Half vs Full Body)
                    Button(
                        onClick = { isFullBodyView = !isFullBodyView },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFullBodyView) NeonCyan else CyberCardBgElevated,
                            contentColor = if (isFullBodyView) Color.Black else WhiteGhost
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = if (isFullBodyView) "Full Body 🧍" else "Half Body 👤", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Speak Toggle
                    Button(
                        onClick = { isSpeaking = !isSpeaking },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) NeonPink else CyberCardBgElevated
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("avatar_speak_toggle")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isSpeaking) "কথা বলছে" else "কথা বলাও", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Quick Animation Action Controllers
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = CyberCardBgElevated),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("চরিত্র এনিমেশন টেস্ট করুন:", color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(actionsList) { actionItem ->
                            FilterChip(
                                selected = activeAction == actionItem,
                                onClick = { activeAction = actionItem },
                                label = { Text(actionItem, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPurple,
                                    selectedLabelColor = WhiteGhost,
                                    containerColor = CyberCardBg,
                                    labelColor = GrayMuted
                                )
                            )
                        }
                    }
                }
            }

            // Tabs panel switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .background(CyberCardBg, RoundedCornerShape(12.dp))
                    .border(1.dp, GrayBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { activeTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_customize"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == 0) NeonPurple else Color.Transparent,
                        contentColor = if (activeTab == 0) Color.White else GrayMuted
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text("চরিত্র কাস্টমাইজ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { activeTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_browse_library"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTab == 1) NeonPurple else Color.Transparent,
                        contentColor = if (activeTab == 1) Color.White else GrayMuted
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text("৪০০+ ক্যারেক্টার লাইব্রেরি", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Active Tab Content Pane
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (activeTab == 0) {
                    // ==========================================
                    // VIEW A: CUSTOMIZE EDITOR TAB
                    // ==========================================
                    Spacer(modifier = Modifier.height(8.dp))

                    // Gender Selection
                    Text("চরিত্রের ধরণ (Gender)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Male", "Female", "Kids").forEach { item ->
                            Button(
                                onClick = { gender = item },
                                colors = ButtonDefaults.buttonColors(containerColor = if (gender == item) NeonPurple else CyberCardBg),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(item, fontSize = 11.sp)
                            }
                        }
                    }

                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Skin Color Palettes
                    Text("গায়ের রঙ (Skin Color)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(skinPalettes) { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(
                                        width = if (skinColor == hex) 3.dp else 1.dp,
                                        color = if (skinColor == hex) NeonCyan else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { skinColor = hex }
                            )
                        }
                    }

                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Hair Styles Selection
                    Text("চুলের স্টাইল (Hair Style)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hairStylesList) { hair ->
                            Button(
                                onClick = { hairStyle = hair },
                                colors = ButtonDefaults.buttonColors(containerColor = if (hairStyle == hair) SuccessGreen else CyberCardBg),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(hair, fontSize = 11.sp)
                            }
                        }
                    }

                    // Hair Color Palettes
                    Text("চুলের রঙ (Hair Color)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(hairPalettes) { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(
                                        width = if (hairColor == hex) 3.dp else 1.dp,
                                        color = if (hairColor == hex) NeonCyan else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { hairColor = hex }
                            )
                        }
                    }

                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Clothing Style
                    Text("পোশাকের স্টাইল (Clothing Style)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(clothingStylesList) { styleItem ->
                            Button(
                                onClick = { clothingStyle = styleItem },
                                colors = ButtonDefaults.buttonColors(containerColor = if (clothingStyle == styleItem) SuccessGreen else CyberCardBg),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(styleItem, fontSize = 11.sp)
                            }
                        }
                    }

                    // Clothing Color Palettes
                    Text("পোশাকের রঙ (Clothing Color)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(clothPalettes) { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(
                                        width = if (clothingColor == hex) 3.dp else 1.dp,
                                        color = if (clothingColor == hex) NeonCyan else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { clothingColor = hex }
                            )
                        }
                    }

                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Accessories Selection
                    Text("অ্যাক্সেসরিজ (Accessories)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accessoriesList) { acc ->
                            Button(
                                onClick = { accessory = acc },
                                colors = ButtonDefaults.buttonColors(containerColor = if (accessory == acc) SuccessGreen else CyberCardBg),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(acc, fontSize = 11.sp)
                            }
                        }
                    }

                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 10.dp))

                    // Eye Styles
                    Text("চোখের স্টাইল (Eye Style)", color = WhiteGhost, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(eyeStylesList) { eye ->
                            Button(
                                onClick = { eyeStyle = eye },
                                colors = ButtonDefaults.buttonColors(containerColor = if (eyeStyle == eye) SuccessGreen else CyberCardBg),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(eye, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                } else {
                    // ==========================================
                    // VIEW B: 400+ HYPER-REALISTIC ASSET LIBRARY
                    // ==========================================
                    Spacer(modifier = Modifier.height(8.dp))

                    // Interactive Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        placeholder = { Text("নাম অথবা স্টাইল দিয়ে খুঁজুন...", color = GrayMuted, fontSize = 12.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = GrayMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GrayBorder,
                            focusedContainerColor = CyberCardBgElevated,
                            unfocusedContainerColor = CyberCardBg,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Ethnicity Filters Row
                    Text("ভৌগলিক পরিচয় (Ethnicity/Region):", color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val ethnicities = listOf("All", "South Asian", "Western", "African", "East Asian")
                    LazyRow(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ethnicities) { eth ->
                            FilterChip(
                                selected = selectedEthnicity == eth,
                                onClick = { selectedEthnicity = eth },
                                label = { Text(eth, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = CyberCardBg,
                                    labelColor = WhiteGhost
                                )
                            )
                        }
                    }

                    // Gender Quick Filters Row
                    Text("চরিত্রের ধরণ (Gender Profile):", color = WhiteGhost, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    val genders = listOf("All", "Male", "Female", "Kids")
                    LazyRow(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(genders) { gen ->
                            FilterChip(
                                selected = selectedGenderFilter == gen,
                                onClick = { selectedGenderFilter = gen },
                                label = { Text(gen, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPink,
                                    selectedLabelColor = Color.White,
                                    containerColor = CyberCardBg,
                                    labelColor = WhiteGhost
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Matches Count Badge
                    Text(
                        text = "মোট পাওয়া গেছে: ${filteredAvatars.size} ক্যারেক্টার",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Paginated 2-column Bento Grid of characters
                    if (pagedAvatars.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("দুঃখিত, কোনো মিল খুঁজে পাওয়া যায়নি!", color = GrayMuted, fontSize = 12.sp)
                        }
                    } else {
                        pagedAvatars.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { charItem ->
                                    val isCurrentActive = gender == charItem.gender &&
                                            skinColor == charItem.skinColorHex &&
                                            eyeStyle == charItem.eyeStyle &&
                                            hairStyle == charItem.hairStyle &&
                                            hairColor == charItem.hairColorHex &&
                                            clothingStyle == charItem.clothingStyle &&
                                            clothingColor == charItem.clothingColorHex &&
                                            accessory == charItem.accessory

                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                // Load selected preset immediately!
                                                gender = charItem.gender
                                                skinColor = charItem.skinColorHex
                                                eyeStyle = charItem.eyeStyle
                                                hairStyle = charItem.hairStyle
                                                hairColor = charItem.hairColorHex
                                                clothingStyle = charItem.clothingStyle
                                                clothingColor = charItem.clothingColorHex
                                                accessory = charItem.accessory
                                                accessoryColor = charItem.accessoryColorHex
                                            }
                                            .border(
                                                width = if (isCurrentActive) 2.dp else 1.dp,
                                                color = if (isCurrentActive) NeonPurple else GrayBorder,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        colors = CardDefaults.cardColors(containerColor = CyberCardBgElevated),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            // Mini custom canvas rendering
                                            AvatarRenderer(
                                                config = charItem,
                                                isFullBody = true, // mini full body thumbnail
                                                modifier = Modifier.size(75.dp)
                                            )
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            Text(
                                                text = charItem.name,
                                                color = if (isCurrentActive) NeonCyan else WhiteGhost,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )

                                            val ethnicityBadge = when {
                                                charItem.id.removePrefix("lib_char_").toIntOrNull()?.let { (it - 1) % 4 == 0 } == true || charItem.id == "abdur_rahman" || charItem.id == "kabir" || charItem.id == "tanvir" || charItem.id == "aisha" -> "South Asian 🇧🇩"
                                                charItem.id.removePrefix("lib_char_").toIntOrNull()?.let { (it - 1) % 4 == 1 } == true -> "Western 🇺🇸"
                                                charItem.id.removePrefix("lib_char_").toIntOrNull()?.let { (it - 1) % 4 == 2 } == true -> "African 🇳🇬"
                                                else -> "East Asian 🇯🇵"
                                            }

                                            Text(
                                                text = ethnicityBadge,
                                                color = NeonPink,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )

                                            Text(
                                                text = "${charItem.gender} • ${charItem.clothingStyle}",
                                                color = GrayMuted,
                                                fontSize = 8.sp
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Futuristic cyberpunk Page Navigator
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { if (currentPage > 0) currentPage-- },
                                enabled = currentPage > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCardBg,
                                    contentColor = WhiteGhost
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("পূর্ববর্তী", fontSize = 10.sp)
                            }

                            Text(
                                text = "পৃষ্ঠা ${currentPage + 1} / $totalPages",
                                color = WhiteGhost,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = { if (currentPage < totalPages - 1) currentPage++ },
                                enabled = currentPage < totalPages - 1,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberCardBg,
                                    contentColor = WhiteGhost
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("পরবর্তী", fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Action Save Button (Common)
                Button(
                    onClick = {
                        // Keep current configuration saved to viewModel
                        viewModel.activeAvatarConfig.value = AvatarConfig(
                            id = activeAvatar.id,
                            name = activeAvatar.name,
                            gender = gender,
                            skinColorHex = skinColor,
                            eyeStyle = eyeStyle,
                            hairStyle = hairStyle,
                            hairColorHex = hairColor,
                            clothingStyle = clothingStyle,
                            clothingColorHex = clothingColor,
                            accessory = accessory,
                            accessoryColorHex = accessoryColor
                        )
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_custom_avatar_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("চরিত্র সংরক্ষণ করুন (Save Avatar)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
