package com.example.blockcall.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.blockcall.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Configuración", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text("Activar Bloqueo", style = MaterialTheme.typography.bodyLarge)
                Text("Habilita o deshabilita la intercepción de llamadas", style = MaterialTheme.typography.bodySmall)
            }
            Switch(
                checked = settings.isBlockingEnabled,
                onCheckedChange = { viewModel.toggleBlocking(it) }
            )
        }

        HorizontalDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text("Bloquear Números Privados", style = MaterialTheme.typography.bodyLarge)
                Text("Bloquea llamadas de números ocultos o privados", style = MaterialTheme.typography.bodySmall)
            }
            Switch(
                checked = settings.blockPrivateNumbers,
                onCheckedChange = { viewModel.toggleBlockPrivate(it) }
            )
        }
    }
}
