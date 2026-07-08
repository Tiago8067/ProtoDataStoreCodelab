package com.example.protodatastorecodelab

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.example.protodatastorecodelab.data.Task
import com.example.protodatastorecodelab.data.UserPreferencesRepository
import com.example.protodatastorecodelab.data.UserPreferencesSerializer
import com.example.protodatastorecodelab.ui.TasksViewModel

// Cria a instância singleton do DataStore — fica aqui fora da classe
private val Context.userPreferencesStore: DataStore<UserPreferences> by dataStore(
    fileName = "user_prefs.pb",
    serializer = UserPreferencesSerializer
)
class MainActivity : ComponentActivity() {
    // Cria o ViewModel passando o repositório com o DataStore
    private val viewModel: TasksViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val repository = UserPreferencesRepository(userPreferencesStore)
                @Suppress("UNCHECKED_CAST")
                return TasksViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TasksScreen(viewModel)
            }
        }
    }
}

@Composable
fun TasksScreen(viewModel: TasksViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
        // Botão mostrar/ocultar concluídas
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Mostrar concluídas")
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = uiState.showCompleted,
                onCheckedChange = { viewModel.showCompletedTasks(it) }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Botões de ordenação
        Row {
            Button(onClick = { viewModel.enableSortByDeadline(true) }) {
                Text("Por prazo")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { viewModel.enableSortByPriority(true) }) {
                Text("Por prioridade")
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Ordenação atual: ${uiState.sortOrder.name}",
            style = MaterialTheme.typography.labelMedium)

        Spacer(Modifier.height(8.dp))

        // Lista de tarefas
        LazyColumn {
            items(uiState.tasks) { task ->
                TaskItem(task)
            }
        }
    }
}

@Composable
fun TaskItem(task: Task) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(task.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                "Prioridade: ${task.priority} | Concluída: ${task.completed}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}