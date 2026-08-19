package com.example.ui.studio

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProjectRepository
import com.example.data.SampleScreens
import com.example.data.db.AppDatabase
import com.example.data.db.ProjectEntity
import com.example.model.BackgroundStyle
import com.example.model.DeviceColor
import com.example.model.DeviceType
import com.example.model.FontChoice
import com.example.model.SampleAppScreen
import com.example.model.ScreenshotSlide
import com.example.model.StorePreset
import com.example.model.TextLayoutPosition
import com.example.model.TransformStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CustomizerTab(val label: String) {
    DEVICE("Frame"),
    SCREEN("Screen"),
    TEXT("Captions"),
    BACKGROUND("Backdrop"),
    PRESETS("Store Size")
}

data class StudioUiState(
    val projectId: String = "proj_active",
    val projectName: String = "My App Mockup",
    val slides: List<ScreenshotSlide> = listOf(ProjectRepository.createDefaultSlide()),
    val currentSlideIndex: Int = 0,
    val activeTab: CustomizerTab = CustomizerTab.DEVICE,
    val isFullscreenPreview: Boolean = false,
    val showExportDialog: Boolean = false,
    val showTemplatePicker: Boolean = false,
    val isPanoramicMode: Boolean = true,
    val statusMessage: String? = null,
    val isSaving: Boolean = false
) {
    val currentSlide: ScreenshotSlide
        get() = slides.getOrElse(currentSlideIndex) { slides.firstOrNull() ?: ProjectRepository.createDefaultSlide() }
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())
        viewModelScope.launch {
            repository.seedInitialProjectsIfNeeded()
            // Load default initial project
            val projects = repository.getProjectById("proj_orbit_ai")
            if (projects != null) {
                loadProject(projects)
            }
        }
    }

    fun loadProject(project: ProjectEntity) {
        val slides = ProjectRepository.deserializeSlides(project.slidesJson)
        _uiState.update {
            it.copy(
                projectId = project.id,
                projectName = project.name,
                slides = slides,
                currentSlideIndex = 0,
                statusMessage = "Loaded ${project.name}"
            )
        }
    }

    fun loadProjectById(projectId: String) {
        viewModelScope.launch {
            val project = repository.getProjectById(projectId)
            if (project != null) {
                loadProject(project)
            }
        }
    }

    fun updateProjectName(name: String) {
        _uiState.update { it.copy(projectName = name) }
        autoSaveProject()
    }

    fun selectSlide(index: Int) {
        if (index in _uiState.value.slides.indices) {
            _uiState.update { it.copy(currentSlideIndex = index) }
        }
    }

    fun setActiveTab(tab: CustomizerTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleFullscreenPreview() {
        _uiState.update { it.copy(isFullscreenPreview = !it.isFullscreenPreview) }
    }

    fun setShowExportDialog(show: Boolean) {
        _uiState.update { it.copy(showExportDialog = show) }
    }

    fun setShowTemplatePicker(show: Boolean) {
        _uiState.update { it.copy(showTemplatePicker = show) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun updateCurrentSlide(transform: (ScreenshotSlide) -> ScreenshotSlide) {
        _uiState.update { state ->
            val currentIndex = state.currentSlideIndex
            if (currentIndex in state.slides.indices) {
                val updatedSlides = state.slides.toMutableList()
                val current = updatedSlides[currentIndex]
                val updated = transform(current)
                updatedSlides[currentIndex] = updated

                // If panoramic mode is on and background changed, sync across all slides with sequential panoramicIndex
                val finalSlides = if (state.isPanoramicMode && updated.backgroundStyle != current.backgroundStyle) {
                    updatedSlides.mapIndexed { idx, slide ->
                        slide.copy(
                            backgroundStyle = updated.backgroundStyle,
                            panoramicIndex = idx,
                            totalPanoramicSlides = updatedSlides.size
                        )
                    }
                } else {
                    updatedSlides.mapIndexed { idx, slide ->
                        slide.copy(
                            panoramicIndex = idx,
                            totalPanoramicSlides = updatedSlides.size
                        )
                    }
                }

                state.copy(slides = finalSlides)
            } else {
                state
            }
        }
        autoSaveProject()
    }

    fun addSlide() {
        _uiState.update { state ->
            val newIndex = state.slides.size
            val baseSlide = state.currentSlide
            val transforms = listOf(
                TransformStyle.CENTER_STRAIGHT,
                TransformStyle.TILT_LEFT_3D,
                TransformStyle.TILT_RIGHT_3D,
                TransformStyle.FLOATING_BOTTOM,
                TransformStyle.DUAL_DEVICES
            )
            val nextTransform = transforms.getOrElse(newIndex % transforms.size) { TransformStyle.CENTER_STRAIGHT }

            val newSlide = baseSlide.copy(
                id = java.util.UUID.randomUUID().toString(),
                orderIndex = newIndex,
                headline = "Slide ${newIndex + 1} Highlight",
                subtitle = "Explain your core value proposition clearly.",
                badgeText = "⚡ NEW FEATURE",
                transformStyle = nextTransform,
                panoramicIndex = newIndex,
                totalPanoramicSlides = newIndex + 1
            )

            val updatedSlides = (state.slides + newSlide).mapIndexed { idx, slide ->
                slide.copy(orderIndex = idx, panoramicIndex = idx, totalPanoramicSlides = newIndex + 1)
            }

            state.copy(
                slides = updatedSlides,
                currentSlideIndex = newIndex,
                statusMessage = "Added Slide ${newIndex + 1}"
            )
        }
        autoSaveProject()
    }

    fun duplicateSlide() {
        _uiState.update { state ->
            val currentIndex = state.currentSlideIndex
            if (currentIndex in state.slides.indices) {
                val current = state.slides[currentIndex]
                val copy = current.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    headline = "${current.headline} (Copy)",
                    orderIndex = currentIndex + 1
                )
                val mutable = state.slides.toMutableList()
                mutable.add(currentIndex + 1, copy)
                val reindexed = mutable.mapIndexed { idx, slide ->
                    slide.copy(orderIndex = idx, panoramicIndex = idx, totalPanoramicSlides = mutable.size)
                }
                state.copy(
                    slides = reindexed,
                    currentSlideIndex = currentIndex + 1,
                    statusMessage = "Slide Duplicated"
                )
            } else {
                state
            }
        }
        autoSaveProject()
    }

    fun deleteSlide() {
        _uiState.update { state ->
            if (state.slides.size > 1) {
                val mutable = state.slides.toMutableList()
                mutable.removeAt(state.currentSlideIndex)
                val newIndex = (state.currentSlideIndex - 1).coerceAtLeast(0)
                val reindexed = mutable.mapIndexed { idx, slide ->
                    slide.copy(orderIndex = idx, panoramicIndex = idx, totalPanoramicSlides = mutable.size)
                }
                state.copy(
                    slides = reindexed,
                    currentSlideIndex = newIndex,
                    statusMessage = "Slide Deleted"
                )
            } else {
                state.copy(statusMessage = "Cannot delete the only slide")
            }
        }
        autoSaveProject()
    }

    fun moveSlideLeft() {
        _uiState.update { state ->
            val idx = state.currentSlideIndex
            if (idx > 0) {
                val mutable = state.slides.toMutableList()
                val item = mutable.removeAt(idx)
                mutable.add(idx - 1, item)
                val reindexed = mutable.mapIndexed { i, s ->
                    s.copy(orderIndex = i, panoramicIndex = i)
                }
                state.copy(slides = reindexed, currentSlideIndex = idx - 1)
            } else state
        }
        autoSaveProject()
    }

    fun moveSlideRight() {
        _uiState.update { state ->
            val idx = state.currentSlideIndex
            if (idx < state.slides.size - 1) {
                val mutable = state.slides.toMutableList()
                val item = mutable.removeAt(idx)
                mutable.add(idx + 1, item)
                val reindexed = mutable.mapIndexed { i, s ->
                    s.copy(orderIndex = i, panoramicIndex = i)
                }
                state.copy(slides = reindexed, currentSlideIndex = idx + 1)
            } else state
        }
        autoSaveProject()
    }

    fun togglePanoramicMode() {
        _uiState.update { state ->
            val newMode = !state.isPanoramicMode
            val bg = state.currentSlide.backgroundStyle
            val updatedSlides = state.slides.mapIndexed { idx, s ->
                s.copy(
                    backgroundStyle = if (newMode) bg else s.backgroundStyle,
                    panoramicIndex = idx,
                    totalPanoramicSlides = state.slides.size
                )
            }
            state.copy(
                isPanoramicMode = newMode,
                slides = updatedSlides,
                statusMessage = if (newMode) "Panoramic Background Enabled" else "Individual Slide Backgrounds"
            )
        }
        autoSaveProject()
    }

    fun applyPresetToAllSlides(preset: StorePreset) {
        _uiState.update { state ->
            val updated = state.slides.map { it.copy(storePreset = preset) }
            state.copy(slides = updated, statusMessage = "Applied ${preset.label} to all slides")
        }
        autoSaveProject()
    }

    fun applyDeviceTypeToAllSlides(deviceType: DeviceType) {
        _uiState.update { state ->
            val updated = state.slides.map { it.copy(deviceType = deviceType) }
            state.copy(slides = updated, statusMessage = "Applied ${deviceType.label} to all slides")
        }
        autoSaveProject()
    }

    fun applyMagicRestyle() {
        val current = _uiState.value.currentSlide
        val sample = SampleScreens.getByKey(current.sampleScreenKey)

        // Palette pairs
        val palettes = listOf(
            BackgroundStyle.GRADIENT_COSMIC,
            BackgroundStyle.GRADIENT_CYBER,
            BackgroundStyle.GRADIENT_EMERALD,
            BackgroundStyle.GRADIENT_AURORA,
            BackgroundStyle.GRADIENT_SOLAR,
            BackgroundStyle.GRADIENT_OCEAN
        )
        val nextBg = palettes.random()

        updateCurrentSlide { slide ->
            slide.copy(
                backgroundStyle = nextBg,
                showBackgroundOrbs = true,
                showDeviceGlare = true,
                badgeColorHex = when (nextBg) {
                    BackgroundStyle.GRADIENT_EMERALD -> 0xFF10B981
                    BackgroundStyle.GRADIENT_CYBER -> 0xFFEC4899
                    BackgroundStyle.GRADIENT_SOLAR -> 0xFFF59E0B
                    BackgroundStyle.GRADIENT_AURORA -> 0xFFFF5E62
                    else -> 0xFF06B6D4
                }
            )
        }
        _uiState.update { it.copy(statusMessage = "✨ Magic Restyle Applied!") }
    }

    fun applySampleTemplate(sample: SampleAppScreen) {
        updateCurrentSlide { slide ->
            slide.copy(
                sampleScreenKey = sample.key,
                imageUri = null,
                headline = sample.defaultHeadline,
                subtitle = sample.defaultSubtitle,
                badgeText = sample.defaultBadge,
                showBadge = true,
                backgroundStyle = when (sample.key) {
                    "FITNESS" -> BackgroundStyle.GRADIENT_EMERALD
                    "CRYPTO" -> BackgroundStyle.GRADIENT_CYBER
                    "AI_CHAT" -> BackgroundStyle.GRADIENT_COSMIC
                    "ECOMMERCE" -> BackgroundStyle.GRADIENT_AURORA
                    "MUSIC" -> BackgroundStyle.GRADIENT_SOLAR
                    else -> BackgroundStyle.GRADIENT_COSMIC
                }
            )
        }
        _uiState.update { it.copy(statusMessage = "Template '${sample.title}' loaded") }
    }

    fun applyUserImageUri(uri: Uri) {
        updateCurrentSlide { slide ->
            slide.copy(imageUri = uri.toString())
        }
        _uiState.update { it.copy(statusMessage = "Screenshot image imported!") }
    }

    fun removeUserImage() {
        updateCurrentSlide { slide ->
            slide.copy(imageUri = null)
        }
    }

    fun saveProjectNow() {
        viewModelScope.launch {
            val state = _uiState.value
            val entity = ProjectEntity(
                id = state.projectId,
                name = state.projectName,
                description = "${state.slides.size} Slides • ${state.currentSlide.storePreset.shortName}",
                category = SampleScreens.getByKey(state.currentSlide.sampleScreenKey).category,
                slideCount = state.slides.size,
                slidesJson = ProjectRepository.serializeSlides(state.slides)
            )
            repository.saveProject(entity)
            _uiState.update { it.copy(statusMessage = "Project Saved successfully!") }
        }
    }

    private fun autoSaveProject() {
        viewModelScope.launch {
            val state = _uiState.value
            val entity = ProjectEntity(
                id = state.projectId,
                name = state.projectName,
                description = "${state.slides.size} Slides • ${state.currentSlide.storePreset.shortName}",
                category = SampleScreens.getByKey(state.currentSlide.sampleScreenKey).category,
                slideCount = state.slides.size,
                slidesJson = ProjectRepository.serializeSlides(state.slides)
            )
            repository.saveProject(entity)
        }
    }
}
