package com.example.blockcall.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.blockcall.viewmodel.MainViewModel

@Composable
fun WhitelistScreen(viewModel: MainViewModel) {
    val whitelist by viewModel.whitelist.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Text("Añadir a Lista Blanca")
        }

        LazyColumn {
            items(whitelist) { entry ->
                ListItem(
                    headlineContent = { Text(entry.number) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.removeWhitelist(entry) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (showDialog) {
        AddWhitelistDialog(
            onDismiss = { showDialog = false },
            onConfirm = { number ->
                viewModel.addWhitelist(number)
                showDialog = false
            }
        )
    }
}

@Composable
fun AddWhitelistDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var number by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir a Lista Blanca") },
        text = {
            TextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("Número de teléfono") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { if (number.isNotBlank()) onConfirm(number) }) {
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
