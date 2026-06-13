package com.ourapp.unievents.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ourapp.unievents.data.model.Review
import com.ourapp.unievents.ui.components.EventHeroImage
import com.ourapp.unievents.ui.components.EventImage
import com.ourapp.unievents.ui.navigation.Screen
import com.ourapp.unievents.ui.theme.*
import com.ourapp.unievents.viewmodel.AdminViewModel
import com.ourapp.unievents.viewmodel.EventViewModel
import com.ourapp.unievents.viewmodel.ReviewViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun UserHomeScreen(navController: NavController, viewModel: EventViewModel) {
    val events by viewModel.events.collectAsState()
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.background)) {
        GetEventGradientHeader(
            title = "GetEvent",
            subtitle = "Découvrez les événements universitaires",
            onLogout = {
                navController.navigate(Screen.Login.route) { popUpTo(0) }
            },
            trailing = {
                IconButton(
                    onClick = { navController.navigate(Screen.Settings.route) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Paramètres", tint = Color.White)
                }
            }
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Événements à venir", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = { navController.navigate(Screen.EventList.route) }) {
                        Text("Voir tout", color = GetEventColors.Blue)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (events.isEmpty()) {
                    Text("Aucun événement disponible.", color = GetEventColors.TextSecondary)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(events.take(5)) { event ->
                            Surface(
                                onClick = { navController.navigate(Screen.EventDetail.createRoute(event.id)) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    EventImage(
                                        imagePath = event.imageUrl,
                                        categoryName = event.categoryName,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(event.title, fontWeight = FontWeight.Bold, color = GetEventColors.TextPrimary)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = GetEventColors.TextSecondary, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${dateFormat.format(event.date)}", fontSize = 13.sp, color = GetEventColors.TextSecondary)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        CategoryBadge(event.categoryName)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(navController: NavController, eventViewModel: EventViewModel, adminViewModel: AdminViewModel) {
    val events by eventViewModel.events.collectAsState()
    val categories by adminViewModel.categories.collectAsState()
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Tous") }
    val dateFormat = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.getDefault())

    val filtered = events.filter {
        (selectedCat == "Tous" || it.categoryName == selectedCat) &&
                (it.title.contains(search, true) || it.description.contains(search, true))
    }

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.background)) {
        Box(modifier = Modifier.fillMaxWidth().background(HeaderGradient)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                }
                Text("Tous les événements", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Rechercher un événement...", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                        focusedLeadingIconColor = Color.White,
                        unfocusedLeadingIconColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }

        LazyRow(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                CategoryChip(selected = selectedCat == "Tous", label = "Tous", onClick = { selectedCat = "Tous" })
            }
            items(categories) { cat ->
                CategoryChip(
                    selected = selectedCat == cat.name,
                    label = cat.name,
                    onClick = { selectedCat = cat.name }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filtered) { event ->
                Card(
                    onClick = { navController.navigate(Screen.EventDetail.createRoute(event.id)) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                            EventHeroImage(
                                imagePath = event.imageUrl,
                                categoryName = event.categoryName,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                                CategoryBadge(event.categoryName)
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(event.description, maxLines = 2, color = GetEventColors.TextSecondary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = GetEventColors.TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${dateFormat.format(event.date)}", fontSize = 13.sp, color = GetEventColors.TextSecondary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = GetEventColors.TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(event.location, fontSize = 13.sp, color = GetEventColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventDetailScreen(navController: NavController, eventId: Int, eventViewModel: EventViewModel, reviewViewModel: ReviewViewModel) {
    val eventFlow = remember(eventId) { eventViewModel.getEventById(eventId) }
    val event by eventFlow.collectAsState(initial = null)
    val reviews by reviewViewModel.getReviewsForEvent(eventId).collectAsState()
    val dateFormat = SimpleDateFormat("EEEE dd MMMM yyyy", Locale.FRANCE)
    val shortDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    if (event == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val e = event!!

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.background)) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            EventHeroImage(
                imagePath = e.imageUrl,
                categoryName = e.categoryName,
                modifier = Modifier.fillMaxSize()
            )
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .padding(16.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.9f)),
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
            }
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                CategoryBadge(e.categoryName)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(e.title, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = GetEventColors.TextNavy)
            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(Icons.Default.CalendarToday, dateFormat.format(e.date).replaceFirstChar { it.uppercase() })
            InfoRow(Icons.Default.Schedule, e.time)
            InfoRow(Icons.Default.LocationOn, e.location)
            InfoRow(Icons.Default.Person, e.speaker)

            Spacer(modifier = Modifier.height(20.dp))
            Text("Description", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GetEventColors.TextNavy)
            Spacer(modifier = Modifier.height(8.dp))
            Text(e.description, color = GetEventColors.TextSecondary, lineHeight = 22.sp)

            Spacer(modifier = Modifier.height(24.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = GetEventColors.StarYellow, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Avis (${reviews.size})", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (reviews.isEmpty()) {
                        Text("Aucun avis pour l'instant. Soyez le premier !", color = GetEventColors.TextSecondary, fontSize = 14.sp)
                    } else {
                        reviews.forEach { r ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${r.authorName} — ${"⭐".repeat(r.rating)}", fontWeight = FontWeight.Bold)
                                    Text(r.comment, color = GetEventColors.TextSecondary)
                                    Text(shortDate.format(r.createdAt), fontSize = 11.sp, color = GetEventColors.TextSecondary)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate(Screen.ReviewForm.createRoute(eventId)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GetEventColors.Blue)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Donner un avis", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = GetEventColors.Blue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = GetEventColors.TextPrimary)
    }
}

@Composable
fun ReviewFormScreen(navController: NavController, eventId: Int, viewModel: ReviewViewModel) {
    var name by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(5) }
    var showError by remember { mutableStateOf(false) }

        Scaffold(containerColor = AppTheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
            }
            Text("Laisser un avis", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = GetEventColors.TextNavy)
            Spacer(modifier = Modifier.height(8.dp))
            OfflineBadge()
            Spacer(modifier = Modifier.height(20.dp))

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; showError = false },
                        label = { Text("Votre nom") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = showError && name.isBlank(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Note", fontWeight = FontWeight.Medium)
                    Text("${"⭐".repeat(rating)}", fontSize = 24.sp)
                    Slider(
                        value = rating.toFloat(),
                        onValueChange = { rating = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(thumbColor = GetEventColors.Purple, activeTrackColor = GetEventColors.Purple)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it; showError = false },
                        label = { Text("Votre idée ou commentaire") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        isError = showError && comment.isBlank(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && comment.isNotBlank()) {
                                viewModel.addReview(
                                    Review(eventId = eventId, rating = rating, comment = comment, authorName = name)
                                ) {
                                    navController.navigate(Screen.ReviewSuccess.route) {
                                        popUpTo(Screen.EventDetail.createRoute(eventId))
                                    }
                                }
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GetEventColors.Purple)
                    ) { Text("Soumettre", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun ReviewSuccessScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.padding(32.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 50.sp)
                Text("Merci !", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Votre avis a été enregistré localement.", color = GetEventColors.TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                OfflineBadge()
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = GetEventColors.Purple)
                ) { Text("Retour") }
            }
        }
    }
}
