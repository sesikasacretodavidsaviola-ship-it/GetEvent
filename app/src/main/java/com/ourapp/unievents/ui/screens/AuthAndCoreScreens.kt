package com.ourapp.unievents.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ourapp.unievents.ui.navigation.Screen
import com.ourapp.unievents.ui.theme.AppTheme
import com.ourapp.unievents.ui.theme.*
import com.ourapp.unievents.viewmodel.ThemeViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(key1 = true) {
        delay(2000)
        navController.navigate(Screen.Login.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HeaderGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text("GetEvent", fontSize = 36.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Text("Événements universitaires", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    var showAdminAuth by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(GetEventColors.Blue),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("GetEvent", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Choisissez votre rôle", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 32.dp))

            if (!showAdminAuth) {
                RoleCard(
                    title = "Utilisateur",
                    description = "Consulter et commenter les événements",
                    icon = Icons.Default.Person,
                    iconTint = GetEventColors.Blue,
                    iconBg = GetEventColors.BlueLight,
                    onClick = { navController.navigate(Screen.UserHome.route) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                RoleCard(
                    title = "Administrateur",
                    description = "Gérer la plateforme et consulter les avis",
                    icon = Icons.Default.Shield,
                    iconTint = GetEventColors.Purple,
                    iconBg = GetEventColors.PurpleLight,
                    onClick = { showAdminAuth = true }
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Connexion Admin", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Mot de passe", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; isError = false },
                            placeholder = { Text("admin123", color = GetEventColors.TextSecondary.copy(alpha = 0.5f)) },
                            visualTransformation = PasswordVisualTransformation(),
                            isError = isError,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GetEventColors.Purple,
                                cursorColor = GetEventColors.Purple
                            ),
                            singleLine = true
                        )
                        Text("Indice : admin123", style = MaterialTheme.typography.bodySmall, color = GetEventColors.TextSecondary)
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { showAdminAuth = false },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Retour") }
                            Button(
                                onClick = {
                                    if (password == "admin123") {
                                        navController.navigate(Screen.AdminDashboard.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    } else { isError = true }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GetEventColors.Purple)
                            ) { Text("Connexion", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            OfflineBadge()
        }
    }
}

@Composable
fun SettingsScreen(navController: NavController, themeViewModel: ThemeViewModel) {
    val isDark by themeViewModel.isDarkMode.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.background)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(SettingsHeaderGradient)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Paramètres", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
        }

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            SettingsSectionCard(
                title = "Apparence",
                icon = Icons.Default.LightMode,
                iconTint = Color(0xFFD97706)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mode sombre", color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = isDark,
                        onCheckedChange = { themeViewModel.setDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = GetEventColors.Purple)
                    )
                }
            }

            SettingsSectionCard(
                title = "Langue",
                icon = Icons.Default.Language,
                iconTint = GetEventColors.Blue
            ) {
                OutlinedTextField(
                    value = "Français",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
                )
            }

            SettingsSectionCard(
                title = "Informations",
                icon = Icons.Default.Info,
                iconTint = GetEventColors.Purple
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("1.0.0", color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Développeur", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("GetEvent Team", color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OfflineBadge()
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate(Screen.Login.route) { popUpTo(0) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GetEventColors.Purple)
            ) {
                Text("Déconnexion / Changer de rôle")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
