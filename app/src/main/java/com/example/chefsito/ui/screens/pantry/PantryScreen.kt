package com.example.chefsito.ui.screens.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chefsito.data.local.entity.IngredientEntity
import com.example.chefsito.ui.components.ChefsitoBackButton
import com.example.chefsito.ui.components.ChefsitoConfirmDialog
import com.example.chefsito.ui.components.ChefsitoIconButton
import com.example.chefsito.ui.components.ChefsitoMessageBanner
import com.example.chefsito.ui.components.MessageType
import com.example.chefsito.ui.theme.*
import com.example.chefsito.ui.viewmodel.ChefViewModel
import com.upchiapas.chefsito.BuildConfig

@Composable
fun PantryScreen(
    viewModel: ChefViewModel,
    modifier: Modifier = Modifier,
    onNavigatePlan: () -> Unit = {},
) {
    val pantryIngredients by viewModel.pantryIngredients.collectAsState()
    val currentBudget by viewModel.userBudget.collectAsState()

    var budgetText by remember { mutableStateOf(currentBudget.toInt().toString()) }
    LaunchedEffect(currentBudget) {
        budgetText = currentBudget.toInt().toString()
    }

    // Estados locales para el diálogo de agregar insumo
    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    // Estados para controlar la edición de un ingrediente existente
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedIngredient by remember { mutableStateOf<IngredientEntity?>(null) }
    var editPriceText by remember { mutableStateOf("") }

    // Estados para el diálogo de confirmación de borrado
    var showDeleteDialog by remember { mutableStateOf(false) }
    var ingredientToDelete by remember { mutableStateOf<IngredientEntity?>(null) }

    // Estados para el banner de mensajes (feedback)
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackTitle by remember { mutableStateOf("") }
    var feedbackType by remember { mutableStateOf(MessageType.SUCCESS) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            kotlinx.coroutines.delay(3000)
            feedbackMessage = null
        }
    }

    val totalPrice = pantryIngredients.sumOf { it.userCost }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoCrema)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {
            // Cabecera y Resumen
            item {
                ChefsitoBackButton(
                    text = "Configurar Plan",
                    onBackClick = onNavigatePlan
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (feedbackMessage != null) {
                    ChefsitoMessageBanner(
                        title = feedbackTitle,
                        message = feedbackMessage!!,
                        type = feedbackType
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NaranjaCoral
                )
                Text(
                    text = "Mi Despensa",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TintaComic
                )
                Text(
                    text = "Anota cuánto pagaste por cada ingrediente que tienes",
                    fontSize = 12.sp,
                    color = TintaComic.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tarjeta de Valor Total
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, TintaComic, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "En casa",
                                fontSize = 12.sp,
                                color = TintaComic.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${pantryIngredients.size} ingredientes",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TintaComic
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Costo de tu despensa",
                                fontSize = 12.sp,
                                color = TintaComic.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "$${totalPrice.toInt()} MXN",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdeFresco
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Presupuesto objetivo del usuario (se comparte con Planificar).
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, TintaComic, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "PRESUPUESTO OBJETIVO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TintaComic.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() }) {
                                    budgetText = value
                                    viewModel.updateBudget(value.toDoubleOrNull() ?: 0.0)
                                }
                            },
                            label = { Text("¿Cuánto quieres gastar? (MXN)") },
                            leadingIcon = {
                                Text(
                                    text = "$",
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeFresco,
                                    fontSize = 18.sp
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        dialogError = null
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(2.dp, TintaComic, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza)
                ) {
                    Text(
                        text = "+ Agregar ingrediente",
                        color = TintaComic,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "LISTA DE INGREDIENTES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TintaComic.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Lista dinámica de Room
            items(pantryIngredients, key = { it.id }) { ingredient ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(2.dp, TintaComic, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = BlancoPuro)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = ingredient.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TintaComic
                            )
                            Text(
                                text = ingredient.category,
                                fontSize = 11.sp,
                                color = NaranjaCoral,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$${ingredient.userCost.toInt()} MXN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = VerdeFresco,
                                modifier = Modifier.clickable {
                                    selectedIngredient = ingredient
                                    editPriceText = ingredient.userCost.toString()
                                    showEditDialog = true
                                }
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Botón compacto de edición: no compite con el texto
                            // porque el bloque izquierdo ya usa weight(1f).
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(FondoCrema)
                                    .clickable {
                                        selectedIngredient = ingredient
                                        editPriceText = ingredient.userCost.toString()
                                        showEditDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar precio",
                                    tint = NaranjaCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            ChefsitoIconButton(
                                onClick = {
                                    ingredientToDelete = ingredient
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = {
                dialogError = null
                showAddDialog = false
            },
            modifier = Modifier.border(2.dp, TintaComic, RoundedCornerShape(16.dp)),
            containerColor = FondoCrema,
            title = {
                Text(text = "Agregar insumo a despensa", fontWeight = FontWeight.Bold, color = TintaComic)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    if (dialogError != null) {
                        ChefsitoMessageBanner(
                            title = "ERROR",
                            message = dialogError!!,
                            type = MessageType.WARNING
                        )
                    }

                    OutlinedTextField(
                        value = newName,
                        onValueChange = {
                            newName = it
                            dialogError = null
                        },
                        label = { Text("Nombre (ej. Pollo, Huevo)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("¿Cuánto pagaste? (MXN)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = newName.trim()
                        val priceParsed = newPrice.toDoubleOrNull() ?: 0.0

                        when {
                            trimmedName.isBlank() -> {
                                dialogError = "El nombre del ingrediente no puede estar vacío."
                            }
                            pantryIngredients.any {
                                it.name.equals(trimmedName, ignoreCase = true)
                            } -> {
                                dialogError = "Ese ingrediente ya está en tu despensa."
                            }
                            else -> {
                                viewModel.saveIngredient(trimmedName, "Abarrotes / General", priceParsed)

                                feedbackTitle = "ÉXITO"
                                feedbackMessage = "$trimmedName se agregó a tu despensa."
                                feedbackType = MessageType.SUCCESS

                                newName = ""
                                newPrice = ""
                                dialogError = null
                                showAddDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeFresco)
                ) {
                    Text("Guardar", color = BlancoPuro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogError = null
                    showAddDialog = false
                }) {
                    Text("Cancelar", color = TintaComic, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showEditDialog && selectedIngredient != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            modifier = Modifier.border(2.dp, TintaComic, RoundedCornerShape(16.dp)),
            containerColor = FondoCrema,
            title = {
                Text(text = "Editar costo de ${selectedIngredient?.name}", fontWeight = FontWeight.Bold, color = TintaComic)
            },
            text = {
                OutlinedTextField(
                    value = editPriceText,
                    onValueChange = { editPriceText = it },
                    label = { Text("¿Cuánto pagaste? (MXN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val current = selectedIngredient
                        if (current != null) {
                            val newPriceParsed = editPriceText.toDoubleOrNull() ?: current.userCost
                            viewModel.saveIngredient(
                                name = current.name,
                                category = current.category,
                                userCost = newPriceParsed,
                                id = current.id
                            )
                            feedbackTitle = "ACTUALIZADO"
                            feedbackMessage = "Se actualizó el costo de ${current.name}."
                            feedbackType = MessageType.SUCCESS
                        }
                        showEditDialog = false
                        selectedIngredient = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeFresco)
                ) {
                    Text("Actualizar", color = BlancoPuro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar", color = TintaComic, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showDeleteDialog && ingredientToDelete != null) {
        ChefsitoConfirmDialog(
            title = "¿Borrar ${ingredientToDelete?.name}?",
            message = "También se eliminará su precio de tu despensa.",
            confirmText = "Borrar",
            dismissText = "Cancelar",
            onConfirm = {
                viewModel.removeIngredient(ingredientToDelete!!)
                feedbackTitle = "ELIMINADO"
                feedbackMessage = "${ingredientToDelete?.name} se borró de tu despensa."
                feedbackType = MessageType.DELETE
                showDeleteDialog = false
                ingredientToDelete = null
            },
            onDismiss = {
                showDeleteDialog = false
                ingredientToDelete = null
            }
        )
    }
}