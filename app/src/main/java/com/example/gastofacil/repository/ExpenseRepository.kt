package com.example.gastofacil.repository


import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gastofacil.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ESTA LÍNEA CREA dataStore (EXTENSIÓN DE CONTEXT)
private val Context.dataStore by preferencesDataStore(
    name = "expenses_datastore"
)

class ExpenseRepository(private val context: Context) {

    private val EXPENSES_KEY = stringPreferencesKey("expenses")

    // READ: leer gastos desde DataStore
    val expensesFlow: Flow<List<Expense>> =
        context.dataStore.data.map { preferences ->
            val raw = preferences[EXPENSES_KEY] ?: ""
            decode(raw)
        }

    // CREATE / UPDATE / DELETE: guardar lista completa
    suspend fun saveExpenses(expenses: List<Expense>) {
        context.dataStore.edit { preferences ->
            preferences[EXPENSES_KEY] = encode(expenses)
        }
    }

    // -------------------------
    // CONVERTIR LISTA A TEXTO
    // -------------------------
    private fun encode(list: List<Expense>): String {
        return list.joinToString(";;") { e ->
            "${e.id}|${e.amount}|${safe(e.category)}|${safe(e.description)}|${safe(e.date)}"
        }
    }

    // -------------------------
    // CONVERTIR TEXTO A LISTA
    // -------------------------
    private fun decode(raw: String): List<Expense> {
        if (raw.isBlank()) return emptyList()

        return raw.split(";;").mapNotNull { row ->
            val parts = row.split("|")
            if (parts.size != 5) return@mapNotNull null

            Expense(
                id = parts[0].toInt(),
                amount = parts[1].toDouble(),
                category = parts[2],
                description = parts[3],
                date = parts[4]
            )
        }
    }

    private fun safe(text: String): String {
        return text.replace("|", "/").replace(";;", ";")
    }
}