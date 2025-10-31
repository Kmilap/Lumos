package me.camilanino.lumos.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import me.camilanino.lumos.model.Quote
import me.camilanino.lumos.repository.QuoteRepository

class QuoteViewModel : ViewModel() {

    private val repository = QuoteRepository()

    // Estado observable de las frases
    private val _quotes = MutableStateFlow<List<Quote>>(emptyList())
    val quotes: StateFlow<List<Quote>> = _quotes

    init {
        // Cargar datos iniciales
        loadQuotes()
    }

    // Obtiene las frases del repositorio
    private fun loadQuotes() {
        _quotes.value = repository.getQuotes().toList()
    }

    // Agrega una nueva frase (sin reemplazar el estado anterior)
    fun addQuote(text: String, colorTag: String, date: String) {
        val newId = if (_quotes.value.isEmpty()) 1 else _quotes.value.maxOf { it.id } + 1
        val newQuote = Quote(
            id = newId,
            text = text,
            colorTag = colorTag,
            date = date
        )

        repository.addQuote(newQuote)
        // Crear una nueva lista (para que el StateFlow emita un nuevo estado)
        _quotes.value = _quotes.value + newQuote
    }

    // Elimina una frase específica
    fun deleteQuote(id: Int) {
        repository.deleteQuote(id)
        // Refrescar el estado eliminando del flujo también
        _quotes.value = _quotes.value.filterNot { it.id == id }
    }
}
