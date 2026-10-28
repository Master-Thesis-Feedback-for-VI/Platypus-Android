package com.github.dayvil.platypus_android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.dayvil.platypus_android.R
import com.github.dayvil.platypus_android.ui.theme.HighContrastButton
import java.text.NumberFormat

@Composable
fun PlatypusApp(viewModel: SettingsViewModel = viewModel()) {
    val baseName = stringResource(R.string.new_profile)
    var profileId by rememberSaveable { mutableStateOf<Int?>(null) }
    var detectionScreen by rememberSaveable { mutableStateOf(false) }
    var locationName by rememberSaveable { mutableStateOf<String?>(null) }
    val profile = viewModel.profiles.firstOrNull { it.id == profileId }
    val location = locationName?.let { Location.valueOf(it) }
    val back = {
        if (detectionScreen) { detectionScreen = false; locationName = null }
        else profileId = null
    }
    BackHandler(enabled = profile != null, onBack = back)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (profile == null) {
                Row(
                    Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                ) {
                    HighContrastButton(onClick = viewModel::undoDelete, enabled = viewModel.canUndo, toolbar = true) {
                        Icon(Icons.AutoMirrored.Filled.Undo, stringResource(R.string.undo_deletion))
                    }
                    HighContrastButton(onClick = { viewModel.addProfile(baseName) }, toolbar = true) {
                        Icon(Icons.Default.Add, stringResource(R.string.add_profile), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                EditorBar(profile, detectionScreen, location, back, viewModel::rename)
            }
        },
        bottomBar = {
            if (profile == null) ActiveProfileBar(viewModel)
        },
    ) { padding ->
        when {
            profile == null -> ProfileList(viewModel, Modifier.padding(padding)) { profileId = it }
            detectionScreen -> DetectionForm(profile, location, Modifier.padding(padding)) { type, value ->
                viewModel.changeDetection(profile.id, location, type, value)
            }
            else -> ProfileForm(profile, Modifier.padding(padding), { target ->
                locationName = target?.name
                detectionScreen = true
            }) { target, enabled -> viewModel.enableLocation(profile.id, target, enabled) }
        }
    }
}

@Composable
private fun ProfileList(model: SettingsViewModel, modifier: Modifier, onEdit: (Int) -> Unit) {
    var pendingDeletion by remember { mutableStateOf<PrototypeProfile?>(null) }
    val deleteLabel = stringResource(R.string.delete_profile)
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp)) {
        item {
            Text(stringResource(R.string.available_profiles),
                Modifier.padding(bottom = 24.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        }
        items(model.profiles, key = { it.id }) { profile ->
            val active = profile.id == model.activeId
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 10.dp),
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val switchLabel = stringResource(R.string.profile_named, profile.name)
                    val status = stringResource(if (active) R.string.active else R.string.inactive)
                    Switch(
                        checked = active, onCheckedChange = { model.activate(profile.id) },
                        enabled = !active && model.profiles.size > 1,
                        colors = highContrastSwitchColors(),
                        modifier = Modifier.semantics { contentDescription = switchLabel; stateDescription = status },
                    )
                    val editLabel = stringResource(R.string.edit_profile, profile.name)
                    Row(
                        Modifier.weight(1f).heightIn(min = 60.dp)
                            .clickable(onClickLabel = stringResource(R.string.open_profile), onClick = { onEdit(profile.id) })
                            .semantics(mergeDescendants = true) {
                                contentDescription = editLabel
                                stateDescription = status
                                if (model.profiles.size > 1) customActions = listOf(
                                    CustomAccessibilityAction(deleteLabel) { pendingDeletion = profile; true },
                                )
                            }.padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(profile.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (model.profiles.size > 1) {
                        HighContrastButton(onClick = { pendingDeletion = profile }, modifier = Modifier.padding(4.dp)) {
                            Icon(Icons.Default.DeleteOutline, stringResource(R.string.delete_named, profile.name),
                                tint = MaterialTheme.colorScheme.error)
                        }
                    } else Spacer(Modifier.width(12.dp))
                }
            }
        }
    }
    pendingDeletion?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDeletion = null },
            title = { Text(stringResource(R.string.delete_named, profile.name)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                HighContrastButton(onClick = { model.deleteProfile(profile.id); pendingDeletion = null }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { HighContrastButton(onClick = { pendingDeletion = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun ActiveProfileBar(model: SettingsViewModel) {
    val announcement = stringResource(R.string.active_profile_named, model.activeProfile.name)
    val next = stringResource(R.string.next_profile)
    Row(
        Modifier.navigationBarsPadding().fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = RoundedCornerShape(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HighContrastButton(onClick = { model.cycle(-1) }, enabled = model.profiles.size > 1) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.previous_profile))
                }
                Text(model.activeProfile.name,
                     Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 8.dp)
                        .semantics {
                            contentDescription = announcement
                            liveRegion = LiveRegionMode.Polite
                            if (model.profiles.size > 1) customActions = listOf(
                                CustomAccessibilityAction(next) { model.cycle(1); true },
                            )
                        },
                    textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge)
                HighContrastButton(onClick = { model.cycle(1) }, enabled = model.profiles.size > 1) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, next)
                }
            }
        }
    }
}

