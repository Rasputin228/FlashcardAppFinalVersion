package com.example.flashcardapp

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import coil.compose.rememberAsyncImagePainter
import com.example.flashcardapp.ui.screens.AddEditCardScreen
import com.example.flashcardapp.ui.screens.MainScreen
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import com.example.flashcardapp.ui.viewmodels.CardViewModel
import com.example.flashcardapp.ui.viewmodels.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlashcardAppTheme {
                val settingsViewModel: SettingsViewModel = viewModel()
                val backgroundSettings by settingsViewModel.backgroundSettings.collectAsState()
                val imageUriString = backgroundSettings.first
                val brightness = backgroundSettings.second

                @Composable
                fun BackgroundWrapper(content: @Composable () -> Unit) {
                    val context = LocalContext.current
                    var uriToDisplay by remember { mutableStateOf<Uri?>(null) }

                    // LaunchedEffect будет проверять разрешение при каждом изменении URI
                    LaunchedEffect(imageUriString) {
                        if (imageUriString.isNullOrEmpty()) {
                            uriToDisplay = null
                            return@LaunchedEffect
                        }

                        val uri = Uri.parse(imageUriString)

                        // ИСПРАВЛЕНИЕ: Новый, надежный способ проверки разрешения
                        val hasPermission = withContext(Dispatchers.IO) {
                            try {
                                // Пытаемся получить доступ к метаданным файла.
                                // Если это сработает, значит разрешение есть.
                                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                                    // Мы не делаем ничего с курсором, просто сам факт его получения
                                    // подтверждает наличие разрешения. Блок .use {} автоматически его закроет.
                                    true
                                } ?: false
                            } catch (e: SecurityException) {
                                // Если система бросает SecurityException - разрешения точно нет.
                                Log.e("MainActivity", "SecurityException: Permission check failed for $uri", e)
                                false
                            }
                        }

                        if (hasPermission) {
                            uriToDisplay = uri
                            Log.d("MainActivity", "Permission OK for URI: $uri")
                        } else {
                            uriToDisplay = null
                            Log.w("MainActivity", "Permission LOST for URI: $uri. Clearing background.")
                            // Опционально: очищаем "сломанную" ссылку из настроек,
                            // чтобы не проверять ее каждый раз при запуске.
                            settingsViewModel.setBackgroundImage(null)
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (uriToDisplay != null) {
                            Image(
                                painter = rememberAsyncImagePainter(uriToDisplay),
                                contentDescription = "Фоновое изображение",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.Black.copy(alpha = 1.0f - brightness)
                        ) {}
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.Transparent
                        ) {
                            content()
                        }
                    }
                }

                BackgroundWrapper {
                    val navController = rememberNavController()
                    val cardViewModel: CardViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "main_screen") {
                        composable("main_screen") {
                            MainScreen(
                                cardViewModel = cardViewModel,
                                settingsViewModel = settingsViewModel,
                                onNavigateToAddCard = { navController.navigate("add_edit_screen") },
                                onNavigateToEditCard = { cardId -> navController.navigate("add_edit_screen/$cardId") }
                            )
                        }
                        composable(
                            route = "add_edit_screen/{cardId}",
                            arguments = listOf(navArgument("cardId") {
                                type = NavType.StringType
                                nullable = true
                            })
                        ) { backStackEntry ->
                            val cardId = backStackEntry.arguments?.getString("cardId")?.toIntOrNull()
                            AddEditCardScreen(
                                cardViewModel = cardViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                cardId = cardId
                            )
                        }
                        composable(route = "add_edit_screen") {
                            AddEditCardScreen(
                                cardViewModel = cardViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}