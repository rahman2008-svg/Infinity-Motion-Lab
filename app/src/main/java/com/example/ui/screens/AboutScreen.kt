package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "ABOUT DEVELOPER", 
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold, 
                            letterSpacing = 1.sp
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = WhiteGhost
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Profile Card (Developer Info)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar profile badge
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(BentoPurpleLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = null,
                            tint = BentoPurple,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "Prince AR Abdur Rahman",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = BentoTextDark,
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = "Independent App Developer",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoPurple,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Text(
                        text = "Independent App Developer passionate about building modern Android applications, productivity tools, AI-powered experiences, media players, educational apps, and next-generation digital products.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoTextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            // Quick Interactive Contacts (WhatsApp, Facebook, Instagram)
            Text(
                text = "Connect & Chat",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BentoTextDark,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // WhatsApp Contact 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoGreenLight)
                        .clickable { openWhatsApp(context, "01707424006") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp",
                            tint = BentoGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "WhatsApp 1",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoGreenDark
                            )
                            Text(
                                text = "01707424006",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoGreenDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // WhatsApp Contact 2
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoGreenLight)
                        .clickable { openWhatsApp(context, "01796951709") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp 2",
                            tint = BentoGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "WhatsApp 2",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoGreenDark
                            )
                            Text(
                                text = "01796951709",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoGreenDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Facebook
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoBlueLight)
                        .clickable { openUrl(context, "https://www.facebook.com/share/1BNn32qoJo/") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Facebook",
                            tint = BentoBlueMedium,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Facebook",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoBlueDark
                            )
                            Text(
                                text = "Abdur Rahman",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoBlueMedium
                            )
                        }
                    }
                }

                // Instagram
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BentoRedLight)
                        .clickable { openUrl(context, "https://www.instagram.com/ur___abdur____rahman__2008") }
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Instagram",
                            tint = BentoRedDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Instagram",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoRedDark
                            )
                            Text(
                                text = "ur___abdur____rahman__2008",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoRedDark.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // About Company Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberCardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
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
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "About Company",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = BentoTextDark
                            )
                            Text(
                                text = "NexVora Lab's Ofc",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "NexVora Lab's Ofc focuses on creating innovative Android applications designed to improve productivity, entertainment, learning, and digital experiences.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoTextMuted,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BentoYellowLight)
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Our Mission",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BentoYellowDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Build fast, beautiful, privacy-friendly, and user-focused applications accessible to everyone.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = BentoYellowDark.copy(alpha = 0.9f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Technical Information & Credits Bento-Style Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = CyberCardBgElevated),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Technical Information",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("App Version", fontSize = 11.sp, color = BentoTextMuted, fontWeight = FontWeight.Medium)
                        Text("1.0.0", fontSize = 11.sp, color = BentoTextDark, fontWeight = FontWeight.Bold)
                    }

                    Divider(color = GrayBorder, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Credits & Rights",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BentoTextDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Developed By", fontSize = 11.sp, color = BentoTextMuted, fontWeight = FontWeight.Medium)
                        Text("Prince AR Abdur Rahman", fontSize = 11.sp, color = BentoTextDark, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Published By", fontSize = 11.sp, color = BentoTextMuted, fontWeight = FontWeight.Medium)
                        Text("NexVora Lab's Ofc", fontSize = 11.sp, color = BentoTextDark, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "© 2026 NexVora Lab's Ofc. All Rights Reserved.",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun openWhatsApp(context: Context, number: String) {
    try {
        val cleanNumber = number.trim().removePrefix("+").removePrefix("0")
        val url = "https://api.whatsapp.com/send?phone=+880$cleanNumber"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "WhatsApp can't be opened.", Toast.LENGTH_SHORT).show()
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open web page.", Toast.LENGTH_SHORT).show()
    }
}
