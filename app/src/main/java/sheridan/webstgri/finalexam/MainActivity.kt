package sheridan.webstgri.finalexam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

//Added imports from assignment 4
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinalExamTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
                SettingsApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsApp() {
    val context = LocalContext.current

    val dataStore = remember {
        SettingsDataStore(context.applicationContext)
    }

    val coroutineScope = rememberCoroutineScope()

    val settings by dataStore.settings.collectAsState(
        initial = null
    )

    var showSettings by rememberSaveable{
        mutableStateOf(false)
    }

    BackHandler(enabled = showSettings) {
        showSettings = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (showSettings) "Settings"
                        else "Home"
                    )
                },

                navigationIcon = {
                    if (showSettings) {
                        TextButton(
                            onClick = {
                                showSettings = false
                            }
                        ){
                            Text("Back")
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }

    ){
        innerPadding ->
        val currentSettings = settings

        if (currentSettings == null){
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ){
                CircularProgressIndicator()
            }
        } else if (showSettings){
            SettingsScreen(
                settings = currentSettings,

                modifier = Modifier.padding(innerPadding),

                onUserNameChange = { name ->
                    coroutineScope.launch {
                        dataStore.saveUserName(name)
                    }
                },

                onRefreshIntervalChange = {
                    interval ->
                    coroutineScope.launch {
                        dataStore.saveRefreshInterval(interval)
                    }
                },

                onNotificationsChange = { enabled ->

                    coroutineScope.launch {
                        dataStore.saveDisplayNotifications(enabled)
                    }
                },

                onBack = {
                    showSettings = false
                }

            )
        } else {
            HomeScreen(
                settings = currentSettings,
                modifier = Modifier.padding(innerPadding),
                onOpenSettings = {
                    showSettings = true
                    }
            )
        }
    }
}

