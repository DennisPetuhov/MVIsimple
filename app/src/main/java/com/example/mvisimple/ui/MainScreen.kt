package com.example.mvisimple.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mvisimple.MainViewModel
import com.example.mvisimple.mvi.MainEffect
import com.example.mvisimple.mvi.MainIntent
import com.example.mvisimple.mvi.MainState

/**
 * MainScreen composable implementing MVI pattern.
 * 
 * Design Patterns:
 * - Observer Pattern: Observing state changes via StateFlow
 * - Strategy Pattern: Different UI behaviors based on state
 * 
 * SOLID Principles:
 * - Single Responsibility: Only handles UI rendering
 * - Dependency Inversion: Depends on ViewModel abstraction
 * 
 * Benefits:
 * - Reactive UI: Automatically updates when state changes
 * - Separation of Concerns: UI logic separated from business logic
 * - Testability: State-driven UI is easier to test
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Handle side effects
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MainEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
                is MainEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is MainEffect.NavigateToDetails -> {
                    // Handle navigation
                }
            }
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        MainContent(
            state = state,
            onIntent = viewModel::handleIntent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun MainContent(
    state: MainState,
    onIntent: (MainIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Title
        Text(
            text = "MVI Pattern Demo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Loading indicator
        if (state.isLoading) {
            CircularProgressIndicator()
            Text("Loading data...")
        }
        
        // Data loaded indicator
        if (state.isDataLoaded) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = "✓ Data Successfully Loaded",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Counter section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Counter: ${state.counter}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { onIntent(MainIntent.UpdateCounter(false)) }
                    ) {
                        Text("-")
                    }
                    
                    Button(
                        onClick = { onIntent(MainIntent.UpdateCounter(true)) }
                    ) {
                        Text("+")
                    }
                }
            }
        }
        
        // Text input section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = { onIntent(MainIntent.UpdateText(it)) },
                    label = { Text("Enter text") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = state.error != null
                )
                
                if (state.error != null) {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Button(
                    onClick = { onIntent(MainIntent.ClearText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text("Clear Text")
                }
            }
        }
        
        // Action buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onIntent(MainIntent.LoadData) },
                modifier = Modifier.weight(1f),
                enabled = !state.isLoading
            ) {
                Text("Load Data")
            }
            
            Button(
                onClick = { onIntent(MainIntent.ShowError) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Show Error")
            }
        }
    }
}