@Composable
private fun EditorBar(
    profile: PrototypeProfile, detectionScreen: Boolean, location: Location?,
    onBack: () -> Unit, onRename: (Int, String) -> Boolean,
) {
    var draft by rememberSaveable(profile.id, profile.name) { mutableStateOf(profile.name) }
    var error by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val save = {
        if (onRename(profile.id, draft)) focus.clearFocus() else error = true
    }
    Row(
        Modifier.windowInsetsPadding(WindowInsets.statusBars).fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HighContrastButton(onClick = onBack, toolbar = true) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = MaterialTheme.colorScheme.primary)
        }
        if (detectionScreen) {
            Text(if (location == null) stringResource(R.string.default_detection_settings)
                else stringResource(R.string.location_detection_settings, stringResource(location.label)),
                Modifier.weight(1f).padding(vertical = 12.dp).semantics { heading() },
                textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        } else {
            val profileNameLabel = stringResource(R.string.profile_name)
            OutlinedTextField(
                value = draft, onValueChange = { draft = it },
                modifier = Modifier.weight(1f).padding(vertical = 6.dp)
                    .semantics { contentDescription = profileNameLabel },
                singleLine = true, shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { save() }),
            )
            HighContrastButton(onClick = { save() }) { Text(stringResource(R.string.done)) }
        }
    }
    if (error) AlertDialog(
        onDismissRequest = { error = false },
        title = { Text(if (draft.trim().isEmpty()) stringResource(R.string.empty_name)
            else stringResource(R.string.name_exists, draft.trim())) },
        text = { Text(stringResource(if (draft.trim().isEmpty()) R.string.choose_name else R.string.choose_different_name)) },
        confirmButton = { HighContrastButton(onClick = { draft = profile.name; error = false }) { Text(stringResource(R.string.ok)) } },
    )
}

@Composable
private fun ProfileForm(
    profile: PrototypeProfile, modifier: Modifier,
    onOpen: (Location?) -> Unit, onEnable: (Location, Boolean) -> Unit,
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Group(color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                NavigationRow(stringResource(R.string.default_detection_settings),
                    hint = stringResource(R.string.default_settings_hint)) { onOpen(null) }
            }
            Text(stringResource(R.string.default_settings_footer),
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        item { SectionHeading(stringResource(R.string.locations)) }
        items(Location.entries, key = { it.name }) { location ->
            Group(color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                val name = stringResource(location.label)
                ToggleRow(name, location in profile.enabledLocations,
                    accessibilityLabel = stringResource(R.string.enable_location, name),
                    hint = stringResource(R.string.location_hint),
                    onChange = { onEnable(location, it) })
                if (location in profile.enabledLocations) {
                    Divider()
                    NavigationRow(stringResource(R.string.edit_location, name)) { onOpen(location) }
                }
            }
        }
    }
}

