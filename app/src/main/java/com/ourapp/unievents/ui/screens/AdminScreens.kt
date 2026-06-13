package com.ourapp.unievents.ui.screens


import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ourapp.unievents.data.model.Event
import com.ourapp.unievents.ui.components.EventHeroImage
import com.ourapp.unievents.ui.navigation.Screen
import com.ourapp.unievents.ui.theme.*
import com.ourapp.unievents.util.ImageStorageHelper
import com.ourapp.unievents.viewmodel.AdminViewModel
import com.ourapp.unievents.viewmodel.EventViewModel
import java.text.SimpleDateFormat
import java.util.*

// =============================================================================
// FIX 6: TimePickerDialog custom — Material3 ne fournit pas ce composable.
// Il encapsule le TimePickerState dans un AlertDialog standard.
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        text = { content() }
    )
}
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    eventViewModel: EventViewModel,
    adminViewModel: AdminViewModel
) {
    val events by eventViewModel.events.collectAsState()
    val categories by adminViewModel.categories.collectAsState()
    val context = LocalContext.current
    val reviews by adminViewModel.allReviews.collectAsState()
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var isBackupLoading by remember { mutableStateOf(false) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
            showRestoreConfirm = true
        }
    }

    if (showRestoreConfirm && pendingRestoreUri != null) {
        AlertDialog(
            onDismissRequest = {
                showRestoreConfirm = false
                pendingRestoreUri = null
            },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Confirmer la restauration") },
            text = {
                Text(
                    "Toutes les données actuelles (événements, avis, catégories) seront remplacées par le fichier choisi. Cette action est irréversible.",
                    textAlign = TextAlign.Start
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingRestoreUri!!
                    showRestoreConfirm = false
                    pendingRestoreUri = null
                    isBackupLoading = true
                    adminViewModel.restoreBackupFromUri(context, uri) { success, message ->
                        isBackupLoading = false
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                }) { Text("Restaurer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRestoreConfirm = false
                    pendingRestoreUri = null
                }) { Text("Annuler") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.background)) {
        GetEventGradientHeader(
            title = "Admin Dashboard",
            subtitle = "Gérez votre plateforme d'événements",
            onLogout = {
                navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    value = "${events.size}",
                    label = "Événements",
                    icon = Icons.Default.CalendarMonth,
                    iconBackground = GetEventColors.Blue,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.AdminEventList.route) }
                )
                StatCard(
                    value = "${reviews.size}",
                    label = "Avis",
                    icon = Icons.Default.Chat,
                    iconBackground = GetEventColors.Green,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.AdminReviews.route) }
                )
                StatCard(
                    value = "${categories.size}",
                    label = "Catégories",
                    icon = Icons.Default.LocalOffer,
                    iconBackground = GetEventColors.Purple,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.CategoryList.route) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = GetEventColors.Purple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Actions rapides", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    QuickActionButton(
                        text = "Créer un événement",
                        icon = Icons.Default.Add,
                        iconBg = GetEventColors.Blue,
                        containerBg = GetEventColors.BlueLight,
                        onClick = { navController.navigate(Screen.EventForm.createRoute(0)) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuickActionButton(
                        text = "Gérer les événements",
                        icon = Icons.Default.List,
                        iconBg = GetEventColors.Purple,
                        containerBg = GetEventColors.PurpleLight,
                        onClick = { navController.navigate(Screen.AdminEventList.route) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuickActionButton(
                        text = "Voir les avis utilisateurs",
                        icon = Icons.Default.Forum,
                        iconBg = GetEventColors.Green,
                        containerBg = GetEventColors.GreenLight,
                        onClick = { navController.navigate(Screen.AdminReviews.route) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    QuickActionButton(
                        text = "Gérer les catégories",
                        icon = Icons.Default.Category,
                        iconBg = Color(0xFFEA580C),
                        containerBg = Color(0xFFFFF7ED),
                        onClick = { navController.navigate(Screen.CategoryList.route) }
                    )
                }
            }

            if (reviews.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text("Avis récents", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                reviews.take(3).forEach { review ->
                    val eventTitle = events.find { it.id == review.eventId }?.title ?: "Événement #${review.eventId}"
                    val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(review.createdAt)
                    ReviewAdminCard(
                        authorName = review.authorName,
                        eventTitle = eventTitle,
                        rating = review.rating,
                        comment = review.comment,
                        dateText = dateText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                TextButton(onClick = { navController.navigate(Screen.AdminReviews.route) }) {
                    Text("Voir tous les avis (${reviews.size})", color = GetEventColors.Green)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = GetEventColors.Blue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sauvegarde & restauration", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Transférez vos données entre deux téléphones sans Internet.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (!isBackupLoading) {
                                isBackupLoading = true
                                adminViewModel.downloadBackup(context) { success, message ->
                                    isBackupLoading = false
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !isBackupLoading
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBackupLoading) "Téléchargement..." else "Télécharger la sauvegarde")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "→ Enregistre un fichier JSON dans Téléchargements/GetEvent/",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !isBackupLoading
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restaurer depuis un fichier")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "→ Choisissez un fichier .json précédemment téléchargé",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Note : les photos d'événements restent sur l'appareil où elles ont été ajoutées.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AdminReviewsScreen(
    navController: NavController,
    adminViewModel: AdminViewModel,
    eventViewModel: EventViewModel
) {
    val reviews by adminViewModel.allReviews.collectAsState()
    val events by eventViewModel.events.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.background)) {
        GetEventGradientHeader(
            title = "Avis utilisateurs",
            subtitle = "${reviews.size} idée(s) et commentaire(s)",
            onBack = { navController.popBackStack() }
        )

        if (reviews.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = GetEventColors.TextSecondary, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Aucun avis pour le moment", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "Les utilisateurs peuvent laisser des idées depuis la fiche d'un événement.",
                        color = GetEventColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OfflineBadge()
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reviews, key = { it.id }) { review ->
                    val eventTitle = events.find { it.id == review.eventId }?.title ?: "Événement #${review.eventId}"
                    ReviewAdminCard(
                        authorName = review.authorName,
                        eventTitle = eventTitle,
                        rating = review.rating,
                        comment = review.comment,
                        dateText = dateFormat.format(review.createdAt)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEventListScreen(navController: NavController, viewModel: EventViewModel) {
    val events by viewModel.events.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Modifier / Supprimer") }) }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(events) { event ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, fontWeight = FontWeight.Bold)
                            Text(event.categoryName)
                        }
                        Row {
                            IconButton(onClick = { navController.navigate(Screen.EventForm.createRoute(event.id)) }) { Text("✏️") }
                            IconButton(onClick = { viewModel.deleteEvent(event) }) { Text("🗑️") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormScreen(
    navController: NavController,
    eventId: Int,
    eventViewModel: EventViewModel,
    adminViewModel: AdminViewModel
) {
    val context = LocalContext.current
    val categories by adminViewModel.categories.collectAsState()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var speaker by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()?.name ?: "") }
    var isEditMode by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var eventLoaded by remember { mutableStateOf(false) }

    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedTime by remember { mutableStateOf("10:00") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val saved = ImageStorageHelper.saveEventImage(context, uri)
            if (saved != null) {
                imagePath = saved
                Toast.makeText(context, "Image enregistrée", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Impossible d'enregistrer l'image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(eventId) {
        if (eventId != 0 && !eventLoaded) {
            eventViewModel.getEventById(eventId).collect { e ->
                e?.let {
                    title = it.title
                    description = it.description
                    location = it.location
                    speaker = it.speaker
                    imagePath = it.imageUrl
                    selectedCategory = it.categoryName
                    isEditMode = true
                    eventLoaded = true
                    val cal = Calendar.getInstance()
                    cal.time = it.date
                    selectedDate = cal
                    selectedTime = it.time
                }
            }
        }
    }

    LaunchedEffect(categories) {
        if (selectedCategory.isEmpty() && categories.isNotEmpty()) {
            selectedCategory = categories.first().name
        }
    }

    var dropdownExpanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Calendar.getInstance().apply { timeInMillis = millis }
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Annuler") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // FIX 6: TimePickerDialog est maintenant défini dans ce fichier (voir ci-dessus)
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.split(":")[0].toInt(),
            initialMinute = selectedTime.split(":")[1].toInt()
        )
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedTime = String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Annuler") } }
        ) {
            TimePicker(state = timePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
            }
            Text(
                if (isEditMode) "Modifier l'événement" else "Créer un événement",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Text("Image de couverture", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            EventHeroImage(
                imagePath = imagePath,
                categoryName = selectedCategory.ifBlank { "Autre" },
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Choisir une photo", fontSize = 13.sp)
            }
            if (imagePath.isNotBlank()) {
                TextButton(onClick = { imagePath = "" }) {
                    Text("Supprimer", fontSize = 13.sp)
                }
            }
        }
        Text(
            "Sélectionnez une image depuis la galerie du téléphone.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = title, onValueChange = { title = it; errorMessage = null }, label = { Text("Titre") }, modifier = Modifier.fillMaxWidth(), isError = title.isEmpty() && errorMessage != null)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { showDatePicker = true }) {
                Text(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate.time))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Date")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { showTimePicker = true }) {
                Text(selectedTime)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Heure")
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(value = location, onValueChange = { location = it; errorMessage = null }, label = { Text("Lieu") }, modifier = Modifier.fillMaxWidth(), isError = location.isEmpty() && errorMessage != null)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = speaker, onValueChange = { speaker = it }, label = { Text("Intervenant") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text("Catégorie") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            selectedCategory = cat.name
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                if (title.isBlank() || location.isBlank()) {
                    errorMessage = "Le titre et le lieu sont obligatoires."
                } else {
                    val event = Event(
                        id = if (isEditMode) eventId else 0,
                        title = title,
                        description = description,
                        date = selectedDate.time,
                        time = selectedTime,
                        location = location,
                        categoryName = selectedCategory,
                        speaker = speaker,
                        imageUrl = imagePath
                    )
                    if (isEditMode) eventViewModel.updateEvent(event) else eventViewModel.addEvent(event)
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Enregistrer") }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    navController: NavController,
    adminViewModel: AdminViewModel,
    eventViewModel: EventViewModel
) {
    val categories by adminViewModel.categories.collectAsState()
    val events by eventViewModel.events.collectAsState()
    var newCategoryName by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Gérer les Catégories") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Nouvelle catégorie") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (newCategoryName.isNotBlank()) {
                        adminViewModel.addCategory(newCategoryName)
                        newCategoryName = ""
                    }
                }) { Text("Ajouter") }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val dynamicCount = events.count { it.categoryName == cat.name }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(cat.name, fontWeight = FontWeight.Bold)
                                Text("$dynamicCount événement(s)", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { adminViewModel.deleteCategory(cat) }) { Text("🗑️") }
                        }
                    }
                }
            }
        }
    }
}