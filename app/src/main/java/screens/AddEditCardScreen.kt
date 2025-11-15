package com.example.flashcardapp.ui.screens
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.flashcardapp.ui.viewmodels.CardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCardScreen(
    cardViewModel: CardViewModel,
    onNavigateBack: () -> Unit,
    cardId: Int? = null
) {
    val isEditing = cardId != null
    var frontText by remember { mutableStateOf("") }
    var backText by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    if (isEditing) {
        LaunchedEffect(key1 = cardId) {
            cardViewModel.getCardById(cardId!!)?.collect { card ->
                if (card != null) {
                    frontText = card.frontText
                    backText = card.backText
                    imageUri = card.imageUri?.let { Uri.parse(it) }
                }
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) imageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Редактировать карточку" else "Новая карточка") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (frontText.isNotBlank() && backText.isNotBlank()) {
                    if (isEditing) {
                        cardViewModel.updateCard(cardId!!, frontText, backText, imageUri?.toString())
                    } else {
                        cardViewModel.addCard(frontText, backText, imageUri?.toString())
                    }
                    onNavigateBack()
                }
            }) { Icon(Icons.Default.Done, contentDescription = "Сохранить") }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = frontText,
                onValueChange = { frontText = it },
                label = { Text("Вопрос или слово") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = backText,
                onValueChange = { backText = it },
                label = { Text("Ответ или перевод") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Выбранное изображение",
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Button(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text(if (imageUri == null) "Добавить изображение" else "Изменить изображение")
            }
        }
    }
}