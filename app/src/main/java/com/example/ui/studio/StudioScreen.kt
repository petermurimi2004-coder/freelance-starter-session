package com.example.ui.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ScreenshotSlide
import com.example.ui.components.MockupSlideCanvas
import com.example.ui.export.ExportSheet
import com.example.ui.studio.components.BackgroundCustomizerPanel
import com.example.ui.studio.components.DeviceCustomizerPanel
import com.example.ui.studio.components.PresetsCustomizerPanel
import com.example.ui.studio.components.ScreenCustomizerPanel
import com.example.ui.studio.components.TemplatePickerSheet
import com.example.ui.studio.components.TextCustomizerPanel

@Composable
fun StudioScreen(
    viewModel: StudioViewModel,
    onNavigateToProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf("") }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 1. Studio Top Navigation Bar
            StudioTopBar(
                projectName = uiState.projectName,
                onRenameClick = {
                    renameInput = uiState.projectName
                    showRenameDialog = true
                },
                onMagicRestyle = { viewModel.applyMagicRestyle() },
                onExploreTemplates = { viewModel.setShowTemplatePicker(true) },
                onProjectsClick = onNavigateToProjects,
                onExportClick = { viewModel.setShowExportDialog(true) },
                isFullscreen = uiState.isFullscreenPreview,
                onToggleFullscreen = { viewModel.toggleFullscreenPreview() }
            )

            // 2. Interactive Canvas Workstation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (uiState.isFullscreenPreview) 1f else 0.52f)
                    .background(Color(0xFF07090E))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                MockupSlideCanvas(
                    slide = uiState.currentSlide,
                    modifier = Modifier.fillMaxHeight()
                )
            }

            // 3. Slide Deck Reel & Customizer Tabs (Hidden in Fullscreen Preview)
            AnimatedVisibility(visible = !uiState.isFullscreenPreview) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.48f)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    // Slide Reel Strip
                    SlideReelBar(
                        slides = uiState.slides,
                        currentSlideIndex = uiState.currentSlideIndex,
                        onSelectSlide = { viewModel.selectSlide(it) },
                        onAddSlide = { viewModel.addSlide() },
                        onDuplicateSlide = { viewModel.duplicateSlide() },
                        onDeleteSlide = { viewModel.deleteSlide() },
                        onMoveLeft = { viewModel.moveSlideLeft() },
                        onMoveRight = { viewModel.moveSlideRight() }
                    )

                    // Tab Selector
                    TabRow(
                        selectedTabIndex = uiState.activeTab.ordinal,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        CustomizerTab.values().forEach { tab ->
                            Tab(
                                selected = uiState.activeTab == tab,
                                onClick = { viewModel.setActiveTab(tab) },
                                text = { Text(tab.label, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            CustomizerTab.DEVICE -> Icons.Default.PhoneIphone
                                            CustomizerTab.SCREEN -> Icons.Default.PhotoLibrary
                                            CustomizerTab.TEXT -> Icons.Default.TextFields
                                            CustomizerTab.BACKGROUND -> Icons.Default.Palette
                                            CustomizerTab.PRESETS -> Icons.Default.Tune
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                            )
                        }
                    }

                    // Active Tab Customizer Content
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (uiState.activeTab) {
                            CustomizerTab.DEVICE -> DeviceCustomizerPanel(
                                slide = uiState.currentSlide,
                                viewModel = viewModel
                            )
                            CustomizerTab.SCREEN -> ScreenCustomizerPanel(
                                slide = uiState.currentSlide,
                                viewModel = viewModel
                            )
                            CustomizerTab.TEXT -> TextCustomizerPanel(
                                slide = uiState.currentSlide,
                                viewModel = viewModel
                            )
                            CustomizerTab.BACKGROUND -> BackgroundCustomizerPanel(
                                slide = uiState.currentSlide,
                                viewModel = viewModel
                            )
                            CustomizerTab.PRESETS -> PresetsCustomizerPanel(
                                slide = uiState.currentSlide,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }

    // Export Dialog Sheet
    if (uiState.showExportDialog) {
        ExportSheet(
            slide = uiState.currentSlide,
            allSlides = uiState.slides,
            onDismiss = { viewModel.setShowExportDialog(false) }
        )
    }

    // Template Picker Sheet
    if (uiState.showTemplatePicker) {
        TemplatePickerSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.setShowTemplatePicker(false) }
        )
    }

    // Rename Dialog
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Mockup Deck") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("Project Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_rename_project")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            viewModel.updateProjectName(renameInput)
                        }
                        showRenameDialog = false
                    },
                    modifier = Modifier.testTag("button_confirm_rename")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StudioTopBar(
    projectName: String,
    onRenameClick: () -> Unit,
    onMagicRestyle: () -> Unit,
    onExploreTemplates: () -> Unit,
    onProjectsClick: () -> Unit,
    onExportClick: () -> Unit,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Project Name with edit indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onRenameClick)
                .testTag("project_name_button")
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = projectName,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Rename",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text("Screenshot Magic Studio", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Action Buttons Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Magic Restyle
            IconButton(
                onClick = onMagicRestyle,
                modifier = Modifier.testTag("button_magic_restyle")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Magic AI Restyle",
                    tint = Color(0xFF06B6D4)
                )
            }

            // Template Library
            IconButton(
                onClick = onExploreTemplates,
                modifier = Modifier.testTag("button_open_templates")
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = "Templates",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Projects List
            IconButton(
                onClick = onProjectsClick,
                modifier = Modifier.testTag("button_my_projects")
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = "My Projects",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Fullscreen Preview Toggle
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.testTag("button_fullscreen_toggle")
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = "Toggle Canvas Fullscreen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Export Button
            Button(
                onClick = onExportClick,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("button_open_export")
            ) {
                Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SlideReelBar(
    slides: List<ScreenshotSlide>,
    currentSlideIndex: Int,
    onSelectSlide: (Int) -> Unit,
    onAddSlide: () -> Unit,
    onDuplicateSlide: () -> Unit,
    onDeleteSlide: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Slide Thumbnails Reel
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { index, slide ->
                val isSelected = index == currentSlideIndex
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(slide.backgroundStyle.startColor),
                                    Color(slide.backgroundStyle.endColor)
                                )
                            )
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectSlide(index) }
                        .padding(4.dp)
                        .testTag("slide_thumbnail_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "0${index + 1}",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }

            // Add Slide Button
            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onAddSlide)
                    .testTag("button_add_slide"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Slide", tint = MaterialTheme.colorScheme.primary)
            }
        }

        // Slide Actions (Duplicate, Reorder, Delete)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            IconButton(
                onClick = onMoveLeft,
                enabled = currentSlideIndex > 0,
                modifier = Modifier.size(32.dp).testTag("button_move_slide_left")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move Left", modifier = Modifier.size(16.dp))
            }

            IconButton(
                onClick = onMoveRight,
                enabled = currentSlideIndex < slides.size - 1,
                modifier = Modifier.size(32.dp).testTag("button_move_slide_right")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move Right", modifier = Modifier.size(16.dp))
            }

            IconButton(
                onClick = onDuplicateSlide,
                modifier = Modifier.size(32.dp).testTag("button_duplicate_slide")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate Slide", modifier = Modifier.size(16.dp))
            }

            if (slides.size > 1) {
                IconButton(
                    onClick = onDeleteSlide,
                    modifier = Modifier.size(32.dp).testTag("button_delete_slide")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Slide", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
