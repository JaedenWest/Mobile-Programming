package com.todolist.ui.todolistscreen

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todolist.domain.TodoEntity
import com.todolist.util.DateTimeUtils
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField

@Composable
fun TodoListScreenRoot(
    viewModel: ToDoListScreenViewModel,
    onItemClick: (Int) -> Unit
) {
    val itemList by viewModel.todoListItems.observeAsState(emptyList())
    val context = LocalContext.current

    TodoListScreen(
        itemList = itemList,
        onAddItem = { item ->
            viewModel.insertTodoItemToRepository(item)
            Log.d("TodoListScreen", "Item Inserted: $item")
        },
        onToggleCompleted = { item ->
            viewModel.toggleTaskCompleted(item)
        },
        onClearCompleted = {
            viewModel.clearCompletedTasks()
        },
        onItemClick = onItemClick,
        onLogout = {viewModel.logout(context)}
    )
}

@Composable
fun TodoListScreen(
    itemList: List<TodoEntity>,
    onAddItem: (String) -> Unit,
    onToggleCompleted: (TodoEntity) -> Unit,
    onClearCompleted: () -> Unit,
    onItemClick: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "To Do List",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Log out"
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text("Add Task") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    if (textInput.isNotBlank()) {
                        onAddItem(textInput)
                        textInput = ""
                    }
                }
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("To Do Items", style = MaterialTheme.typography.titleMedium)
            if (itemList.any { it.isCompleted }) {
                TextButton(onClick = onClearCompleted) {
                    Text("Clear Completed")
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(itemList, key = { it.id }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item.id) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = item.isCompleted,
                            onCheckedChange = { onToggleCompleted(item) }
                        )
                        Text(
                            text = if (item.quantity > 1) "${item.title} ×${item.quantity}" else item.title,                            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium
                        )
                    }

                    Text(
                        text = DateTimeUtils.formatDateTime(item.dueDate),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TodoListScreenPreview() {
    MaterialTheme {
        TodoListScreen(
            itemList = listOf(
                TodoEntity(id = 1, title = "Finish Android project", isCompleted = false, dueDate = System.currentTimeMillis()),
                TodoEntity(id = 2, title = "Buy groceries", isCompleted = false, dueDate = System.currentTimeMillis()),
                TodoEntity(id = 3, title = "Read 20 pages", isCompleted = true, dueDate = 0L)
            ),
            onAddItem = {},
            onToggleCompleted = {},
            onClearCompleted = {},
            onItemClick = {},
            onLogout = {}
        )
    }
}
