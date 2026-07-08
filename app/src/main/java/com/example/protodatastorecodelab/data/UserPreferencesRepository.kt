package com.example.protodatastorecodelab.data

import android.util.Log
import androidx.datastore.core.DataStore
import com.example.protodatastorecodelab.UserPreferences
import com.example.protodatastorecodelab.UserPreferences.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

private const val TAG = "UserPreferencesRepo"

class UserPreferencesRepository(
    private val userPreferencesStore: DataStore<UserPreferences>
) {

    // Expõe as preferências como Flow — emite sempre que há mudança
    val userPreferencesFlow: Flow<UserPreferences> = userPreferencesStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e(TAG, "Erro ao ler preferências.", exception)
                emit(UserPreferences.getDefaultInstance())
            } else {
                throw exception
            }
        }

    // Atualiza o campo show_completed
    suspend fun updateShowCompleted(showCompleted: Boolean) {
        userPreferencesStore.updateData { preferences ->
            preferences.toBuilder()
                .setShowCompleted(showCompleted)
                .build()
        }
    }

    // Atualiza a ordenação por prazo
    suspend fun enableSortByDeadline(enable: Boolean) {
        userPreferencesStore.updateData { preferences ->
            val currentOrder = preferences.sortOrder
            val newSortOrder = if (enable) {
                if (currentOrder == SortOrder.BY_PRIORITY)
                    SortOrder.BY_DEADLINE_AND_PRIORITY
                else
                    SortOrder.BY_DEADLINE
            } else {
                if (currentOrder == SortOrder.BY_DEADLINE_AND_PRIORITY)
                    SortOrder.BY_PRIORITY
                else
                    SortOrder.NONE
            }
            preferences.toBuilder().setSortOrder(newSortOrder).build()
        }
    }

    // Atualiza a ordenação por prioridade
    suspend fun enableSortByPriority(enable: Boolean) {
        userPreferencesStore.updateData { preferences ->
            val currentOrder = preferences.sortOrder
            val newSortOrder = if (enable) {
                if (currentOrder == SortOrder.BY_DEADLINE)
                    SortOrder.BY_DEADLINE_AND_PRIORITY
                else
                    SortOrder.BY_PRIORITY
            } else {
                if (currentOrder == SortOrder.BY_DEADLINE_AND_PRIORITY)
                    SortOrder.BY_DEADLINE
                else
                    SortOrder.NONE
            }
            preferences.toBuilder().setSortOrder(newSortOrder).build()
        }
    }
}