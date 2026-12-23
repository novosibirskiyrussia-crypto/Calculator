package dev.dart.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class HistoryEntry(val expr: String, val result: String)

private val Context.historyStore: DataStore<Preferences> by preferencesDataStore("calc_history")

class HistoryRepo(context: Context) {
    private val ds = context.applicationContext.historyStore

    private object K {
        val entries = stringPreferencesKey("entries")
    }

    val flow: Flow<List<HistoryEntry>> = ds.data.map { p ->
        p[K.entries].orEmpty().lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split('\t', limit = 2)
                if (parts.size == 2) HistoryEntry(parts[0], parts[1]) else null
            }
            .toList()
    }

    suspend fun save(entries: List<HistoryEntry>) {
        ds.edit {
            it[K.entries] = entries.joinToString("\n") { "${it.expr}\t${it.result}" }
        }
    }
}
