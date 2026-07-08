package com.example.protodatastorecodelab.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Date

object TasksRepository {

    // Lista de tarefas de exemplo (hardcoded para simplificar)
    val tasks: Flow<List<Task>> = flowOf(
        listOf(
            Task("Estudar Proto DataStore", Date(2025, 6, 1), priority = 1, completed = false),
            Task("Fazer relatório",         Date(2025, 5, 15), priority = 2, completed = true),
            Task("Rever apontamentos",      Date(2025, 5, 20), priority = 3, completed = false),
            Task("Testar a app",            Date(2025, 6, 10), priority = 1, completed = true),
        )
    )
}