package com.example.blockcall.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.blockcall.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogsScreen(viewModel: MainViewModel) {
    val logs by viewModel.callLogs.collectAsState()
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize()) {
        if (logs.isNotEmpty()) {
            TextButton(
                onClick = { viewModel.clearLogs() },
                modifier = Modifier.padding(8.dp).fillMaxWidth()
            ) {
                Text("Limpiar Historial")
            }
        }

        LazyColumn {
            items(logs) { log ->
                ListItem(
                    headlineContent = { Text(log.number) },
                    supportingContent = {
                        Column {
                            Text(sdf.format(Date(log.timestamp)))
                            log.reason?.let { Text("Motivo: $it", style = MaterialTheme.typography.bodySmall) }
                        }
                    },
                    trailingContent = {
                        Text(
                            text = if (log.blocked) "BLOQUEADA" else "PERMITIDA",
                            color = if (log.blocked) Color.Red else Color.Green,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