@Composable
private fun DetectionForm(
    profile: PrototypeProfile, location: Location?, modifier: Modifier,
    onChange: (Detection, DetectionSettings) -> Unit,
) {
    val settings = if (location == null) profile.defaults else profile.overrides[location] ?: profile.defaults
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        items(Detection.entries, key = { it.name }) { type ->
            val name = stringResource(type.label)
            val value = settings.getValue(type)
            Column {
                Text(
                    name,
                    Modifier.padding(start = 16.dp, bottom = 8.dp, top = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Group(color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    SoundRow(name, value.sound) { onChange(type, value.copy(sound = it, volume = .5f, direction = false, distance = false)) }
                    if (value.sound != Sound.Off) {
                        Divider()
                        PercentRow(stringResource(R.string.volume), stringResource(R.string.detection_volume, name), value.volume,
                            Icons.AutoMirrored.Filled.VolumeDown, Icons.AutoMirrored.Filled.VolumeUp) { onChange(type, value.copy(volume = it)) }
                        if (value.sound == Sound.Speech) {
                            Divider()
                            ToggleRow(stringResource(R.string.direction_control), value.direction,
                                stringResource(R.string.direction_description), stringResource(R.string.detection_direction, name),
                                icon = Icons.Default.Navigation) { onChange(type, value.copy(direction = it)) }
                            Divider()
                            ToggleRow(stringResource(R.string.distance_estimator), value.distance,
                                stringResource(R.string.distance_description), stringResource(R.string.detection_distance, name),
                                icon = Icons.Default.Straighten) { onChange(type, value.copy(distance = it)) }
                        }
                    }
                    Divider()
                    ToggleRow(stringResource(R.string.haptics), value.haptics,
                        accessibilityLabel = stringResource(R.string.detection_haptics, name), icon = Icons.Default.Vibration,
                        onChange = { onChange(type, value.copy(haptics = it)) })
                    if (value.haptics) {
                        Divider()
                        PercentRow(stringResource(R.string.intensity), stringResource(R.string.detection_intensity, name), value.intensity,
                            Icons.Default.RadioButtonUnchecked, Icons.Default.Circle) { onChange(type, value.copy(intensity = it)) }
                    }
                    if (value.haptics || value.sound != Sound.Off) {
                        Divider()
                        ToggleRow(stringResource(R.string.group_feedback), value.group,
                            stringResource(R.string.group_description), stringResource(R.string.detection_group, name),
                            icon = Icons.Default.Dashboard) { onChange(type, value.copy(group = it)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Group(
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(),
        color = color, contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp), content = content)
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, Modifier.padding(start = 16.dp, bottom = 8.dp, top = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Divider() {
    HorizontalDivider(Modifier.padding(start = 16.dp), thickness = .5.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun NavigationRow(label: String, hint: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clickable(onClickLabel = hint, onClick = onClick)
        .padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun highContrastSwitchColors() = SwitchDefaults.colors(
    checkedTrackColor = MaterialTheme.colorScheme.primary, checkedThumbColor = Color.Black,
    checkedBorderColor = MaterialTheme.colorScheme.primary, uncheckedBorderColor = Color.White,
    uncheckedTrackColor = Color.Black, uncheckedThumbColor = Color.White,
    disabledCheckedTrackColor = MaterialTheme.colorScheme.primary, disabledCheckedThumbColor = Color.Black,
    disabledCheckedBorderColor = MaterialTheme.colorScheme.primary,
    disabledUncheckedTrackColor = Color.Black, disabledUncheckedThumbColor = Color.White,
    disabledUncheckedBorderColor = Color.White,
)

@Composable
private fun ToggleRow(
    label: String, checked: Boolean, description: String? = null,
    accessibilityLabel: String = label, hint: String? = null,
    icon: ImageVector? = null, onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .semantics { contentDescription = accessibilityLabel; if (hint != null) onClick(label = hint, action = null) }
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.clearAndSetSemantics {})
            if (description != null) Text(description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null, colors = highContrastSwitchColors())
    }
}

@Composable
private fun SoundRow(detection: String, sound: Sound, onChange: (Sound) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val label = stringResource(R.string.detection_sound, detection)
    val selected = stringResource(sound.label)
    Box {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.sound_hint)) { expanded = true }
                .semantics(mergeDescendants = true) { contentDescription = label; stateDescription = selected }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f).clearAndSetSemantics {}) {
                Text(stringResource(R.string.sound), style = MaterialTheme.typography.bodyLarge)
                Text(selected, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.UnfoldMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            Sound.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    onClick = { onChange(option); expanded = false },
                    trailingIcon = { if (option == sound) Icon(Icons.Default.Check, null) },
                    modifier = Modifier.semantics { this.selected = option == sound },
                )
            }
        }
    }
}

@Composable
private fun PercentRow(
    label: String, accessibilityLabel: String, value: Float,
    minIcon: ImageVector, maxIcon: ImageVector, onChange: (Float) -> Unit,
) {
    val percent = NumberFormat.getPercentInstance().format(value)
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(Modifier.clearAndSetSemantics {}) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(percent, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(minIcon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value, onValueChange = onChange, valueRange = 0f..1f, steps = 9,
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = accessibilityLabel
                    stateDescription = percent
                })
            Icon(maxIcon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
