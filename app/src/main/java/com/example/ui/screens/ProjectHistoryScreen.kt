package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Photo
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
import com.example.data.model.ExportHistoryItem
import com.example.data.model.Project
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectHistoryScreen(
    viewModel: MainViewModel,
    onLoadProject: (Project) -> Unit,
    onBack: () -> Unit
) {
    val projects by viewModel.projects.collectAsState()
    val exports by viewModel.exports.collectAsState()

    var activeTab by remember { mutableStateOf("Drafts") } // "Drafts" or "Exports"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PROJECT MANAGER & EXPORTS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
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
            // Tab Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberCardBg),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Tab(
                    selected = activeTab == "Drafts",
                    onClick = { activeTab = "Drafts" },
                    text = { Text("ড্রাফট প্রজেক্ট (${projects.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    selectedContentColor = NeonPurple,
                    unselectedContentColor = GrayMuted
                )
                Tab(
                    selected = activeTab == "Exports",
                    onClick = { activeTab = "Exports" },
                    text = { Text("রপ্তানি ফাইল (${exports.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    selectedContentColor = NeonPink,
                    unselectedContentColor = GrayMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Content
            if (activeTab == "Drafts") {
                if (projects.isEmpty()) {
                    EmptyStateComponent(message = "কোনো ড্রাফট প্রজেক্ট নেই। ভিডিও স্টুডিওতে স্ক্রিপ্ট তৈরি করে সেভ করুন।")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(projects) { project ->
                            DraftProjectCard(
                                project = project,
                                onClick = { onLoadProject(project) },
                                onDelete = { viewModel.deleteProject(project) }
                            )
                        }
                    }
                }
            } else {
                if (exports.isEmpty()) {
                    EmptyStateComponent(message = "কোনো রপ্তানি ফাইল নেই। ভিডিও অথবা ফটো স্টুডিও থেকে সেভ বা এক্সপোর্ট করুন।")
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(exports) { export ->
                            ExportHistoryCard(
                                export = export,
                                onDelete = { viewModel.deleteExport(export) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DraftProjectCard(
    project: Project,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(project.updatedAt) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(project.updatedAt))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("project_draft_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    color = WhiteGhost,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ব্যাকগ্রাউন্ড: ${project.backgroundType}",
                    color = GrayMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "পরিবর্তন করা হয়েছে: $dateStr",
                    color = GrayMuted,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Draft", tint = ErrorRed)
            }
        }
    }
}

@Composable
fun ExportHistoryCard(
    export: ExportHistoryItem,
    onDelete: () -> Unit
) {
    val dateStr = remember(export.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(export.timestamp))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (export.fileType == "PHOTO") NeonCyan.copy(alpha = 0.2f) else NeonPink.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (export.fileType == "PHOTO") Icons.Default.Photo else Icons.Default.Movie,
                        contentDescription = null,
                        tint = if (export.fileType == "PHOTO") NeonCyan else NeonPink,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = export.fileName,
                        color = WhiteGhost,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ফাইল টাইপ: ${export.fileType} • ${export.resolution} @ ${export.frameRate}fps",
                        color = GrayMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "রপ্তানি কাল: $dateStr",
                        color = GrayMuted,
                        fontSize = 10.sp
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Export", tint = ErrorRed)
            }
        }
    }
}

@Composable
fun EmptyStateComponent(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = GrayMuted,
                modifier = Modifier.size(60.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                color = GrayMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}
