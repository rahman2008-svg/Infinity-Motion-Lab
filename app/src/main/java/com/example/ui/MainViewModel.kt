package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.AvatarConfig
import com.example.data.model.ExportHistoryItem
import com.example.data.model.Project
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File

data class ScriptLine(val speakerId: String, val action: String, val dialogue: String)

data class DrawingPoint(val x: Float, val y: Float, val isStart: Boolean = false, val colorHex: String = "#8B5CF6", val size: Float = 10f)

data class StickerItem(val id: String, val emoji: String, val x: Float, val y: Float, val scale: Float = 1f)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    val projects: StateFlow<List<Project>>
    val exports: StateFlow<List<ExportHistoryItem>>

    // General Premium state
    val isPremium = MutableStateFlow(false)

    // Current Project
    val currentProject = MutableStateFlow<Project?>(null)

    // Script engine playback
    val scriptLines = MutableStateFlow<List<ScriptLine>>(emptyList())
    val activeLineIndex = MutableStateFlow(-1)
    val isPlaying = MutableStateFlow(false)

    // Editor configurations
    val activeAvatarConfig = MutableStateFlow(AvatarConfig.PRESETS[0]) // Arif
    val backgroundType = MutableStateFlow("Futuristic Neon")
    val scriptText = MutableStateFlow("")

    // Photo studio state
    val activePhotoUri = MutableStateFlow<String?>(null) // Local path or template identifier
    val brightness = MutableStateFlow(1.0f)
    val contrast = MutableStateFlow(1.0f)
    val saturation = MutableStateFlow(1.0f)
    val hueShift = MutableStateFlow(0f)
    val activeFilter = MutableStateFlow("Original")
    val manualBgRemoved = MutableStateFlow(false)
    val isBgBrushMode = MutableStateFlow(false)

    // Texts on Photo
    val textOverlay = MutableStateFlow("")
    val textOverlayColor = MutableStateFlow("#8B5CF6")
    val textOverlaySize = MutableStateFlow(24f)
    val isTextCurved = MutableStateFlow(false)

    // Drawing studio state
    val drawingColor = MutableStateFlow("#8B5CF6")
    val brushSize = MutableStateFlow(10f)
    val drawingPoints = MutableStateFlow<List<DrawingPoint>>(emptyList())
    val isEraserMode = MutableStateFlow(false)

    // Stickers overlay
    val stickerOverlays = MutableStateFlow<List<StickerItem>>(emptyList())

    // Collage state
    val collageImages = MutableStateFlow<List<String>>(emptyList())
    val collageLayout = MutableStateFlow("Grid") // "Grid", "Freestyle", "Magazine"

    init {
        val appDatabase = AppDatabase.getDatabase(application)
        repository = AppRepository(appDatabase.appDao())
        projects = repository.allProjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        exports = repository.allExports.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Load standard default script
        setScriptText(
            """arif: [Wave] "আসসালামু আলাইকুম! ইনফিনিটি মোশন ল্যাবে স্বাগতম।"
nisha: [Smile] "ওয়া আলাইকুম আসসালাম! এটি একটি এআই ছাড়া লোকাল মোশন এনিমেশন স্টুডিও।"
arif: [Nod] "এখানে মানুষ কাস্টম স্ক্রিপ্ট লিখে যেকোনো চরিত্র এনিমেট করতে পারবে!"
nisha: [Blink] "হ্যাঁ, আর কোনো এপিআই কি বা ডাটার ঝামেলা ছাড়াই সম্পূর্ণ অফলাইনে চলে!""""
        )
    }

    fun setScriptText(text: String) {
        scriptText.value = text
        parseScript(text)
    }

    private fun parseScript(text: String) {
        val lines = mutableListOf<ScriptLine>()
        text.split("\n").forEach { rawLine ->
            val clean = rawLine.trim()
            if (clean.isNotEmpty() && clean.contains(":")) {
                val firstColon = clean.indexOf(":")
                val speaker = clean.substring(0, firstColon).trim().lowercase()
                val right = clean.substring(firstColon + 1).trim()

                var action = "Neutral"
                var dialogue = right

                if (right.startsWith("[")) {
                    val closeBracket = right.indexOf("]")
                    if (closeBracket != -1) {
                        action = right.substring(1, closeBracket).trim()
                        dialogue = right.substring(closeBracket + 1).trim()
                    }
                }
                // Clean quotes around dialogue
                dialogue = dialogue.replace("\"", "").trim()
                lines.add(ScriptLine(speaker, action, dialogue))
            }
        }
        scriptLines.value = lines
        if (activeLineIndex.value >= lines.size) {
            activeLineIndex.value = -1
        }
    }

    fun selectPresetScript(index: Int) {
        val text = when (index) {
            0 -> """arif: [Wave] "আসসালামু আলাইকুম! ইনফিনিটি মোশন ল্যাবে স্বাগতম।"
nisha: [Smile] "ওয়া আলাইকুম আসসালাম! এটি একটি এআই ছাড়া লোকাল মোশন এনিমেশন স্টুডিও।"
arif: [Nod] "এখানে মানুষ কাস্টম স্ক্রিপ্ট লিখে যেকোনো চরিত্র এনিমেট করতে পারবে!"
nisha: [Blink] "হ্যাঁ, আর কোনো এপিআই কি বা ডাটার ঝামেলা ছাড়াই সম্পূর্ণ অফলাইনে চলে!""""
            1 -> """kabir: [Smile] "জারা, বলতো কোন জিনিস ফ্রিজে রাখলেও গরম থাকে?"
zara: [Surprised] "ফ্রিজে রাখলেও গরম থাকে? কবীর ভাই এটা তো অসম্ভব!"
kabir: [Laugh] "খুব সহজ! উত্তর হলো 'গরম মসলা'!"
zara: [Nod] "হা হা হা! দারুণ কৌতুক কবীর ভাই! সত্যিই বুদ্ধিমান আপনি!""""
            else -> """chiku: [Wave] "হাই ফ্রেন্ডস! আমি চিকু! তোমরা কি আমার সাথে খেলবে?"
zara: [Smile] "হ্যালো চিকু সোনা! অবশ্যই আমরা তোমার সাথে খেলবো।"
chiku: [Jump] "ইয়েই! চলো আমরা সবাই ইনফিনিটি মোশনে নতুন নতুন কার্টুন তৈরি করি!"
arif: [Nod] "অবশ্যই চিকু! চলো শুরু করা যাক।""""
        }
        setScriptText(text)
        activeLineIndex.value = 0
    }

    fun saveProject(name: String) {
        viewModelScope.launch {
            val proj = Project(
                id = currentProject.value?.id ?: 0,
                name = name,
                scriptText = scriptText.value,
                backgroundType = backgroundType.value,
                avatarOneConfigJson = activeAvatarConfig.value.serialize(),
                updatedAt = System.currentTimeMillis()
            )
            val id = repository.insertProject(proj)
            currentProject.value = proj.copy(id = id.toInt())
        }
    }

    fun loadProject(project: Project) {
        currentProject.value = project
        setScriptText(project.scriptText)
        backgroundType.value = project.backgroundType
        if (project.avatarOneConfigJson.isNotEmpty()) {
            activeAvatarConfig.value = AvatarConfig.deserialize(project.avatarOneConfigJson)
        }
        isPlaying.value = false
        activeLineIndex.value = 0
    }

    fun createNewProject() {
        currentProject.value = null
        backgroundType.value = "Futuristic Neon"
        setScriptText(
            """arif: [Wave] "আসসালামু আলাইকুম! একটি নতুন কাস্টম স্ক্রিপ্ট দিয়ে কাজ শুরু করি।"
nisha: [Smile] "দারুণ! নিজের মতো করে স্ক্রিপ্ট সাজিয়ে প্লে বাটন চাপুন।""""
        )
        activeLineIndex.value = 0
        isPlaying.value = false
    }

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (currentProject.value?.id == project.id) {
                currentProject.value = null
            }
        }
    }

    fun exportItem(fileType: String, resolution: String, frameRate: Int) {
        viewModelScope.launch {
            val fileName = "IML_${System.currentTimeMillis()}.${if (fileType == "PHOTO") "png" else "mp4"}"
            val export = ExportHistoryItem(
                fileName = fileName,
                fileType = fileType,
                resolution = resolution,
                frameRate = frameRate,
                filePath = "/sdcard/Pictures/InfinityMotionLab/$fileName"
            )
            repository.insertExport(export)
        }
    }

    fun deleteExport(export: ExportHistoryItem) {
        viewModelScope.launch {
            repository.deleteExport(export)
        }
    }

    fun togglePremium() {
        isPremium.value = !isPremium.value
    }

    fun resetPhotoFilters() {
        brightness.value = 1.0f
        contrast.value = 1.0f
        saturation.value = 1.0f
        hueShift.value = 0f
        activeFilter.value = "Original"
        textOverlay.value = ""
        drawingPoints.value = emptyList()
        stickerOverlays.value = emptyList()
        manualBgRemoved.value = false
    }
}
