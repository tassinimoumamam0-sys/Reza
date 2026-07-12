package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.ChatMessage
import com.example.viewmodel.EducAfricaViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducAfricaApp(viewModel: EducAfricaViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()
    val selectedGroupId by viewModel.selectedGroupId.collectAsState()
    val selectedGroup by viewModel.selectedGroup.collectAsState()

    var showProfileMenu by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }

    // Navigation tab state inside application
    // 0: Fil d'actualité, 1: Groupes d'études
    var currentTab by remember { mutableIntStateOf(0) }

    // If student tries to access restricted content, redirect them to the paywall
    val isPremium = currentUser?.subscriptionStatus == "PREMIUM"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = "Educ-Africa",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Savoir Académique Contrôlé",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Subscription badge
                    currentUser?.let { user ->
                        val badgeColor = if (user.subscriptionStatus == "PREMIUM") ForestGreen else Color.Gray
                        val badgeText = if (user.subscriptionStatus == "PREMIUM") "PREMIUM" else "ESSAI"
                        
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = badgeColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, badgeColor),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable {
                                    if (user.subscriptionStatus != "PREMIUM") {
                                        showPaywall = true
                                    }
                                }
                                .testTag("subscription_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (user.subscriptionStatus == "PREMIUM") {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Premium Status",
                                        tint = ForestGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Trial Status",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = badgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (user.subscriptionStatus == "PREMIUM") ForestGreen else Color.DarkGray
                                )
                            }
                        }
                    }

                    // Profile switcher
                    currentUser?.let { user ->
                        IconButton(
                            onClick = { showProfileMenu = true },
                            modifier = Modifier.testTag("profile_switcher_button")
                        ) {
                            Icon(
                                imageVector = if (user.role == "ADMIN") Icons.Default.SupervisorAccount else Icons.Default.Person,
                                contentDescription = "Sélectionner rôle",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Changer de profil d'étude", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) },
                                onClick = {},
                                enabled = false
                            )
                            allUsers.forEach { u ->
                                val isSelected = u.id == user.id
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (u.role == "ADMIN") Icons.Default.SupervisorAccount else Icons.Default.Person,
                                                contentDescription = u.role,
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(u.name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                                Text("${u.role} • ${u.subscriptionStatus}", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
                                            }
                                        }
                                    },
                                    onClick = {
                                        viewModel.switchUserRole(u)
                                        showProfileMenu = false
                                        // Reset selected group to avoid screen conflicts
                                        viewModel.selectGroup(null)
                                    },
                                    modifier = Modifier.testTag("profile_item_${u.id}")
                                )
                            }
                            HorizontalDivider()
                            // Debug Reset
                            DropdownMenuItem(
                                text = { Text("Simuler fin d'abonnement", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    viewModel.resetSubscriptionToFree()
                                    showProfileMenu = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (selectedGroupId == null && !showPaywall) {
                NavigationBar(
                    modifier = Modifier.testTag("main_navigation_bar"),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(Icons.Default.Newspaper, contentDescription = "Actualités") },
                        label = { Text("Actualités") },
                        modifier = Modifier.testTag("nav_tab_news")
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(Icons.Default.Group, contentDescription = "Groupes") },
                        label = { Text("Groupes") },
                        modifier = Modifier.testTag("nav_tab_groups")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                showPaywall -> {
                    PaywallScreen(
                        viewModel = viewModel,
                        onDismiss = { showPaywall = false }
                    )
                }
                selectedGroupId != null -> {
                    GroupWorkspaceScreen(
                        viewModel = viewModel,
                        isPremium = isPremium,
                        onBack = { viewModel.selectGroup(null) },
                        onTriggerPaywall = { showPaywall = true }
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "MainTabsTransition"
                    ) { tab ->
                        when (tab) {
                            0 -> NewsFeedScreen(viewModel = viewModel)
                            1 -> GroupsTabScreen(
                                viewModel = viewModel,
                                isPremium = isPremium,
                                onTriggerPaywall = { showPaywall = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: NEWS FEED / FIL D'ACTUALITÉ
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsFeedScreen(viewModel: EducAfricaViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()

    var selectedGroupForPostFilter by remember { mutableStateOf<StudyGroup?>(null) }
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var postContentInput by remember { mutableStateOf("") }

    val postsForGroup by viewModel.postsForGroup.collectAsState()
    val commentsForPost by viewModel.commentsForPost.collectAsState()
    val selectedPostId by viewModel.selectedPostId.collectAsState()

    var showCommentDialog by remember { mutableStateOf(false) }
    var commentContentInput by remember { mutableStateOf("") }

    // If filter is active, update selected group in VM to fetch posts
    LaunchedEffect(selectedGroupForPostFilter) {
        viewModel.selectGroup(selectedGroupForPostFilter?.id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ForestGreen, DarkEmerald)
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = "Fil d'Actualité Académique",
                    color = SavannahGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Annonces officielles des administrateurs et tuteurs universitaires.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Newspaper,
                contentDescription = null,
                tint = SavannahGold.copy(alpha = 0.25f),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterEnd)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Group Filter Selector Row
        Text(
            text = "Filtrer par filière :",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // All option
            FilterChip(
                selected = selectedGroupForPostFilter == null,
                onClick = { selectedGroupForPostFilter = null },
                label = { Text("Toutes les filières") },
                modifier = Modifier.testTag("filter_chip_all")
            )
            allGroups.forEach { group ->
                FilterChip(
                    selected = selectedGroupForPostFilter?.id == group.id,
                    onClick = { selectedGroupForPostFilter = group },
                    label = { Text(group.filiere) },
                    modifier = Modifier.testTag("filter_chip_${group.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Admin actions
        if (currentUser?.role == "ADMIN") {
            Button(
                onClick = { showCreatePostDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("create_post_trigger_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publier une annonce officielle")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Posts list
        if (selectedGroupForPostFilter != null) {
            if (postsForGroup.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Aucune annonce dans cette filière.", color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(postsForGroup) { post ->
                        PostCard(
                            post = post,
                            viewModel = viewModel,
                            currentUser = currentUser,
                            onCommentClick = {
                                viewModel.selectPost(post.id)
                                showCommentDialog = true
                            }
                        )
                    }
                }
            }
        } else {
            // Since selectedGroupForPostFilter is null, let's load sample all posts
            // For general prototype UI consistency, we just ask the user to pick a filter, or we show a message
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(48.dp), tint = ForestGreen)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Veuillez sélectionner une filière ci-dessus pour consulter le fil d'actualité académique.",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }
    }

    // CREATE POST DIALOG
    if (showCreatePostDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePostDialog = false },
            title = { Text("Nouvelle annonce académique") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Choisissez la filière d'affectation :", fontWeight = FontWeight.Bold)
                    var selectedGroupForCreation by remember { mutableStateOf(allGroups.firstOrNull()) }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allGroups.forEach { g ->
                            val isSelected = selectedGroupForCreation?.id == g.id
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) ForestGreen else Color.LightGray.copy(alpha = 0.4f),
                                contentColor = if (isSelected) Color.White else Color.Black,
                                modifier = Modifier
                                    .clickable { selectedGroupForCreation = g }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(g.filiere, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = postContentInput,
                        onValueChange = { postContentInput = it },
                        label = { Text("Contenu de l'annonce officielle") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("create_post_input"),
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val activeGroup = selectedGroupForPostFilter ?: allGroups.firstOrNull()
                        if (postContentInput.isNotBlank() && activeGroup != null) {
                            viewModel.addPostToGroup(postContentInput, activeGroup.id)
                            postContentInput = ""
                            showCreatePostDialog = false
                        }
                    },
                    modifier = Modifier.testTag("create_post_submit_button")
                ) {
                    Text("Publier")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePostDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // COMMENTS DETAIL DIALOG
    if (showCommentDialog) {
        AlertDialog(
            onDismissRequest = {
                showCommentDialog = false
                viewModel.selectPost(null)
            },
            title = { Text("Discussions & Commentaires") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    Text("Participez à l'échange académique dans le respect mutuel.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Comments list
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (commentsForPost.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Aucun commentaire pour le moment. Soyez le premier !", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        } else {
                            items(commentsForPost) { comment ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(8.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(comment.author, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ForestGreen)
                                            Text(
                                                SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(comment.timestamp)),
                                                fontSize = 9.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(comment.content, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Add comment field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedTextField(
                            value = commentContentInput,
                            onValueChange = { commentContentInput = it },
                            placeholder = { Text("Votre réponse...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comment_input"),
                            maxLines = 2
                        )
                        IconButton(
                            onClick = {
                                selectedPostId?.let { postId ->
                                    if (commentContentInput.isNotBlank()) {
                                        viewModel.addCommentToPost(commentContentInput, postId)
                                        commentContentInput = ""
                                    }
                                }
                            },
                            modifier = Modifier.testTag("comment_submit_button"),
                            colors = IconButtonDefaults.iconButtonColors(containerColor = ForestGreen, contentColor = Color.White)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Envoyer", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCommentDialog = false
                        viewModel.selectPost(null)
                    }
                ) {
                    Text("Fermer")
                }
            }
        )
    }
}

@Composable
fun PostCard(
    post: Post,
    viewModel: EducAfricaViewModel,
    currentUser: User?,
    onCommentClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(SavannahGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.SupervisorAccount, contentDescription = null, tint = DarkEmerald, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(post.author, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.getDefault()).format(Date(post.timestamp)),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }

                // Delete option if admin
                if (currentUser?.role == "ADMIN") {
                    IconButton(
                        onClick = { viewModel.deletePost(post) },
                        modifier = Modifier.testTag("delete_post_button_${post.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Comments triggering button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCommentClick() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Comment, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = "Participer à la discussion académique",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = ForestGreen
                )
            }
        }
    }
}


// ==========================================
// SCREEN 2: GROUPS LIST TAB
// ==========================================
@Composable
fun GroupsTabScreen(
    viewModel: EducAfricaViewModel,
    isPremium: Boolean,
    onTriggerPaywall: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var filiereInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Welcome Banner / Switch
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SavannahGold, AmberAccent)
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(
                    text = "Groupes & Filières d'Études",
                    color = DarkEmerald,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Accédez aux documents officiels validés et sollicitez l'IA Tuteur.",
                    color = DarkEmerald.copy(alpha = 0.85f),
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = null,
                tint = DarkEmerald.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterEnd)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Create group option (Admin Only)
        if (currentUser?.role == "ADMIN") {
            Button(
                onClick = { showCreateGroupDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("create_group_trigger_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Créer une nouvelle filière / groupe")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = "Filières disponibles :",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (allGroups.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Aucune filière configurée pour le moment.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allGroups) { group ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Students can only access groups if premium
                                if (currentUser?.role == "ADMIN" || isPremium) {
                                    viewModel.selectGroup(group.id)
                                } else {
                                    onTriggerPaywall()
                                }
                            }
                            .testTag("group_card_${group.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(ForestGreen.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = ForestGreen)
                                }
                                Column {
                                    Text(
                                        text = group.filiere,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ForestGreen
                                    )
                                    Text(
                                        text = group.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Locking indicator for free student
                            if (currentUser?.role == "STUDENT" && !isPremium) {
                                Icon(Icons.Default.Lock, contentDescription = "Premium requis", tint = Color.Gray)
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (currentUser?.role == "ADMIN") {
                                        IconButton(
                                            onClick = { viewModel.deleteStudyGroup(group) },
                                            modifier = Modifier.testTag("delete_group_button_${group.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ForestGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // CREATE GROUP DIALOG
    if (showCreateGroupDialog) {
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            title = { Text("Créer une filière d'étude") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = filiereInput,
                        onValueChange = { filiereInput = it },
                        label = { Text("Nom de la filière (ex: Génie Logiciel)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_group_filiere_input")
                    )

                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text("Description des cours & objectifs") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("create_group_desc_input"),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (filiereInput.isNotBlank() && descInput.isNotBlank()) {
                            viewModel.createStudyGroup(filiereInput, descInput)
                            filiereInput = ""
                            descInput = ""
                            showCreateGroupDialog = false
                        }
                    },
                    modifier = Modifier.testTag("create_group_submit_button")
                ) {
                    Text("Créer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroupDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}


// ==========================================
// SCREEN 3: GROUP WORKSPACE (DOCS & IA TUTOR)
// ==========================================
@Composable
fun GroupWorkspaceScreen(
    viewModel: EducAfricaViewModel,
    isPremium: Boolean,
    onBack: () -> Unit,
    onTriggerPaywall: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val group by viewModel.selectedGroup.collectAsState()
    val documents by viewModel.documentsForGroup.collectAsState()

    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Documents Officiels, 1: IA Tuteur RAG

    // Document creation input
    var showAddDocDialog by remember { mutableStateOf(false) }
    var docTitleInput by remember { mutableStateOf("") }
    var docContentInput by remember { mutableStateOf("") }

    // Selected Doc for reading
    var selectedReadingDoc by remember { mutableStateOf<Document?>(null) }

    if (group == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Workspace Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("workspace_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = ForestGreen)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group!!.filiere,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ForestGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = group!!.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tabs Selector Row (M3 TabRow)
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = Color.Transparent,
            contentColor = ForestGreen
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Documents Officiels") },
                icon = { Icon(Icons.Default.Description, contentDescription = null) },
                modifier = Modifier.testTag("workspace_tab_docs")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("IA Tuteur (RAG)") },
                icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                modifier = Modifier.testTag("workspace_tab_ai")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content Area
        when (activeSubTab) {
            0 -> {
                // Documents Workspace
                Column(modifier = Modifier.fillMaxSize()) {
                    if (currentUser?.role == "ADMIN") {
                        Button(
                            onClick = { showAddDocDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("add_doc_trigger_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ajouter un document académique")
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (documents.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.InsertDriveFile, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Aucun document académique déposé par les administrateurs.", color = Color.Gray, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(documents) { doc ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedReadingDoc = doc }
                                        .testTag("doc_card_${doc.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Description, contentDescription = null, tint = ForestGreen)
                                            Column {
                                                Text(doc.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                Text("Déposé par : ${doc.addedBy}", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (currentUser?.role == "ADMIN") {
                                                IconButton(
                                                    onClick = { viewModel.deleteDocument(doc) },
                                                    modifier = Modifier.testTag("delete_doc_button_${doc.id}")
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                            Icon(Icons.Default.MenuBook, contentDescription = "Lire", tint = ForestGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // IA Tuteur Workspace
                AiTutorChatView(
                    viewModel = viewModel,
                    groupId = group!!.id,
                    isPremium = isPremium,
                    onTriggerPaywall = onTriggerPaywall
                )
            }
        }
    }

    // FULL READER DIALOG
    if (selectedReadingDoc != null) {
        AlertDialog(
            onDismissRequest = { selectedReadingDoc = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = ForestGreen)
                    Text(selectedReadingDoc!!.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(max = 400.dp)
                ) {
                    Text(
                        text = selectedReadingDoc!!.content,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ce document officiel sert d'index d'apprentissage pour l'IA Tuteur de ce groupe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedReadingDoc = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("Fermer le document")
                }
            }
        )
    }

    // ADD DOCUMENT DIALOG
    if (showAddDocDialog) {
        AlertDialog(
            onDismissRequest = { showAddDocDialog = false },
            title = { Text("Ajouter un document officiel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Le document sera analysé par l'IA Tuteur et servira de base exclusive (RAG) aux réponses fournies aux étudiants.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = docTitleInput,
                        onValueChange = { docTitleInput = it },
                        label = { Text("Titre du document académique") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_doc_title_input")
                    )

                    OutlinedTextField(
                        value = docContentInput,
                        onValueChange = { docContentInput = it },
                        label = { Text("Contenu texte du cours / document") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("add_doc_content_input"),
                        maxLines = 10
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (docTitleInput.isNotBlank() && docContentInput.isNotBlank()) {
                            viewModel.addDocumentToGroup(docTitleInput, docContentInput, group!!.id)
                            docTitleInput = ""
                            docContentInput = ""
                            showAddDocDialog = false
                        }
                    },
                    modifier = Modifier.testTag("add_doc_submit_button")
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDocDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}


// ==========================================
// SCREEN 4: IA TUTEUR (RAG CHAT COMPOSABLE)
// ==========================================
@Composable
fun AiTutorChatView(
    viewModel: EducAfricaViewModel,
    groupId: Int,
    isPremium: Boolean,
    onTriggerPaywall: () -> Unit
) {
    val chatHistories by viewModel.chatHistories.collectAsState()
    val aiTutorLoading by viewModel.aiTutorLoading.collectAsState()
    val currentHistory = chatHistories[groupId] ?: emptyList()

    var chatInput by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    // Smooth scrolling to latest message
    LaunchedEffect(currentHistory.size, aiTutorLoading) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // AI Warning Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SavannahGold.copy(alpha = 0.12f)),
            border = BorderStroke(1.dp, SavannahGold.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Psychology, contentDescription = null, tint = AmberAccent)
                Column {
                    Text(
                        "IA Tuteur Universitaire",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = DarkEmerald
                    )
                    Text(
                        "L'IA est indexée UNIQUEMENT sur les documents officiels validés par l'administration du groupe.",
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        color = DarkEmerald.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Chat Bubble Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            if (currentHistory.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = ForestGreen.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Posez une question sur les documents !",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestGreen
                    )
                    Text(
                        text = "Le RAG cherchera uniquement dans la base de données liée à ce groupe d'étude.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Suggestion Chips
                    Text("Suggestions de questions :", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val suggestions = listOf(
                        "Quels sont les points clés abordés ?",
                        "Fais-moi un résumé du cours",
                        "Quelles sont les dates et définitions importantes ?"
                    )

                    suggestions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = {
                                if (isPremium) {
                                    viewModel.askAiTutor(suggestion, groupId)
                                } else {
                                    onTriggerPaywall()
                                }
                            },
                            label = { Text(suggestion, fontSize = 10.sp) },
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("suggestion_chip_${suggestion.hashCode()}")
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentHistory.forEach { msg ->
                        val isStudent = msg.sender == "STUDENT"
                        val bubbleBg = if (isStudent) ForestGreen else Color.LightGray.copy(alpha = 0.25f)
                        val bubbleContentColor = if (isStudent) Color.White else MaterialTheme.colorScheme.onSurface
                        val alignment = if (isStudent) Alignment.End else Alignment.Start
                        val corners = if (isStudent) {
                            RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp)
                        } else {
                            RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)
                        }

                        Column(modifier = Modifier.align(alignment)) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(corners)
                                    .background(bubbleBg)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (isStudent) "Vous" else "IA Tuteur (RAG)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isStudent) SavannahGold else ForestGreen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg.content,
                                        color = bubbleContentColor,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                            Text(
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                                fontSize = 8.sp,
                                color = Color.Gray,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .align(alignment)
                            )
                        }
                    }

                    // Loading Bubble
                    if (aiTutorLoading) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Start)
                                .widthIn(max = 200.dp)
                                .clip(RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp))
                                .background(Color.LightGray.copy(alpha = 0.15f))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ForestGreen)
                                Text("L'IA consulte les cours...", fontSize = 11.sp, color = ForestGreen)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chat Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { viewModel.clearChatHistory(groupId) },
                modifier = Modifier.testTag("clear_chat_button"),
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Réinitialiser", tint = Color.Gray)
            }

            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Posez votre question académique...", fontSize = 12.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                maxLines = 3
            )

            IconButton(
                onClick = {
                    if (chatInput.isNotBlank()) {
                        if (isPremium) {
                            viewModel.askAiTutor(chatInput, groupId)
                            chatInput = ""
                        } else {
                            onTriggerPaywall()
                        }
                    }
                },
                modifier = Modifier.testTag("chat_send_button"),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Poser la question")
            }
        }
    }
}


// ==========================================
// SCREEN 5: PAYWALL & MOBILE MONEY SIMULATOR
// ==========================================
@Composable
fun PaywallScreen(
    viewModel: EducAfricaViewModel,
    onDismiss: () -> Unit
) {
    val isProcessing by viewModel.isMobileMoneyProcessing.collectAsState()
    val successMessage by viewModel.paymentSuccessMessage.collectAsState()

    var selectedOperator by remember { mutableStateOf("MTN") } // MTN, MOOV, CELTIIS
    var phoneNumberInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("paywall_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Fermer", tint = ForestGreen)
            }
            Text("Educ-Africa Premium", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
            Box(modifier = Modifier.size(48.dp)) // Spacer
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Premium Badge illustration
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(90.dp)
                .background(SavannahGold.copy(alpha = 0.15f), CircleShape)
                .border(2.dp, SavannahGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = AmberAccent,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Débloquez l'IA Tuteur exclusive !",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = ForestGreen,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Accès illimité aux documents académiques officiels contrôlés par vos professeurs de l'ENA & UAC.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Price Tag Card
        Card(
            colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("2000 FCFA", fontWeight = FontWeight.Black, fontSize = 28.sp, color = ForestGreen)
                    Text("/ mois", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Essai de 1 mois gratuit • Annulable à tout moment", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ForestGreen)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Benefits check list
        Text("Fonctionnalités Premium :", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))

        val benefits = listOf(
            "Accès illimité à l'IA Tuteur (RAG exclusif par filière)",
            "Consultation de tous les documents académiques officiels",
            "Discussions, commentaires et entraide étudiante illimitée",
            "Notifications de cours et annonces administratives directes"
        )

        benefits.forEach { benefit ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                Text(benefit, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mobile Money form
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("Paiement Sécurisé Mobile Money (Bénin)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(12.dp))

        // Operator picker buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val operators = listOf(
                Triple("MTN", MTN_Yellow, Color.Black),
                Triple("Moov", MOOV_Green, Color.White),
                Triple("Celtiis", CELTIIS_Red, Color.White)
            )

            operators.forEach { (name, color, contentColor) ->
                val isSelected = selectedOperator == name
                Button(
                    onClick = { selectedOperator = name },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("operator_button_$name"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) color else Color.LightGray.copy(alpha = 0.35f),
                        contentColor = if (isSelected) contentColor else Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = if (isSelected) BorderStroke(2.dp, ForestGreen) else null
                ) {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = phoneNumberInput,
            onValueChange = { if (it.length <= 8) phoneNumberInput = it },
            label = { Text("Numéro Mobile Money (Bénin, 8 chiffres)") },
            placeholder = { Text("ex: 97000000") },
            prefix = { Text("+229 ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("paywall_phone_input")
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Submit simulated subscription
        Button(
            onClick = {
                if (phoneNumberInput.length == 8) {
                    viewModel.simulateMobileMoneyPayment(
                        operator = selectedOperator,
                        phoneNumber = phoneNumberInput,
                        amount = 2000.0
                    )
                }
            },
            enabled = phoneNumberInput.length == 8 && !isProcessing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("paywall_submit_button"),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Validation du débit via USSD...")
            } else {
                Text("S'abonner via $selectedOperator Money (2000 FCFA)")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Transaction cryptée de bout en bout. Aucun frais caché supplémentaire.",
            fontSize = 9.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    // SUCCESS PAYMENT OVERLAY/DIALOG
    if (successMessage != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearPaymentSuccessMessage()
                onDismiss()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Succès",
                    tint = ForestGreen,
                    modifier = Modifier.size(64.dp)
                )
            },
            title = { Text("Paiement validé !", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    successMessage!!,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearPaymentSuccessMessage()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("Accéder au Tuteur IA !")
                }
            }
        )
    }
}
