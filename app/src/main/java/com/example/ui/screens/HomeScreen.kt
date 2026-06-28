package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val isPremium by viewModel.isPremium.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val exports by viewModel.exports.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Infinity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = WhiteGhost
                            )
                            Text(
                                text = "MOTION LAB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = BentoPurple
                            )
                        }
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BentoPurpleLight)
                            .border(1.5.dp, Color.White, CircleShape)
                            .clickable { viewModel.togglePremium() }
                            .testTag("premium_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPremium) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Premium Activated",
                                tint = BentoPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "IM",
                                color = BentoPurpleDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CyberDarkBg,
                    titleContentColor = WhiteGhost
                )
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            
            // Hero Block: Avatar Studio (col-span-4, row-span-2 style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BentoBlueLight)
                    .clickable { onNavigate("avatar_studio") }
                    .testTag("avatar_studio")
                    .padding(20.dp)
            ) {
                // Background artistic shapes
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 24.dp)
                        .clip(CircleShape)
                        .background(BentoBlueMedium.copy(alpha = 0.1f))
                )
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-8).dp, y = 8.dp)
                        .border(4.dp, BentoBlueMedium.copy(alpha = 0.1f), CircleShape)
                )

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoBlueMedium)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "CORE STUDIO",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Avatar Studio",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = 28.sp,
                            color = BentoBlueDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "কাস্টম কার্টুন চরিত্র তৈরি করুন (Custom Characters)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoBlueMedium
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                          text = "Launch Studio",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = Color.White,
                          modifier = Modifier
                              .clip(RoundedCornerShape(10.dp))
                              .background(BentoBlueMedium)
                              .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Row 2: Video Studio (Video Lab) & Photo Studio Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Video Studio Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(155.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoPurpleLight)
                        .clickable { onNavigate("video_studio") }
                        .testTag("video_studio")
                        .padding(16.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoPurpleDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MovieFilter,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Video Lab",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPurpleDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "মাল্টি-লেয়ার টাইমলাইন স্ক্রিপ্ট মেকার",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoTextMuted,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }

                // Photo Studio Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(155.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoPhotoBg)
                        .border(1.dp, BentoPurpleLight, RoundedCornerShape(24.dp))
                        .clickable { onNavigate("photo_studio") }
                        .testTag("photo_studio")
                        .padding(16.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Camera,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Photo Studio",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPurpleDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "৩০০+ রিয়েল-টাইম ফিল্টার ও ইফেক্ট",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoTextMuted,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }

            // Row 3: Drawing / Brush & Collage Maker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drawing / Brush Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoRedLight)
                        .clickable { onNavigate("drawing_studio") }
                        .testTag("drawing_studio")
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoRedDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brush,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Drawing",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoRedDark
                            )
                            Text(
                                text = "আর্ট ও স্কেচপ্যাড",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoRedDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Collage Maker Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoGreenLight)
                        .clickable { onNavigate("collage_maker") }
                        .testTag("collage_maker")
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BentoGreenDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dashboard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Collage Maker",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoGreenDark
                            )
                            Text(
                                text = "মাল্টি ফটো কোলাজ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoGreenDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Row 4: Small tools & Go Pro Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Projects / Exports (col-span-1)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                        .clickable { onNavigate("projects_exports") }
                        .testTag("projects_exports"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Projects",
                            tint = BentoTextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "প্রজেক্ট (${projects.size + exports.size})",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextDark
                        )
                    }
                }

                // Stats/Info (col-span-1)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, BentoBorder, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "১৫০০+",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = BentoPurple
                        )
                        Text(
                            text = "এসেটস লাইব্রেরি",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoTextMuted
                        )
                    }
                }

                // Go Pro / Premium Banner (col-span-2)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoYellowLight)
                        .clickable { viewModel.togglePremium() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isPremium) "Infinity PRO" else "Go Pro Premium",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoYellowDark
                            )
                            Text(
                                text = if (isPremium) "অ্যাক্টিভেটেড • আনলিমিটেড" else "৪কে এক্সপোর্ট ও নো ওয়াটারমার্ক",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoYellowDark.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = BentoYellowDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Row 5: About Developer & Company full-width bento card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BentoPurpleLight)
                    .border(1.dp, BentoPurple, RoundedCornerShape(24.dp))
                    .clickable { onNavigate("about") }
                    .testTag("about_developer_card")
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "About Developer & Company",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoPurpleDark
                            )
                            Text(
                                text = "Prince AR Abdur Rahman • NexVora Lab's",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "View Profile",
                        tint = BentoPurpleDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
