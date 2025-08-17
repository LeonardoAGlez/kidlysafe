package com.example.h20.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.h20.ui.theme.H20Theme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    onNavigateBack: () -> Unit,
    // logViewModel: LogViewModel = viewModel() // Descomenta si usas ViewModel
) {
    // val logEntries by logViewModel.logs.collectAsState() // Descomenta si usas ViewModel

    // Datos de ejemplo si no usas ViewModel por ahora
    val logEntries = listOf(
        "2023-10-27 10:00: Servicio iniciado",
        "2023-10-27 10:05: Captura de pantalla realizada",
        "2023-10-27 10:05: Intento de acceso a configuración bloqueado",
        "2023-10-27 10:10: Usuario abrió YouTube",
        "2023-10-27 10:15: Servicio detenido"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registros de Actividad") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        if (logEntries.isEmpty()) {
            EmptyLogView(modifier = Modifier.padding(innerPadding))
        } else {
            LogListView(
                logEntries = logEntries,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun LogListView(logEntries: List<String>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(logEntries) { logEntry ->
            LogItem(logEntry)
        }
    }
}
@Composable
fun LogItem(logEntry: String, modifier: Modifier = Modifier) {
    Text(
        text = logEntry,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun EmptyLogView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No hay registros disponibles.",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Las actividades se mostrarán aquí una vez que ocurran.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
@Preview(showBackground = true)
@Composable
fun LogsScreenPreview() {
    H20Theme {
        LogsScreen(onNavigateBack = {})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun EmptyLogScreenPreview() {
    H20Theme {
        // Para previsualizar el estado vacío, puedes pasar una lista vacía
        // o modificar LogsScreen para aceptar una lista directamente para el preview.
        // Aquí, vamos a mostrar directamente EmptyLogView para simplificar.
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Registros de Actividad") })
            }
        ) { innerPadding ->
            EmptyLogView(Modifier.padding(innerPadding))
        }
    }
}
