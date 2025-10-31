package me.camilanino.lumos.repository

import me.camilanino.lumos.model.Quote

class QuoteRepository {

    // Lista mutable que simula una base de datos local
    private val quoteList = mutableListOf<Quote>()

    // Devuelve todas las frases
    fun getQuotes(): List<Quote> {
        return quoteList
    }

    // Agrega una nueva frase
    fun addQuote(quote: Quote) {
        quoteList.add(quote)
    }

    // Elimina una frase por ID
    fun deleteQuote(id: Int) {
        quoteList.removeAll { it.id == id }
    }
}
