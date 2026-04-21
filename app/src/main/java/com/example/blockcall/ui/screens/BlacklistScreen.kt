package com.example.blockcall.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.blockcall.data.entity.BlacklistEntry
import com.example.blockcall.viewmodel.MainViewModel

@Composable
fun BlacklistScreen(viewModel: MainViewModel) {
    val blacklist by viewModel.blacklist.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Text("Añadir a Lista Negra")
        }

        LazyColumn {
            items(blacklist) { entry ->
                ListItem(
                    headlineContent = { Text(entry.pattern) },
                    supportingContent = { Text(if (entry.isPrefix) "Prefijo" else "Número completo") },
                    trailingContent = {
                        IconButton(onClick = { viewModel.removeBlacklist(entry) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (showDialog) {
        AddBlacklistDialog(
            onDismiss = { showDialog = false },
            onConfirm = { pattern, isPrefix ->
                viewModel.addBlacklist(pattern, isPrefix)
                showDialog = false
            }
        )
    }
}

@Composable
fun AddBlacklistDialog(onDismiss: () -> Unit, onConfirm: (String, Boolean) -> Unit) {
    var pattern by remember { mutableStateOf("") }
    var isPrefix by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir a Lista Negra") },
        text = {
            Column {
                TextField(
                    value = pattern,
                    onValueChange = { pattern = it },
                    label = { Text("Número o Prefijo") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Checkbox(checked = isPrefix, onCheckedChange = { isPrefix = it })
                    Text("Es un prefijo")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (pattern.isNotBlank()) onConfirm(pattern, isPrefix) }) {
                Text("Añadir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
