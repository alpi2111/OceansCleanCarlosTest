package com.carlos.oceanscleanct

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.NEXUS_5
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.carlos.oceanscleanct.models.Task
import com.carlos.oceanscleanct.ui.theme.OceansCleanCTTheme
import com.carlos.oceanscleanct.ui.view_model.MainViewModel
import com.carlos.oceanscleanct.ui.view_model.MainViewModelFactory
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    companion object {
        internal val sdf by lazy { DateTimeFormatter.ofPattern("MMM dd, HH:mm") }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OceansCleanCTTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TaskListScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(
    showBackground = true, showSystemUi = true, device = NEXUS_5
)
@Composable
fun TaskListScreenPreview() {
    OceansCleanCTTheme {
        Scaffold { padding ->
            TaskListScreen(modifier = Modifier.fillMaxSize().padding(padding))
        }
    }
}

@Composable
fun TaskListScreen(modifier: Modifier) { // Changed the repository to use a view model instead
    val factory = remember { MainViewModelFactory() }
    val viewModel: MainViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle() // Using the uiState for listening changes provided by the view model
    var newTaskText by remember { mutableStateOf("") }
    val context = LocalContext.current
//    val tasks = remember { mutableListOf<Task>() } // These lines (78 and 80) were commented and the ui state was used instead.

//    tasks.addAll(state.listOfTasks)

    val listState = rememberLazyListState()
    LaunchedEffect(state.listOfTasks.size) {
        if (state.listOfTasks.isNotEmpty()) {
            listState.animateScrollToItem(state.listOfTasks.lastIndex)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp).imePadding() // Using modifier parent to respect the Scaffold padding and have a good UI consistency. Added the imePadding to avoid the keyboard cover the list.
    ) {
        // Input section
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(value = newTaskText, onValueChange = { newTaskText = it }, modifier = Modifier.weight(1f), placeholder = { Text(stringResource(R.string.enter_task)) })

            Button(onClick = {
                if (newTaskText.isNotBlank()) {
                    viewModel.addTask(Task(title = newTaskText.trim())) // To add new Tasks to the list is better to use the view model instead of the local commented tasks variable
                    newTaskText = ""
                } else {
                    Toast.makeText(context, "Please add a task name", Toast.LENGTH_SHORT).show() // Added a simple message to provide user feedback.
                }
            }) {
                Text(stringResource(R.string.add_task))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task list
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(items = state.listOfTasks, key = { it.hashCode() }) { task -> // Using state.listOfTasks for listening state changes.
                TaskItem(task)
            }
        }
    }
}

@Composable
fun TaskItem(task: Task) {
    val formattedDate = remember(task.createdAt) {
        formatTimestamp(task.createdAt)
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = task.title, style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = formattedDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    return Instant
        .ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(MainActivity.sdf)
}