@file:OptIn(ExperimentalMaterial3Api::class)

package com.paoloesan.formulariofrutas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.paoloesan.formulariofrutas.ui.theme.FormularioFrutasTheme

data class Fruit(
    val name: String,
    val weight: String,
    val quantity: String,
    val type: String
)

class FruitViewModel : ViewModel() {
    var fruitList = mutableStateListOf<Fruit>()
        private set

    fun addFruit(fruit: Fruit) {
        fruitList.add(fruit)
    }

    fun removeFruit(fruit: Fruit) {
        fruitList.remove(fruit)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FormularioFrutasTheme {
                FruitApp()
            }
        }
    }
}

@Composable
fun FruitApp(viewModel: FruitViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Formulario", "Ver Frutas")
    val icons = listOf(Icons.Default.Add, Icons.AutoMirrored.Filled.List)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "FRUTIFORMULARIO",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    scrolledContainerColor = Color.Unspecified,
                    navigationIconContentColor = Color.Unspecified,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = Color.Unspecified
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = title) },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(targetState = selectedTab, label = "TabTransition") { targetTab ->
                when (targetTab) {
                    0 -> FruitForm(onFruitAdded = { 
                        viewModel.addFruit(it)
                        selectedTab = 1 // Auto-switch to list to see the result
                    })
                    1 -> FruitList(
                        fruits = viewModel.fruitList,
                        onDeleteFruit = { viewModel.removeFruit(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun FruitForm(onFruitAdded: (Fruit) -> Unit) {
    var name by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }

    var showError by remember { mutableStateOf(false) }

    // Validation logic
    val isNameValid = name.length > 1
    val weightValue = weight.toDoubleOrNull()
    val isWeightValid = weightValue != null && weightValue > 0.5 && weightValue <= 10
    val quantityValue = quantity.toIntOrNull()
    val isQuantityValid = quantityValue != null && quantityValue >= 1 && quantityValue <= 17

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Restaurant,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Registrar Nueva Fruta",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = name,
            onValueChange = { 
                name = it
                showError = false 
            },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = showError && !isNameValid,
            supportingText = {
                if (showError && !isNameValid) {
                    Text("Mínimo 2 caracteres", color = MaterialTheme.colorScheme.error)
                } else {
                    Text("Más de 1 carácter")
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = weight,
                onValueChange = { 
                    if (it.isEmpty() || it.toDoubleOrNull() != null) {
                        weight = it
                        showError = false
                    }
                },
                label = { Text("Peso (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                isError = showError && !isWeightValid,
                supportingText = {
                    if (showError && !isWeightValid) {
                        Text("Entre 0.5 y 10 kg", color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("0.5 - 10 kg")
                    }
                }
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = { 
                    if (it.isEmpty() || it.toIntOrNull() != null) {
                        quantity = it
                        showError = false
                    }
                },
                label = { Text("Cantidad") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                isError = showError && !isQuantityValid,
                supportingText = {
                    if (showError && !isQuantityValid) {
                        Text("Entre 1 y 17", color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("1 - 17")
                    }
                }
            )
        }

        OutlinedTextField(
            value = type,
            onValueChange = { type = it },
            label = { Text("Variedad / Tipo (Opcional)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (showError) {
            Text(
                "Por favor, revisa los datos ingresados",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                if (isNameValid && isWeightValid && isQuantityValid) {
                    onFruitAdded(Fruit(name, weight, quantity, type))
                    name = ""
                    weight = ""
                    quantity = ""
                    type = ""
                    showError = false
                } else {
                    showError = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("GUARDAR EN CANASTA", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FruitList(fruits: List<Fruit>, onDeleteFruit: (Fruit) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (fruits.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.AutoMirrored.Filled.List,
                        contentDescription = null, 
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    Text(
                        "La canasta está vacía", 
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(fruits) { fruit ->
                    FruitCard(fruit, onDelete = { onDeleteFruit(fruit) })
                }
            }
        }
    }
}

@Composable
fun FruitCard(fruit: Fruit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fruit.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fruit.name, 
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (fruit.type.isNotBlank()) {
                    Text(
                        text = fruit.type, 
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${fruit.weight} kg",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Cant: ${fruit.quantity}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
