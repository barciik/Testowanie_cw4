package eu.bart.testowanieapka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import eu.bart.testowanieapka.data.Person
import eu.bart.testowanieapka.viewmodel.ContactViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel: ContactViewModel by viewModels()
        setContent {
            MyContactsApp(viewModel)
        }
    }
}

enum class Screen(val route: String, val title: String) {
    Home("home", "Ekran Główny"),
    Add("add", "Dodaj Osobę"),
    List("list", "Lista Osób"),
    Delete("delete", "Usuń Osobę")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyContactsApp(viewModel: ContactViewModel) {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route ?: Screen.Home.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "") },
                navigationIcon = {
                    if (currentRoute != Screen.Home.route) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (currentRoute == Screen.Home.route) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Dodaj") },
                        selected = false,
                        onClick = { navController.navigate(Screen.Add.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = null) },
                        label = { Text("Lista") },
                        selected = false,
                        onClick = { navController.navigate(Screen.List.route) }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        label = { Text("Usuń") },
                        selected = false,
                        onClick = { navController.navigate(Screen.Delete.route) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController) }
            composable(Screen.Add.route) { AddPersonScreen(navController, viewModel) }
            composable(Screen.List.route) { ListPersonScreen(viewModel) }
            composable(Screen.Delete.route) { DeletePersonScreen(viewModel) }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Wybierz akcję:", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate(Screen.Add.route) },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) { Text("Dodaj Osobę") }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { navController.navigate(Screen.List.route) },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) { Text("Wyświetl Listę") }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { navController.navigate(Screen.Delete.route) },
            modifier = Modifier.fillMaxWidth(0.7f),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) { Text("Usuń Osobę") }
    }
}

@Composable
fun AddPersonScreen(navController: NavController, viewModel: ContactViewModel) {
    var fName by remember { mutableStateOf("") }
    var lName by remember { mutableStateOf("") }
    var birth by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var addr by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
        Text("Wypełnij dane:", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = fName, onValueChange = { fName = it }, label = { Text("Imię") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = lName, onValueChange = { lName = it }, label = { Text("Nazwisko") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = birth, onValueChange = { birth = it }, label = { Text("Data ur. (DD-MM-YYYY)") }, modifier = Modifier.fillMaxWidth())

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Telefon") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Adres") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            if (fName.isNotBlank() && lName.isNotBlank()) {
                viewModel.addPerson(Person(0, fName, lName, birth, phone, email, addr))
                navController.popBackStack()
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("Zapisz")
        }
    }
}

@Composable
fun ListPersonScreen(viewModel: ContactViewModel) {
    val persons by viewModel.allPersons.collectAsState()

    if (persons.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Brak danych do wyświetlenia")
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            items(persons) { person ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "${person.firstName} ${person.lastName}", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Tel: ${person.phoneNumber}")
                        Text(text = "Email: ${person.email}")
                    }
                }
            }
        }
    }
}

@Composable
fun DeletePersonScreen(viewModel: ContactViewModel) {
    val persons by viewModel.allPersons.collectAsState()

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item { Text("Kliknij ikonę kosza, aby usunąć:", modifier = Modifier.padding(bottom = 8.dp)) }
        items(persons) { person ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "${person.firstName} ${person.lastName}")
                        Text(text = person.email, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { viewModel.deletePerson(person) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}