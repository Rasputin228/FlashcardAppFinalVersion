package com.example.flashcardapp.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.flashcardapp.ui.viewmodels.CardViewModel
import com.example.flashcardapp.ui.viewmodels.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    cardViewModel: CardViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    onNavigateToAddCard: () -> Unit,
    onNavigateToEditCard: (Int) -> Unit
) {
    val cards by cardViewModel.allCards.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var showBackgroundSettingsSheet by remember { mutableStateOf(false) }

    /**
     * ИЗМЕНЕНИЕ №1: Лаунчер теперь использует OpenDocument и вызывает новую функцию ViewModel
     */
    val backgroundImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        settingsViewModel.onBackgroundImageSelected(uri)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Карточки для обучения") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showBottomSheet = true }) {
                Icon(Icons.Default.Menu, contentDescription = "Меню")
            }
        },
        floatingActionButtonPosition = FabPosition.Start
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (cards.isNotEmpty()) {
                val pagerState = rememberPagerState(pageCount = { cards.size })
                Text(
                    text = "Карточка ${pagerState.currentPage + 1} из ${cards.size}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { page ->
                    val card = cards[page]
                    var showDeleteDialog by remember { mutableStateOf(false) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Flashcard(
                                frontText = card.frontText,
                                backText = card.backText,
                                imageUri = card.imageUri
                            )
                        }
                        Row(
                            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(onClick = { onNavigateToEditCard(card.id) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    }

                    if (showDeleteDialog) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog = false },
                            title = { Text("Удалить карточку?") },
                            text = { Text("Это действие нельзя будет отменить.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    cardViewModel.deleteCard(card)
                                    showDeleteDialog = false
                                }) { Text("Удалить") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") }
                            }
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Добавьте первую карточку, нажав на меню",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(onDismissRequest = { showBottomSheet = false }, sheetState = sheetState) {
            ListItem(
                headlineContent = { Text("Добавить карточку") },
                leadingContent = { Icon(Icons.Default.AddCircle, contentDescription = null) },
                modifier = Modifier.clickable {
                    onNavigateToAddCard()
                    scope.launch { sheetState.hide() }.invokeOnCompletion { if (!sheetState.isVisible) { showBottomSheet = false } }
                }
            )
            ListItem(
                headlineContent = { Text("Настройки фона") },
                leadingContent = { Icon(Icons.Default.Tune, contentDescription = null) },
                modifier = Modifier.clickable {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                            showBackgroundSettingsSheet = true
                        }
                    }
                }
            )
        }
    }

    if (showBackgroundSettingsSheet) {
        val backgroundSettings by settingsViewModel.backgroundSettings.collectAsState()
        val brightness = backgroundSettings.second

        ModalBottomSheet(onDismissRequest = { showBackgroundSettingsSheet = false }) {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Настройки фона", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                /**
                 * ИЗМЕНЕНИЕ №2: Кнопка теперь передает в лаунчер массив MIME-типов
                 */
                Button(onClick = { backgroundImagePicker.launch(arrayOf("image/*")) }) {
                    Text("Выбрать изображение")
                }
                Spacer(Modifier.height(16.dp))
                Text("Яркость: ${"%.2f".format(brightness)}")
                Slider(
                    value = brightness,
                    onValueChange = { settingsViewModel.setBackgroundBrightness(it) },
                    valueRange = 0f..1f
                )
            }
        }
    }
}

// Компонент Flashcard остается без изменений
@Composable
fun Flashcard(frontText: String, backText: String, imageUri: String? = null) {
    var isFlipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(targetValue = if (isFlipped) 180f else 0f, label = "rotation")

    Card(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .aspectRatio(0.7f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 8 * density
            }
            .clickable { isFlipped = !isFlipped },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        if (rotation <= 90f) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!imageUri.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(Uri.parse(imageUri)),
                        contentDescription = frontText,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Text(text = frontText, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = backText,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { rotationY = 180f }.padding(16.dp)
                )
            }
        }
    }
}
