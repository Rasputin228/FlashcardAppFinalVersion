package com.example.flashcardapp.ui.viewmodels
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CardViewModel(application: Application) : AndroidViewModel(application) {
    private val cardDao = AppDatabase.getDatabase(application).cardDao()

    val allCards = cardDao.getAllCards().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    fun addCard(frontText: String, backText: String, imageUri: String?) {
        viewModelScope.launch {
            cardDao.insertCard(Card(frontText = frontText, backText = backText, imageUri = imageUri))
        }
    }

    fun deleteCard(card: Card) { viewModelScope.launch { cardDao.deleteCard(card) } }

    fun updateCard(id: Int, frontText: String, backText: String, imageUri: String?) {
        viewModelScope.launch {
            cardDao.updateCard(Card(id = id, frontText = frontText, backText = backText, imageUri = imageUri))
        }
    }

    fun getCardById(id: Int): Flow<Card?> = cardDao.getCardById(id)
}