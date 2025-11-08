package com.zincstate.minimalistlauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zincstate.minimalistlauncher.data.AppInfo
import com.zincstate.minimalistlauncher.ui.composables.DrawerAppItem
import com.zincstate.minimalistlauncher.ui.theme.Gray
import com.zincstate.minimalistlauncher.ui.theme.LightGray
import kotlinx.coroutines.launch

@Composable
fun AppDrawerScreen(
    allApps: List<AppInfo>,
    onClose: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val filteredApps = allApps.filter {
        it.label.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 24.dp)
            .pointerInput(Unit) {
                // Swipe down to close
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    if (dragAmount > 50) { // Simple swipe down check
                        onClose()
                    }
                }
            }
    ) {
        // Search Bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text("Search app...", color = LightGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = LightGray) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Gray,
                unfocusedContainerColor = Gray,
                disabledContainerColor = Gray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            )
        )

        // Alphabet Scroller
        AlphabetScroller(onLetterClick = { letter ->
            val position = if (letter == "#") {
                // Find first app that does NOT start with a letter
                filteredApps.indexOfFirst { it.label.isNotBlank() && !it.label.first().isLetter() }
            } else {
                // Find first app that starts with the letter
                filteredApps.indexOfFirst { it.label.startsWith(letter, ignoreCase = true) }
            }

            if (position != -1) {
                coroutineScope.launch {
                    lazyListState.scrollToItem(position)
                }
            }
        })

        // App List
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredApps, key = { it.packageName }) { app ->
                DrawerAppItem(app = app)
            }
        }
    }
}

@Composable
fun AlphabetScroller(onLetterClick: (String) -> Unit) {
    // Create a list of all letters A-Z, plus "#" at the end
    val letters = ('A'..'Z').map { it.toString() } + "#"

    // Use LazyRow for a horizontally scrolling list
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), // Space between letters
        contentPadding = PaddingValues(horizontal = 16.dp) // Padding at start and end
    ) {
        items(letters) { letter ->
            Text(
                text = letter,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .clickable { onLetterClick(letter) }
                    .padding(horizontal = 8.dp), // Clickable area for each letter
                textAlign = TextAlign.Center
            )
        }
    }
}