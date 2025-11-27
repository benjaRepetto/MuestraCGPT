package com.example.nutriapp.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nutriapp.ui.screens.*
import com.example.nutriapp.viewmodel.AuthViewModel
import com.example.nutriapp.viewmodel.PatientViewModel
import com.example.nutriapp.viewmodel.ThemeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriAppNav(
    patientVm: PatientViewModel,
    authVm: AuthViewModel,
    themeVm: ThemeViewModel
) {
    val nav = rememberNavController()
    val authState by authVm.authState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Si no está logueado, mostrar pantalla de login
    if (!authState.isLoggedIn) {
        LoginScreen(
            authViewModel = authVm,
            onLoginSuccess = { nav.navigate("form") }
        )
        return
    }

    // Menú lateral
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "NutriApp",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                    
                    Text(
                        authState.userProfile?.email ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (authState.userProfile?.isAdmin == true) {
                        Text(
                            "ADMINISTRADOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Registro de paciente") },
                        selected = false,
                        onClick = {
                            nav.navigate("form")
                            scope.launch { drawerState.close() }
                        }
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = { Text("Lista de pacientes") },
                        selected = false,
                        onClick = {
                            nav.navigate("list")
                            scope.launch { drawerState.close() }
                        }
                    )

                    // Solo admin puede crear usuarios
                    if (authState.userProfile?.isAdmin == true) {
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                            label = { Text("Crear usuario") },
                            selected = false,
                            onClick = {
                                nav.navigate("create_user")
                                scope.launch { drawerState.close() }
                            }
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Configuración") },
                        selected = false,
                        onClick = {
                            nav.navigate("settings")
                            scope.launch { drawerState.close() }
                        }
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                        label = { Text("Cerrar sesión") },
                        selected = false,
                        onClick = {
                            authVm.logout()
                            scope.launch { drawerState.close() }
                        }
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("NutriApp") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val current by nav.currentBackStackEntryAsState()
                    val route = current?.destination?.route
                    NavigationBarItem(
                        selected = route == "form",
                        onClick = { nav.navigate("form") { launchSingleTop = true } },
                        label = { Text("Registro") },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = route == "list",
                        onClick = { nav.navigate("list") { launchSingleTop = true } },
                        label = { Text("Pacientes") },
                        icon = { Icon(Icons.Default.List, contentDescription = null) }
                    )
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = "form",
                modifier = Modifier.padding(padding)
            ) {
                composable("form") {
                    val backStackEntry = nav.currentBackStackEntry!!
                    val photo by backStackEntry.savedStateHandle
                        .getStateFlow("photo", "")
                        .collectAsState()

                    LaunchedEffect(photo) {
                        if (photo.isNotBlank()) {
                            patientVm.onChange { it.copy(photoUri = photo) }
                            backStackEntry.savedStateHandle["photo"] = ""
                        }
                    }

                    PatientFormScreen(
                        vm = patientVm,
                        onOpenCamera = { nav.navigate("camera") },
                        onBack = { scope.launch { drawerState.open() } }
                    )
                }

                composable("list") {
                    PatientListScreen(patientVm) { id ->
                        nav.navigate("result/$id")
                    }
                }

                composable(
                    route = "result/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStack ->
                    val id = backStack.arguments?.getInt("id")!!
                    val patients by patientVm.pacientes.collectAsState()
                    val p = patients.firstOrNull { it.id == id }
                    if (p != null) {
                        ResultsScreen(
                            patient = p,
                            vm = patientVm,
                            onOpenHistory = { nid -> nav.navigate("history/$nid") },
                            onDeleted = { nav.popBackStack() },
                            onOpenCamera = { nav.navigate("camera") },
                            onBack = { nav.popBackStack() }
                        )
                    }
                }

                composable(
                    route = "history/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStack ->
                    val id = backStack.arguments?.getInt("id")!!
                    WeightHistoryScreen(patientVm, id, onBack = { nav.popBackStack() })
                }

                composable("camera") {
                    CameraCaptureScreen(
                        onResult = { uri ->
                            nav.previousBackStackEntry?.savedStateHandle?.set("photo", uri)
                            nav.popBackStack()
                        },
                        onCancel = { nav.popBackStack() }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        themeViewModel = themeVm,
                        onBack = { nav.popBackStack() }
                    )
                }

                // Solo admin puede acceder
                composable("create_user") {
                    if (authState.userProfile?.isAdmin == true) {
                        CreateUserScreen(
                            authViewModel = authVm,
                            onBack = { nav.popBackStack() }
                        )
                    } else {
                        // Redirigir si no es admin
                        LaunchedEffect(Unit) {
                            nav.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
