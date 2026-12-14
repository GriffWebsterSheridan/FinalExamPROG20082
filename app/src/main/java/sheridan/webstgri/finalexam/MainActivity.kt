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

@Composable
fun HomeScreen(
    settings: UserSettings,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ){
        Text(
            text = if (settings.userName.isBlank()){
                "Welcome"
            } else {
                "Welcome, ${settings.userName}"
            },
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Your current settings",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ){
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
                        Text(
                        text = "User Name",
                fontSize = 14.sp
            )

            Text(
                text = settings.userName.ifBlank {
                    "Not set"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider()

            Text(
                text = "Refresh Interval",
                fontSize = 14.sp
            )

            Text(
                text = "${settings.refreshInterval} minutes",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider()

            Text(
                text = "Display Notifications",
                fontSize = 14.sp
            )

            Text(
                text = if (settings.displayNotifications) {
                    "Enabled"
                } else {
                    "Disabled"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    Button(
        onClick = onOpenSettings,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Open Settings",
            fontSize = 18.sp
        )
    }
}

@compostable
fun SettingsScreen(
    settings: UserSettings,
    modifier: Modifier = Modifier,
    onUserNameChange: (String) -> Unit,
    onRefreshIntervalChange: (Int) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onBack: () -> Unit
){
    var userName by rememberSaveable {
        mutableStateOf(settings.userName)
    }

    var refreshInterval by rememberSaveable {
        mutableStateOf(settings.refreshInterval)
    }

    var displayNotifications by rememberSaveable {
        mutableStateOf(settings.displayNotifications)
    }

    val refreshOptions = listOf(15,30,60)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        Text(
            text = "User Name",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = userName,
            onValueChange = {newName -> userName = newName
            onUserNameChange(newName)},

            label = {
                Text("Enter your name")
            },

            singleLine = true,

            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        Text(
            text = "Refresh Interval",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            modifier = Modifier.selectableGroup()
        ) {

            refreshOptions.forEach { interval ->

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .selectable(
                            selected =
                                refreshInterval == interval,

                            onClick = {

                                refreshInterval = interval

                                onRefreshIntervalChange(interval)
                            },

                            role = Role.RadioButton
                        ),

                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = refreshInterval == interval,

                        onClick = null
                    )


                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Text(
                        text = "$interval min",
                        fontSize = 18.sp
                    )
                }
            }
        }


        HorizontalDivider()

        Text(
            text = "Notifications",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(

                checked = displayNotifications,

                onCheckedChange = { checked ->

                    displayNotifications = checked

                    onNotificationsChange(checked)
                }
            )

            Text(
                text = "Display Notifications",
                fontSize = 18.sp
            )
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Back to Home",
                fontSize = 18.sp
            )
        }

        Text(
            text = "Changes are saved automatically.",

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            fontSize = 14.sp,

            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )
    }
}