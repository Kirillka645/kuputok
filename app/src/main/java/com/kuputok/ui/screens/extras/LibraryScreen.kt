package com.kuputok.ui.screens.extras

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.model.SavedVideo
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.LibraryViewModel
import com.kuputok.ui.viewmodel.SettingsViewModel

@Composable
fun LibraryScreen(navController: NavHostController) {
    val library: LibraryViewModel = viewModel()
    val settings: SettingsViewModel = viewModel()
    val extras by settings.extras.collectAsState()

    val videos by library.savedVideos.collectAsState()
    val favorites by library.favorites.collectAsState()
    val collections by library.collections.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedCollection by remember { mutableStateOf<Long?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showCreateCollection by remember { mutableStateOf(false) }
    var noteEditing by remember { mutableStateOf<SavedVideo?>(null) }
    var moveEditing by remember { mutableStateOf<SavedVideo?>(null) }
    var deleteTarget by remember { mutableStateOf<SavedVideo?>(null) }

    val filtered = remember(videos, query, selectedCollection) {
        videos.filter { v ->
            val matchesQuery = query.isBlank() ||
                v.title.contains(query, true) ||
                v.author.contains(query, true) ||
                v.hashtags.any { it.contains(query, true) } ||
                v.note.contains(query, true)
            val matchesCollection = selectedCollection == null || v.collectionId == selectedCollection
            matchesQuery && matchesCollection
        }
    }

    if (showAddDialog) {
        AddVideoDialog(
            collections = collections,
            onDismiss = { showAddDialog = false },
            onSave = { title, author, tags, likes, views, note, collectionId ->
                library.save(title, author, tags, likes, views, collectionId, note)
                showAddDialog = false
            }
        )
    }

    if (showCreateCollection) {
        CreateCollectionDialog(
            onDismiss = { showCreateCollection = false },
            onCreate = { name, color ->
                library.createCollection(name, color)
                showCreateCollection = false
            }
        )
    }

    noteEditing?.let { video ->
        NoteDialog(
            video = video,
            onDismiss = { noteEditing = null },
            onSave = { note ->
                library.updateNote(video, note)
                noteEditing = null
            }
        )
    }

    moveEditing?.let { video ->
        AlertDialog(
            onDismissRequest = { moveEditing = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("В коллекцию") },
            text = {
                Column {
                    CheckRow(
                        text = "Без коллекции",
                        checked = video.collectionId == 0L,
                        onClick = {
                            library.moveToCollection(video, 0L)
                            moveEditing = null
                        }
                    )
                    collections.forEach { collection ->
                        CheckRow(
                            text = collection.name,
                            checked = video.collectionId == collection.id,
                            onClick = {
                                library.moveToCollection(video, collection.id)
                                moveEditing = null
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { moveEditing = null }) { Text("Закрыть") }
            }
        )
    }

    deleteTarget?.let { video ->
        KupuConfirmDialog(
            visible = true,
            title = "Удалить видео?",
            text = "«${video.title}» будет удалено из библиотеки.",
            confirmLabel = "Удалить",
            onConfirm = { library.delete(video) },
            onDismiss = { deleteTarget = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KupuTopBar(
            title = "Библиотека",
            subtitle = "${videos.size} видео • ${favorites.size} в избранном",
            onBack = { navController.popBackStack() },
            actions = {
                IconButton(onClick = { showCreateCollection = true }) {
                    Icon(Icons.Filled.CreateNewFolder, contentDescription = "Новая коллекция")
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Добавить видео")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Поиск по названию, автору, тегам, заметкам…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Очистить")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            if (extras.videoCollections) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCollection == null,
                                onClick = { selectedCollection = null },
                                label = { Text("Все") }
                            )
                        }
                        items(collections) { collection ->
                            FilterChip(
                                selected = selectedCollection == collection.id,
                                onClick = {
                                    selectedCollection =
                                        if (selectedCollection == collection.id) null else collection.id
                                },
                                label = { Text(collection.name) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(Color(collection.color), CircleShape)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Удалить коллекцию",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { library.deleteCollection(collection) }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatPill("${videos.size}", "Сохранено", Modifier.weight(1f))
                    StatPill("${favorites.size}", "Избранное", Modifier.weight(1f))
                    StatPill("${collections.size}", "Коллекций", Modifier.weight(1f))
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.CollectionsBookmark,
                        title = if (videos.isEmpty()) "Библиотека пуста" else "Ничего не найдено",
                        subtitle = if (videos.isEmpty())
                            "Сохраняйте видео, чтобы собирать коллекции и применять правила Умной ленты."
                        else "Попробуйте изменить запрос или фильтр коллекции.",
                        actionLabel = if (videos.isEmpty()) "Добавить видео" else null,
                        onAction = if (videos.isEmpty()) ({ showAddDialog = true }) else null
                    )
                }
            }

            items(filtered, key = { it.id }) { video ->
                LibraryVideoCard(
                    video = video,
                    collectionName = collections.find { it.id == video.collectionId }?.name,
                    showFavorite = extras.favoritesManager,
                    showNotes = extras.videoNotes,
                    onFavorite = { library.toggleFavorite(video) },
                    onEditNote = { noteEditing = video },
                    onMove = { moveEditing = video },
                    onDelete = { deleteTarget = video }
                )
            }
        }
    }
}

@Composable
private fun LibraryVideoCard(
    video: SavedVideo,
    collectionName: String?,
    showFavorite: Boolean,
    showNotes: Boolean,
    onFavorite: () -> Unit,
    onEditNote: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        video.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "@${video.author.ifBlank { "без автора" }}" +
                            (collectionName?.let { " • $it" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                if (showFavorite) {
                    IconButton(onClick = onFavorite) {
                        Icon(
                            if (video.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Избранное",
                            tint = if (video.isFavorite) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                        )
                    }
                }
            }

            if (video.hashtags.isNotEmpty()) {
                Text(
                    video.hashtags.joinToString(" ") { if (it.startsWith("#")) it else "#$it" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (video.likes > 0 || video.views > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "♥ ${compact(video.likes)}   ▶ ${compact(video.views)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            }

            if (showNotes && video.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Заметка: ${video.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (showNotes) {
                    TextButton(onClick = onEditNote) {
                        Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Заметка")
                    }
                }
                TextButton(onClick = onMove) {
                    Icon(Icons.Filled.DriveFileMove, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Коллекция")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddVideoDialog(
    collections: List<com.kuputok.data.model.VideoCollection>,
    onDismiss: () -> Unit,
    onSave: (String, String, List<String>, Long, Long, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var likes by remember { mutableStateOf("") }
    var views by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var collectionId by remember { mutableStateOf(0L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Добавить видео") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Название *") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = author, onValueChange = { author = it },
                        label = { Text("Автор") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = tags, onValueChange = { tags = it },
                        label = { Text("Хештеги через запятую") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = likes, onValueChange = { v -> likes = v.filter { it.isDigit() }.take(9) },
                            label = { Text("Лайки") }, singleLine = true,
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = views, onValueChange = { v -> views = v.filter { it.isDigit() }.take(9) },
                            label = { Text("Просмотры") }, singleLine = true,
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = note, onValueChange = { note = it },
                        label = { Text("Заметка") },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                    )
                }
                if (collections.isNotEmpty()) {
                    item {
                        Text("Коллекция", style = MaterialTheme.typography.labelLarge)
                    }
                    items(collections) { collection ->
                        CheckRow(
                            text = collection.name,
                            checked = collectionId == collection.id,
                            onClick = {
                                collectionId = if (collectionId == collection.id) 0L else collection.id
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        title, author,
                        tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        likes.toLongOrNull() ?: 0L,
                        views.toLongOrNull() ?: 0L,
                        note, collectionId
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun CreateCollectionDialog(onDismiss: () -> Unit, onCreate: (String, Long) -> Unit) {
    var name by remember { mutableStateOf("") }
    val colors = listOf(0xFF9C27B0, 0xFF2196F3, 0xFF4CAF50, 0xFFFF9800, 0xFFE91E63, 0xFF009688)
    var selectedColor by remember { mutableLongStateOf(colors.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Новая коллекция") },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Название") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(color), CircleShape)
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == color) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, selectedColor) },
                enabled = name.isNotBlank()
            ) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun NoteDialog(video: SavedVideo, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var note by remember { mutableStateOf(video.note) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Заметка") },
        text = {
            OutlinedTextField(
                value = note, onValueChange = { note = it },
                label = { Text("Ваша заметка") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                minLines = 3
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(note) }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

private fun compact(value: Long): String = when {
    value >= 1_000_000 -> "${value / 1_000_000}M"
    value >= 1_000 -> "${value / 1_000}K"
    else -> value.toString()
}