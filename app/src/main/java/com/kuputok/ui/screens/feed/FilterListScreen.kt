package com.kuputok.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.kuputok.data.preferences.PreferenceKeys
import com.kuputok.ui.components.*
import com.kuputok.ui.viewmodel.SettingsViewModel

enum class FilterKind(
    val title: String,
    val subtitle: String,
    val hint: String,
    val blackKey: String,
    val whiteKey: String,
    val allowLabel: String
) {
    KEYWORD(
        title = "Ключевые слова",
        subtitle = "Скрывайте или разрешайте слова в названиях и описаниях",
        hint = "слово или фраза",
        blackKey = PreferenceKeys.KEYWORD_BLACKLIST,
        whiteKey = PreferenceKeys.KEYWORD_WHITELIST,
        allowLabel = "Белый список"
    ),
    HASHTAG(
        title = "Хештеги",
        subtitle = "Фильтрация по тегам публикаций",
        hint = "#хештег",
        blackKey = PreferenceKeys.HASHTAG_BLACKLIST,
        whiteKey = PreferenceKeys.HASHTAG_WHITELIST,
        allowLabel = "Белый список"
    ),
    AUTHOR(
        title = "Авторы",
        subtitle = "Скрывайте публикации отдельных авторов",
        hint = "имя автора",
        blackKey = PreferenceKeys.AUTHOR_BLACKLIST,
        whiteKey = PreferenceKeys.AUTHOR_WHITELIST,
        allowLabel = "Белый список"
    )
}

@Composable
fun FilterListScreen(navController: NavHostController, kind: FilterKind) {
    val vm: SettingsViewModel = viewModel()

    val blackFlow = remember(kind) { vm.filterList(kind.blackKey) }
    val whiteFlow = remember(kind) { vm.filterList(kind.whiteKey) }
    val black by blackFlow.collectAsState()
    val white by whiteFlow.collectAsState()

    var input by remember { mutableStateOf("") }
    var targetWhitelist by remember { mutableStateOf(false) }

    val validationError = remember(input, kind) { validate(kind, input) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        KupuTopBar(
            title = kind.title,
            subtitle = "Скрыто: ${black.size} • Разрешено: ${white.size}",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InfoBanner(text = kind.subtitle)
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Добавить правило",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(kind.hint) },
                            singleLine = true,
                            isError = validationError != null && input.isNotBlank(),
                            supportingText = {
                                if (validationError != null && input.isNotBlank()) {
                                    Text(validationError)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { })
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SegmentedOptions(
                            options = listOf("Скрывать", kind.allowLabel),
                            selectedIndex = if (targetWhitelist) 1 else 0,
                            onSelect = { targetWhitelist = it == 1 }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val key = if (targetWhitelist) kind.whiteKey else kind.blackKey
                                vm.addFilter(key, input)
                                input = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = input.isNotBlank() && validationError == null,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Добавить")
                        }
                    }
                }
            }

            item { SectionHeader("Скрываемые — ${black.size}") }

            if (black.isEmpty()) {
                item {
                    Text(
                        "Пока нет правил. Добавьте первое правило выше.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            items(black) { value ->
                RuleRow(
                    value = value,
                    color = MaterialTheme.colorScheme.error,
                    label = "Скрыто",
                    onDelete = { vm.removeFilter(kind.blackKey, value) }
                )
            }

            item { SectionHeader("Разрешённые — ${white.size}") }

            if (white.isEmpty()) {
                item {
                    Text(
                        "Белый список пуст.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            items(white) { value ->
                RuleRow(
                    value = value,
                    color = MaterialTheme.colorScheme.tertiary,
                    label = "Разрешено",
                    onDelete = { vm.removeFilter(kind.whiteKey, value) }
                )
            }

            if (black.isNotEmpty() || white.isNotEmpty()) {
                item {
                    TextButton(
                        onClick = {
                            vm.clearFilters(kind.blackKey)
                            vm.clearFilters(kind.whiteKey)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Очистить все правила")
                    }
                }
            }
        }
    }
}

private fun validate(kind: FilterKind, value: String): String? {
    val trimmed = value.trim()
    return when {
        trimmed.isEmpty() -> null
        trimmed.length > 100 -> "Слишком длинное правило (макс. 100)"
        kind == FilterKind.HASHTAG && !trimmed.startsWith("#") -> "Хештег должен начинаться с #"
        kind == FilterKind.AUTHOR && trimmed.contains("@") -> "Укажите имя без @"
        else -> null
    }
}

@Composable
private fun RuleRow(
    value: String,
    color: Color,
    label: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                StatusBadge(text = label, color = color)
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}