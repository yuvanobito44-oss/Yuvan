package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.MediaKind
import com.example.data.MediaStorageHelper
import com.example.data.VibeMediaPresets
import com.example.ui.components.VibeMediaImage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VibeButtonGradient
import com.example.ui.theme.VibeCyan
import com.example.ui.theme.VibeMagenta
import com.example.ui.theme.VibeViolet
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.launch

enum class CreateMode(val label: String) {
    POST("Post"),
    REEL("Reel"),
    STORY("Story"),
}

@Composable
fun CreatePostScreen(
    isSubmitting: Boolean,
    initialMode: CreateMode = CreateMode.POST,
    onPublishPost: (caption: String, location: String, mediaType: MediaKind, mediaPreset: String, mediaUri: String, audioTitle: String) -> Unit,
    onPublishStory: (caption: String, mediaPreset: String, mediaUri: String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var audioTitle by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf("cyber_city") }
    var pickedMediaUri by remember { mutableStateOf("") }
    var isProcessingImage by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessingImage = true
            scope.launch {
                MediaStorageHelper.persistPickedImage(context, uri)
                    .onSuccess { localPath ->
                        pickedMediaUri = localPath
                        onNotify("Photo attached")
                    }
                    .onFailure {
                        onNotify("Couldn't read that photo. Please try another.")
                    }
                isProcessingImage = false
            }
        }
    }

    val maxCaption = if (mode == CreateMode.STORY) 140 else 500

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Create",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Spacer(Modifier.weight(1f))
            // Quick publish chip
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(VibeButtonGradient)
                    .clickable(enabled = !isSubmitting && !isProcessingImage) {
                        if (mode == CreateMode.STORY) {
                            onPublishStory(caption.trim(), selectedPreset, pickedMediaUri)
                        } else {
                            onPublishPost(
                                caption.trim(),
                                location.trim(),
                                if (mode == CreateMode.REEL) MediaKind.REEL else MediaKind.PHOTO,
                                selectedPreset,
                                pickedMediaUri,
                                audioTitle.trim(),
                            )
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("publish_button"),
                contentAlignment = Alignment.Center,
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Mode switcher: Post / Reel / Story
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceElevated)
                .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CreateMode.entries.forEach { m ->
                val active = m == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (active) VibeButtonGradient
                            else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { mode = m }
                        .padding(vertical = 10.dp)
                        .testTag("create_mode_${m.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = m.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color.White else InkSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Visual preview card + Photo Picker trigger
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .aspectRatio(if (mode == CreateMode.POST) 4f / 3.4f else 3f / 3.6f)
                .background(SurfaceElevated)
                .border(1.dp, BorderHairline, RoundedCornerShape(22.dp))
                .clickable {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("pick_media_button"),
        ) {
            VibeMediaImage(
                mediaUri = pickedMediaUri,
                mediaPreset = selectedPreset,
                contentDescription = "Selected post preview",
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, VoidBlack.copy(alpha = 0.72f))
                        )
                    ),
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(VoidBlack.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isProcessingImage) {
                    CircularProgressIndicator(
                        color = VibeCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AddPhotoAlternate,
                        contentDescription = null,
                        tint = VibeCyan,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (pickedMediaUri.isNotBlank()) "Change photo from device" else "Pick photo from device",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "Device photos stay stored privately on your phone; posts, captions & interactions sync live to Cloud Firestore.",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
        )

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Or pick a midnight mood",
            style = MaterialTheme.typography.titleSmall,
            color = InkSecondary,
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp),
        ) {
            items(VibeMediaPresets.mediaKeys, key = { it }) { key ->
                val selected = pickedMediaUri.isBlank() && selectedPreset == key
                Box(
                    modifier = Modifier
                        .size(width = 86.dp, height = 98.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) VibeMagenta else BorderHairline,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable {
                            pickedMediaUri = ""
                            selectedPreset = key
                        },
                ) {
                    Image(
                        painter = painterResource(id = VibeMediaPresets.drawableForMedia(key)),
                        contentDescription = VibeMediaPresets.labelForMedia(key),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Selected mood",
                            tint = VibeMagenta,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(18.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(VoidBlack.copy(alpha = 0.65f))
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = VibeMediaPresets.labelForMedia(key),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = caption,
            onValueChange = { if (it.length <= maxCaption) caption = it },
            label = { Text("Caption") },
            placeholder = {
                Text(
                    if (mode == CreateMode.STORY) "Write a quick mood line…"
                    else "Tell the story behind this shot…",
                    color = InkMuted,
                )
            },
            supportingText = {
                Text("${caption.length}/$maxCaption", color = InkMuted)
            },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VibeViolet,
                unfocusedBorderColor = BorderHairline,
                focusedContainerColor = SurfaceElevated,
                unfocusedContainerColor = SurfaceElevated,
                focusedTextColor = InkPrimary,
                unfocusedTextColor = InkPrimary,
                focusedLabelColor = VibeCyan,
                unfocusedLabelColor = InkSecondary,
                cursorColor = VibeMagenta,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("caption_input"),
        )

        if (mode != CreateMode.STORY) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = location,
                onValueChange = { if (it.length <= 80) location = it },
                label = { Text("Location (optional)") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = VibeCyan) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                    focusedLabelColor = VibeCyan,
                    unfocusedLabelColor = InkSecondary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = audioTitle,
                onValueChange = { if (it.length <= 80) audioTitle = it },
                label = { Text("Audio track (optional)") },
                leadingIcon = { Icon(Icons.Filled.MusicNote, contentDescription = null, tint = VibeMagenta) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibeViolet,
                    unfocusedBorderColor = BorderHairline,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = InkPrimary,
                    unfocusedTextColor = InkPrimary,
                    focusedLabelColor = VibeCyan,
                    unfocusedLabelColor = InkSecondary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}
