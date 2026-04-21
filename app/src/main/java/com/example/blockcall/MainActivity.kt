package com.example.blockcall

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blockcall.data.AppDatabase
import com.example.blockcall.data.repository.BlockRepository
import com.example.blockcall.ui.screens.BlacklistScreen
import com.example.blockcall.ui.screens.LogsScreen
import com.example.blockcall.ui.screens.SettingsScreen
import com.example.blockcall.ui.screens.WhitelistScreen
import com.example.blockcall.ui.theme.BlockCallTheme
import com.example.blockcall.viewmodel.MainViewModel
import com.example.blockcall.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val repository = BlockRepository(database.blockDao())
        val factory = MainViewModelFactory(repository)

        setContent {
            BlockCallTheme {
                MainApp(factory)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(factory: MainViewModelFactory) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel(factory = factory)
    val context = LocalContext.current

    var currentTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bloqueados", "Permitidos", "Historial", "Ajustes")
    val routes = listOf("blacklist", "whitelist", "logs", "settings")
    val icons = listOf(Icons.Default.Block, Icons.Default.CheckCircle, Icons.Default.History, Icons.Default.Settings)

    // Role Manager request for Call Screening
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(context, "Servicio de bloqueo activado", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Se requiere permiso para bloquear llamadas", Toast.LENGTH_LONG).show()
        }
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            requestCallScreeningRole(context, roleLauncher)
        }
    }

    LaunchedEffect(Unit) {
        val permissionsNeeded = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_PHONE_STATE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ANSWER_PHONE_CALLS) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.ANSWER_PHONE_CALLS)
            }
        }

        if (permissionsNeeded.isNotEmpty()) {
            permissionLauncher.launch(permissionsNeeded.toTypedArray())
        } else {
            requestCallScreeningRole(context, roleLauncher)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BlockCall") })
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label) },
                        selected = currentTab == index,
                        onClick = {
                            currentTab = index
                            navController.navigate(routes[index]) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "blacklist",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("blacklist") { BlacklistScreen(viewModel) }
            composable("whitelist") { WhitelistScreen(viewModel) }
            composable("logs") { LogsScreen(viewModel) }
            composable("settings") { SettingsScreen(viewModel) }
        }
    }
}

private fun requestCallScreeningRole(context: Context, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true &&
            !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            launcher.launch(intent)
        }
    }
}
