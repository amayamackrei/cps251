package com.example.notesapplication

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.copy
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/*
 * MATERIAL NOTES - STUDENT SKELETON
 * All imports from the example are retained.
 * Implement the TODOs below. No custom Material 3 styling is provided.
 * The NoteMD, NoteMDViewModel, and NoteMDDatabase classes are supplied separately.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteMDScreen(viewModel: NoteMDViewModel) {
    // STARTER STATE: keep these variables and use them in your implementation.
    val notes by viewModel.notes.collectAsState()
    var titleInput by remember { mutableStateOf("") }
    var isTitleValid by remember { mutableStateOf(false) }
    var titleTouched by remember { mutableStateOf(false) }
    var contentInput by remember { mutableStateOf("") }
    var isContentValid by remember { mutableStateOf(false) }
    var contentTouched by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteMD?>(null) }
    var showDeleteDialog by remember { mutableStateOf<NoteMD?>(null) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isDarkTheme = isSystemInDarkTheme()
    val focusRequester = remember { FocusRequester() }

    // TODO 1 - MATERIAL 3 THEME
    // Create lightColorScheme(...) and darkColorScheme(...) with your own colors.
    // Choose the scheme using isDarkTheme.
    // Apply your color scheme, typography, and shapes with MaterialTheme.
    val colors = if (isDarkTheme) {
        darkColorScheme(
            primary = Color(0xFFBB86FC),
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF3700B3),
            onPrimaryContainer = Color.White,
            secondary = Color(0xFF03DAC6),
            onSecondary = Color.Black,
            background = Color(0xFF121212),
            onBackground = Color.White,
            surface = Color(0xFF1E1E1E),
            onSurface = Color.White,
            error = Color(0xFFCF6679),
            onError = Color.Black
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF6200EE),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFBB86FC),
            onPrimaryContainer = Color.Black,
            secondary = Color(0xFF03DAC6),
            onSecondary = Color.Black,
            background = Color(0xFFF0F0F0),
            onBackground = Color.Black,
            surface = Color.White,
            onSurface = Color.Black,
            error = Color(0xFFB00020),
            onError = Color.White
        )
    }
    // Temporary default theme so this skeleton can render.
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(28.dp)
        )
    ) {
        // TODO 2 - SCAFFOLD
        // Build a Scaffold with a TopAppBar, a centered FloatingActionButton,
        // and a SnackbarHost. Apply your own Material 3 styling to each.
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Material Notes") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                // TODO: Set TopAppBar colors using MaterialTheme.colorScheme.
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        // TODO: Clear the form and exit edit mode.
                        editingNote = null
                        titleInput = ""
                        contentInput = ""
                        isTitleValid = false
                        isContentValid = false
                        titleTouched = false
                        contentTouched = false
                        // TODO: Use focusRequester to focus the title field.
                        focusRequester.requestFocus()
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add new note")
                }
                // TODO: Apply FAB colors, shape, and elevation.
            },
            floatingActionButtonPosition = FabPosition.Center,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TODO 3 - NOTE EDITOR CARD
                // Wrap the form in a Material 3 Card and style its shape,
                // background, and elevation. Show "Create New Note" or "Edit Note".
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            if (editingNote == null) "Create New Note" else "Edit Note",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // TODO 4 - TITLE FIELD AND VALIDATION
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = {
                                titleInput = it
                                titleTouched = true
                                isTitleValid = it.isNotBlank()
                            },
                            label = { Text("Title") },
                            isError = titleTouched && !isTitleValid,
                            supportingText = {
                                if (titleTouched && !isTitleValid) {
                                    Text("Title cannot be empty")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contentInput,
                            onValueChange = {
                                contentInput = it
                                contentTouched = true
                                isContentValid = it.isNotBlank()
                            },
                            label = { Text("Content") },
                            minLines = 3,
                            isError = contentTouched && !isContentValid,
                            supportingText = {
                                if (contentTouched && !isContentValid) {
                                    Text("Content cannot be empty")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                onClick = {
                                    if (editingNote == null) {
                                        viewModel.addNote(titleInput, contentInput, dateFormat.format(Date()))
                                        scope.launch { snackbarHostState.showSnackbar("Note added!") }
                                    } else {
                                        viewModel.updateNote(
                                            editingNote!!.copy(
                                                title = titleInput,
                                                content = contentInput,
                                                date = dateFormat.format(Date())
                                            )
                                        )
                                        editingNote = null
                                        scope.launch { snackbarHostState.showSnackbar("Note updated!") }
                                    }
                                    titleInput = ""
                                    contentInput = ""
                                    isTitleValid = false
                                    isContentValid = false
                                    titleTouched = false
                                    contentTouched = false
                                },
                                enabled = isTitleValid && isContentValid
                            ) {
                                Text(if (editingNote == null) "Add Note" else "Update Note")
                            }
                            if (editingNote != null) {
                                OutlinedButton(onClick = {
                                    editingNote = null
                                    titleInput = ""
                                    contentInput = ""
                                    isTitleValid = false
                                    isContentValid = false
                                    titleTouched = false
                                    contentTouched = false
                                }) {
                                    Text("Cancel Edit")
                                }
                            }
                        }
                    }
                }

                Text(
                    "Your Notes",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notes) { note ->
                        val cardColor by animateColorAsState(
                            targetValue = if (note.isImportant) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(durationMillis = 300),
                            label = "cardColor"
                        )
                        val cardElevation by animateDpAsState(
                            targetValue = if (note.isImportant) 8.dp else 2.dp,
                            animationSpec = tween(durationMillis = 300),
                            label = "cardElevation"
                        )
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editingNote = note
                                    titleInput = note.title
                                    contentInput = note.content
                                    isTitleValid = true
                                    isContentValid = true
                                    titleTouched = false
                                    contentTouched = false
                                }
                                .animateContentSize(animationSpec = tween(durationMillis = 300)),
                            elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                AnimatedVisibility(
                                    visible = note.content.isNotBlank(),
                                    enter = expandVertically(animationSpec = tween(durationMillis = 300)),
                                    exit = shrinkVertically(animationSpec = tween(durationMillis = 300))
                                ) {
                                    Text(
                                        note.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "Last updated: ${note.date}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        viewModel.updateNote(note.copy(isImportant = !note.isImportant))
                                    }) {
                                        Icon(
                                            imageVector = if (note.isImportant) Icons.Filled.Star else Icons.Filled.StarBorder,
                                            contentDescription = "Mark as important",
                                            tint = if (note.isImportant) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { showDeleteDialog = note }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete note",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            showDeleteDialog?.let { noteToDelete ->
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = null },
                    title = { Text("Delete Note") },
                    text = { Text("Are you sure you want to delete this note: \"${noteToDelete.title}\"?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteNote(noteToDelete)
                            scope.launch { snackbarHostState.showSnackbar("Note deleted!") }
                            if (editingNote?.id == noteToDelete.id) {
                                editingNote = null
                                titleInput = ""
                                contentInput = ""
                                isTitleValid = false
                                isContentValid = false
                                titleTouched = false
                                contentTouched = false
                            }
                            showDeleteDialog = null
                        }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}