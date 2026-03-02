package com.example.module_43

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SearchScreen() }
    }
}

@Composable
fun SearchScreen() {

    val context = LocalContext.current
    val allRepos = remember { loadRepos(context) }

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Repo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var searchJob by remember { mutableStateOf<Job?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        TextField(
            value = query,
            onValueChange = { newText ->
                query = newText

                searchJob?.cancel()

                searchJob = scope.launch {
                    isLoading = true
                    delay(500) // debounce

                    results = allRepos.filter {
                        it.full_name.contains(query, ignoreCase = true)
                    }

                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search repository") }
        )

        Spacer(Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        LazyColumn {
            items(results) { repo ->
                Column(Modifier.padding(8.dp)) {
                    Text(repo.full_name, style = MaterialTheme.typography.titleMedium)
                    Text(repo.description ?: "")
                    Text("⭐ ${repo.stargazers_count} | ${repo.language}")
                }
            }
        }
    }
}