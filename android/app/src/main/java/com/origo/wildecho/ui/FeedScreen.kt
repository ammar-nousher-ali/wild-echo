package com.origo.wildecho.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origo.wildecho.data.AuthUser
import com.origo.wildecho.data.FeedCategory
import com.origo.wildecho.data.FeedComment
import com.origo.wildecho.data.FeedPost
import com.origo.wildecho.data.animals
import com.origo.wildecho.viewmodel.FeedUiState
import java.time.Duration
import java.time.Instant

private val quickPickAnimals = listOf(
    "Dog",
    "Cat",
    "Rabbit",
    "Horse",
    "Owl",
    "Hedgehog",
    "Duck",
    "Guinea Pig",
    "Lion",
    "African Grey Parrot",
)

private val knownAnimalNames: Set<String> by lazy {
    animals.map { it.name }.toSet()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    state: FeedUiState,
    currentUser: AuthUser?,
    onRefresh: () -> Unit,
    onSelectCategory: (FeedCategory?) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onOpenComposer: (FeedCategory?) -> Unit,
    onCloseComposer: () -> Unit,
    onComposerCategoryChanged: (FeedCategory) -> Unit,
    onComposerAnimalNameChanged: (String) -> Unit,
    onComposerPetNameChanged: (String) -> Unit,
    onComposerTitleChanged: (String) -> Unit,
    onComposerBodyChanged: (String) -> Unit,
    onComposerTreatmentNotesChanged: (String) -> Unit,
    onSubmitPost: () -> Unit,
    onToggleLike: (FeedPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onOpenComments: (FeedPost) -> Unit,
    onCloseComments: () -> Unit,
    onCommentDraftChanged: (String) -> Unit,
    onSubmitComment: () -> Unit,
    onRequireAuth: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDrawer: () -> Unit = {},
) {
    if (state.isComposerOpen) {
        FeedComposerScreen(
            state = state,
            onSelectCategory = onComposerCategoryChanged,
            onAnimalNameChanged = onComposerAnimalNameChanged,
            onPetNameChanged = onComposerPetNameChanged,
            onTitleChanged = onComposerTitleChanged,
            onBodyChanged = onComposerBodyChanged,
            onTreatmentNotesChanged = onComposerTreatmentNotesChanged,
            onSubmit = onSubmitPost,
            onBack = onCloseComposer,
        )
        return
    }

    var pendingDeletePost by remember { mutableStateOf<FeedPost?>(null) }
    val isTablet = isTabletLayout()

    AdaptiveCenteredContainer(maxWidth = 760.dp) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = if (isTablet) 28.dp else 20.dp,
                vertical = 14.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onOpenDrawer, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open settings menu", tint = Ink)
                        }
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = WildEchoPalette.brandTileBg,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.DynamicFeed,
                                    contentDescription = null,
                                    tint = Color(0xFFF6D05A),
                                )
                            }
                        }
                        Text(
                            text = "Animal Feed",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp,
                            color = Ink,
                        )
                        IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh feed", tint = Forest)
                        }
                        FilledTonalIconButton(
                            onClick = onOpenProfile,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = WildEchoPalette.profileTileBg),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Rounded.PersonOutline, contentDescription = "Open explorer profile", tint = Ink)
                        }
                    }

                    Heading(
                        title = "Animal stories & care.",
                        subtitle = "Pet routines, wildlife facts, real incidents, and how families cared for their animals.",
                    )

                    Spacer(Modifier.height(18.dp))

                    // LinkedIn/Facebook-style quick composer card
                    ElevatedCard(
                        onClick = {
                            if (currentUser != null) onOpenComposer(null) else onRequireAuth()
                        },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = SurfaceCard),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ForestSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = currentUser?.name?.firstOrNull()?.uppercase() ?: "W",
                                        fontWeight = FontWeight.Bold,
                                        color = Forest,
                                        fontSize = 16.sp,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = if (currentUser != null) {
                                        "Share a story, routine, fact, or pet care tip…"
                                    } else {
                                        "Sign in to share your pet story or care experience…"
                                    },
                                    color = Muted,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                FilledIconButton(
                                    onClick = {
                                        if (currentUser != null) onOpenComposer(null) else onRequireAuth()
                                    },
                                    modifier = Modifier.size(40.dp),
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = Forest,
                                        contentColor = OnForest,
                                    ),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Create post")
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    FeedCategory.PET_STORY,
                                    FeedCategory.DAILY_ROUTINE,
                                    FeedCategory.HEALTH_CARE,
                                    FeedCategory.INCIDENT,
                                ).forEach { cat ->
                                    Surface(
                                        onClick = {
                                            if (currentUser != null) onOpenComposer(cat) else onRequireAuth()
                                        },
                                        shape = CircleShape,
                                        color = themedPastel(cat.badgeColor),
                                    ) {
                                        Text(
                                            text = "+ ${cat.label}",
                                            color = themedAccent(cat.accentColor),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChanged,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search stories, animals, routines, or treatments", fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Muted) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChanged("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SoftSurface,
                            focusedContainerColor = SoftSurface,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Forest,
                        ),
                    )

                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val allSelected = state.selectedCategory == null
                        FilterChip(
                            selected = allSelected,
                            onClick = { onSelectCategory(null) },
                            label = { Text("All", modifier = Modifier.padding(horizontal = 6.dp)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(24.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = allSelected,
                                borderColor = Hairline,
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Forest,
                                selectedLabelColor = OnForest,
                                containerColor = Cream,
                            ),
                        )
                        FeedCategory.entries.forEach { category ->
                            val isSelected = state.selectedCategory == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectCategory(category) },
                                label = { Text(category.label, modifier = Modifier.padding(horizontal = 6.dp)) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(24.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Hairline,
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Forest,
                                    selectedLabelColor = OnForest,
                                    containerColor = Cream,
                                ),
                            )
                        }
                    }
                }
            }

            if (!state.errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = WildEchoPalette.errorSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, WildEchoPalette.errorBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = WildEchoPalette.errorInk,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = state.errorMessage,
                                color = WildEchoPalette.errorInk,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRefresh) {
                                Text("Retry", color = Forest, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (state.isLoading && state.posts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = Forest)
                    }
                }
            } else if (!state.isLoading && state.posts.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftSurface),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = Forest,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No animal posts here yet",
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ink,
                            )
                            Text(
                                text = "Be the first to share a pet story, daily routine, wildlife fact, or care tip.",
                                color = Muted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
                            )
                            Button(
                                onClick = {
                                    if (currentUser != null) onOpenComposer(state.selectedCategory) else onRequireAuth()
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = OnForest),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (currentUser != null) "Create First Post" else "Sign In to Post",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            } else {
                items(state.posts, key = { it.id }) { post ->
                    FeedPostCard(
                        post = post,
                        isOwner = currentUser != null && currentUser.id == post.authorId,
                        onLikeClick = {
                            if (currentUser != null) onToggleLike(post) else onRequireAuth()
                        },
                        onCommentClick = { onOpenComments(post) },
                        onDeleteClick = { pendingDeletePost = post },
                    )
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }

    val commentsPost = state.activeCommentsPost
    if (commentsPost != null) {
        ModalBottomSheet(
            onDismissRequest = onCloseComments,
            containerColor = Cream,
        ) {
            FeedCommentsSheetContent(
                post = commentsPost,
                comments = state.comments,
                isLoading = state.isLoadingComments,
                draft = state.commentDraft,
                isSubmitting = state.isSubmittingComment,
                error = state.commentsError,
                isSignedIn = currentUser != null,
                onDraftChanged = onCommentDraftChanged,
                onSubmit = {
                    if (currentUser != null) onSubmitComment() else onRequireAuth()
                },
                onRequireAuth = onRequireAuth,
            )
        }
    }

    val deleteTarget = pendingDeletePost
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeletePost = null },
            containerColor = Cream,
            title = {
                Text(
                    text = "Delete post?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "This removes \"${deleteTarget.title}\" and its comments from the Animal Feed.",
                    color = Muted,
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeletePost = null
                        onDeletePost(deleteTarget.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA84625)),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePost = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun FeedPostCard(
    post: FeedPost,
    isOwner: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val hasArtwork = remember(post.animalName) { post.animalName in knownAnimalNames }

    val badgeBg = themedPastel(post.category.badgeColor)
    val badgeFg = themedAccent(post.category.accentColor)

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Author & Category Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = post.authorName.firstOrNull()?.uppercase() ?: "W",
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        fontSize = 16.sp,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.authorName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Ink,
                    )
                    Text(
                        text = formatRelativeTime(post.createdAt),
                        fontSize = 11.sp,
                        color = Muted,
                    )
                }
                Surface(
                    color = badgeBg,
                    shape = CircleShape,
                ) {
                    Text(
                        text = post.category.label,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                if (isOwner) {
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete post",
                            tint = Muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animal Spotlight Tag with Eyeless Wild Echo Art
            Surface(
                color = SoftSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (hasArtwork) {
                            AnimalArt(name = post.animalName, modifier = Modifier.size(34.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (post.petName.isNotBlank()) {
                                "${post.animalName} · ${post.petName}"
                            } else {
                                post.animalName
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Ink,
                        )
                        Text(
                            text = when (post.category) {
                                FeedCategory.PET_STORY -> "Animal story"
                                FeedCategory.DAILY_ROUTINE -> "Daily care routine"
                                FeedCategory.ANIMAL_FACT -> "Wildlife & pet fact"
                                FeedCategory.INCIDENT -> "Animal incident & response"
                                FeedCategory.HEALTH_CARE -> "Pet health & treatment log"
                            },
                            fontSize = 11.sp,
                            color = Muted,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Title & Body
            Text(
                text = post.title,
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = post.body,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = Ink.copy(alpha = 0.88f),
            )

            // Care & Treatment Notes box
            if (post.treatmentNotes.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = ForestSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Forest.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MedicalServices,
                                contentDescription = null,
                                tint = Forest,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "HOW IT WAS TREATED / WHAT HELPED",
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = Forest,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = post.treatmentNotes,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = Ink,
                        )
                    }
                }
            }

            if (post.category == FeedCategory.HEALTH_CARE) {
                Text(
                    text = "Shared from personal experience — always consult a licensed veterinarian for pet medical care.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Muted,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                color = Hairline,
            )

            // Engagement Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onLikeClick,
                    modifier = Modifier.heightIn(min = 44.dp),
                ) {
                    Icon(
                        imageVector = if (post.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (post.likedByMe) "Unlike post" else "Like post",
                        tint = if (post.likedByMe) WildEchoPalette.errorInk else Muted,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (post.likeCount > 0) "${post.likeCount}" else "Like",
                        color = if (post.likedByMe) WildEchoPalette.errorInk else Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }

                TextButton(
                    onClick = onCommentClick,
                    modifier = Modifier.heightIn(min = 44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = Muted,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (post.commentCount > 0) "${post.commentCount} Comments" else "Comment",
                        color = Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedComposerScreen(
    state: FeedUiState,
    onSelectCategory: (FeedCategory) -> Unit,
    onAnimalNameChanged: (String) -> Unit,
    onPetNameChanged: (String) -> Unit,
    onTitleChanged: (String) -> Unit,
    onBodyChanged: (String) -> Unit,
    onTreatmentNotesChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = SoftSurface,
        focusedContainerColor = SoftSurface,
        unfocusedBorderColor = Hairline,
        focusedBorderColor = Forest,
    )

    AdaptiveCenteredContainer(maxWidth = 660.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, enabled = !state.isSubmittingPost) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to feed")
                }
                Text(
                    text = "NEW ANIMAL POST",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                )
                Spacer(Modifier.size(48.dp))
            }

            Heading(
                title = "Share with animal lovers.",
                subtitle = "Post a pet story, daily routine, animal fact, incident, or health treatment experience.",
                modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
            )

            Text(
                text = "CATEGORY",
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Bold,
                color = Forest,
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 8.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeedCategory.entries.forEach { category ->
                    val isSelected = state.composerCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(category) },
                        enabled = !state.isSubmittingPost,
                        label = { Text(category.label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Forest,
                            selectedLabelColor = OnForest,
                            containerColor = Cream,
                        ),
                    )
                }
            }

            Text(
                text = "ANIMAL TAG",
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Bold,
                color = Forest,
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickPickAnimals.forEach { animal ->
                    val isSelected = state.composerAnimalName.equals(animal, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onAnimalNameChanged(animal) },
                        enabled = !state.isSubmittingPost,
                        label = { Text(animal) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestSoft,
                            selectedLabelColor = Forest,
                            containerColor = Cream,
                        ),
                    )
                }
            }

            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = SurfaceCard),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = state.composerAnimalName,
                            onValueChange = onAnimalNameChanged,
                            enabled = !state.isSubmittingPost,
                            label = { Text("Animal / Species") },
                            placeholder = { Text("Dog, Cat, Owl…") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = state.composerPetName,
                            onValueChange = onPetNameChanged,
                            enabled = !state.isSubmittingPost,
                            label = { Text("Pet Name (opt.)") },
                            placeholder = { Text("Milo") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    OutlinedTextField(
                        value = state.composerTitle,
                        onValueChange = onTitleChanged,
                        enabled = !state.isSubmittingPost,
                        label = { Text("Headline") },
                        placeholder = { Text("Give your post a clear title") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = state.composerBody,
                        onValueChange = onBodyChanged,
                        enabled = !state.isSubmittingPost,
                        label = { Text("Story & Details") },
                        placeholder = { Text(state.composerCategory.bodyHint) },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (state.composerCategory.showsTreatmentField || state.composerTreatmentNotes.isNotBlank()) {
                        OutlinedTextField(
                            value = state.composerTreatmentNotes,
                            onValueChange = onTreatmentNotesChanged,
                            enabled = !state.isSubmittingPost,
                            label = { Text("How you treated or handled it (optional)") },
                            placeholder = {
                                Text("Vet advice, home care steps, remedies, or recovery timeline…")
                            },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (!state.composerError.isNullOrBlank()) {
                        Surface(
                            color = WildEchoPalette.errorSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WildEchoPalette.errorBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = state.composerError,
                                color = WildEchoPalette.errorInk,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !state.isSubmittingPost,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = OnForest),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                    ) {
                        if (state.isSubmittingPost) {
                            CircularProgressIndicator(
                                color = OnForest,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Publishing…", fontWeight = FontWeight.Bold)
                        } else {
                            Text("Publish Post", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FeedCommentsSheetContent(
    post: FeedPost,
    comments: List<FeedComment>,
    isLoading: Boolean,
    draft: String,
    isSubmitting: Boolean,
    error: String?,
    isSignedIn: Boolean,
    onDraftChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onRequireAuth: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        Text(
            text = "Comments",
            fontFamily = FontFamily.Serif,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
        )
        Text(
            text = post.title,
            fontSize = 13.sp,
            color = Muted,
            modifier = Modifier.padding(top = 2.dp, bottom = 14.dp),
        )

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Forest)
            }
        } else if (comments.isEmpty()) {
            Text(
                text = "No comments yet. Share a supportive note or question!",
                color = Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 18.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                comments.forEach { comment ->
                    Surface(
                        color = SoftSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = comment.authorName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Ink,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = formatRelativeTime(comment.createdAt),
                                    fontSize = 11.sp,
                                    color = Muted,
                                )
                            }
                            Text(
                                text = comment.body,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = Ink.copy(alpha = 0.88f),
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        if (!error.isNullOrBlank()) {
            Text(
                text = error,
                color = WildEchoPalette.errorInk,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        if (isSignedIn) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChanged,
                    enabled = !isSubmitting,
                    placeholder = { Text("Add a helpful comment…", fontSize = 14.sp) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                )
                FilledIconButton(
                    onClick = onSubmit,
                    enabled = !isSubmitting && draft.isNotBlank(),
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Forest,
                        contentColor = OnForest,
                    ),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = OnForest,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send comment")
                    }
                }
            }
        } else {
            OutlinedButton(
                onClick = onRequireAuth,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Sign in to join the conversation", fontWeight = FontWeight.Bold, color = Forest)
            }
        }
    }
}

private fun formatRelativeTime(isoTimestamp: String): String = runCatching {
    if (isoTimestamp.isBlank()) return "Just now"
    val created = Instant.parse(isoTimestamp)
    val elapsed = Duration.between(created, Instant.now())
    when {
        elapsed.toMinutes() < 1 -> "Just now"
        elapsed.toMinutes() < 60 -> "${elapsed.toMinutes()}m ago"
        elapsed.toHours() < 24 -> "${elapsed.toHours()}h ago"
        elapsed.toDays() < 7 -> "${elapsed.toDays()}d ago"
        else -> "${elapsed.toDays() / 7}w ago"
    }
}.getOrDefault("Recently")
