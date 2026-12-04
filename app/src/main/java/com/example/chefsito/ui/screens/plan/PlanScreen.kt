package com.example.chefsito.ui.screens.plan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.chefsito.BuildConfig
import com.example.chefsito.data.domain.RecipeCostBreakdown
import com.example.chefsito.ui.recipe.DayPlan
import com.example.chefsito.ui.recipe.RecipeUiState
import com.example.chefsito.ui.recipe.RecipeViewModel
import com.example.chefsito.ui.theme.*
import com.example.chefsito.ui.viewmodel.ChefViewModel
import java.util.Calendar
import java.util.TimeZone

private val weekDays = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"
)

private fun todayName(): String {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("America/Mexico_City"))
    // Calendar: domingo = 1, lunes = 2 ... sábado = 7. Índice lunes = 0.
    val index = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    return weekDays[index]
}

@Composable
fun PlanScreen(
    viewModel: ChefViewModel,
    recipeViewModel: RecipeViewModel,
    onNavigateHome: () -> Unit = {},
    onNavigatePantry: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    onNavigateRecipe: (Long) -> Unit = {},
    onToggleFavorite: (Long) -> Unit = {}
) {
    val currentBudget by viewModel.userBudget.collectAsState()
    val pantry by viewModel.pantryIngredients.collectAsState()
    val recipeUiState by recipeViewModel.uiState.collectAsState()

    var budgetText by remember { mutableStateOf(currentBudget.toInt().toString()) }
    var selectedTab by remember { mutableStateOf("Día") }
    var showAddRecipeDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(currentBudget) {
        budgetText = currentBudget.toInt().toString()
    }

    recipeUiState.error?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            recipeViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoCrema)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "v${BuildConfig.VERSION_NAME}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = NaranjaCoral
        )
        Text(
            text = "Configurar Plan",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TintaComic
        )
        Text(
            text = if (selectedTab == "Semana") {
                "Presupuesto semanal repartido entre 7 días"
            } else {
                "Plan del día · Desayuno, Comida y Cena"
            },
            fontSize = 12.sp,
            color = TintaComic.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Despensa registrada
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
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp))
                            .background(VerdeFresco, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Despensa",
                            tint = BlancoPuro,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Despensa registrada",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TintaComic
                        )
                        Text(
                            text = "${pantry.size} ingrediente(s) con costo capturado",
                            fontSize = 11.sp,
                            color = TintaComic.copy(alpha = 0.6f)
                        )
                    }
                }

                TextButton(
                    onClick = onNavigatePantry,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Editar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NaranjaCoral
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Catálogo Dinámico en la Nube AWS (Sincronización + Nuevas Recetas)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, TintaComic, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BlancoPuro)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Catálogo Dinámico (${recipeUiState.recipes.size} recetas)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TintaComic
                        )
                        Text(
                            text = "Sincroniza con AWS RDS o agrega nuevas recetas actualizadas",
                            fontSize = 11.sp,
                            color = TintaComic.copy(alpha = 0.6f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { recipeViewModel.syncDynamicRecipesFromCloud(fetchNewExternal = true) },
                        enabled = !recipeUiState.isSyncingCatalog,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmarilloMostaza),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            tint = TintaComic,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (recipeUiState.isSyncingCatalog) "Sincronizando..." else "Actualizar",
                            color = TintaComic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = { showAddRecipeDialog = true },
                        modifier = Modifier
                            .height(40.dp)
                            .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeFresco),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = BlancoPuro,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Nueva receta",
                            color = BlancoPuro,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "TIPO DE PLAN",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TintaComic.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Día", "Semana").forEach { tab ->
                val isSelected = selectedTab == tab
                Button(
                    onClick = { selectedTab = tab },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(2.dp, TintaComic, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) AmarilloMostaza else BlancoPuro
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = tab,
                        color = TintaComic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (selectedTab == "Semana") "PRESUPUESTO SEMANAL" else "PRESUPUESTO DEL DÍA",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TintaComic.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(2.dp, TintaComic, RoundedCornerShape(12.dp))
                .background(BlancoPuro, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeFresco
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = budgetText,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        budgetText = newValue
                        val parsed = newValue.toDoubleOrNull() ?: 0.0
                        viewModel.updateBudget(parsed)
                    }
                },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TintaComic
                ),
                cursorBrush = SolidColor(TintaComic),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Text(
                text = "MXN",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TintaComic.copy(alpha = 0.5f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(50, 100, 150, 200).forEach { amount ->
                val isSelected = currentBudget == amount.toDouble()
                Button(
                    onClick = { viewModel.updateBudget(amount.toDouble()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp)),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) VerdeFresco else BlancoPuro
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "$$amount",
                        color = if (isSelected) BlancoPuro else TintaComic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val budget = budgetText.toDoubleOrNull()
                if (budget == null || budget <= 0.0) {
                    Toast.makeText(context, "Ingresa un presupuesto válido", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                recipeViewModel.generateRecipe(
                    budget = budget,
                    planType = selectedTab,
                    dayOfWeek = if (selectedTab == "Día") todayName() else null
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .border(2.dp, TintaComic, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaranjaCoral),
            enabled = !recipeUiState.isGeneratingRecipe
        ) {
            if (recipeUiState.isGeneratingRecipe) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = BlancoPuro,
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Calculando costos...",
                    color = BlancoPuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            } else {
                Text(
                    text = if (selectedTab == "Semana") "Generar plan semanal" else "Generar plan del día",
                    color = BlancoPuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        recipeUiState.message?.let { message ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeFresco
            )
        }

        if (selectedTab == "Semana" &&
            recipeUiState.planType == "Semana" &&
            recipeUiState.weeklyPlans.isNotEmpty()
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            WeeklyPlanSection(
                plans = recipeUiState.weeklyPlans,
                onOpenRecipe = onNavigateRecipe
            )
        } else if (selectedTab == "Día" &&
            recipeUiState.planType == "Día" &&
            recipeUiState.mealOptions.isNotEmpty()
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            DayOptionsSection(
                uiState = recipeUiState,
                onToggleFavorite = onToggleFavorite,
                onOpenRecipe = onNavigateRecipe
            )
        }
    }

    if (showAddRecipeDialog) {
        AddDynamicRecipeDialog(
            onDismiss = { showAddRecipeDialog = false },
            onSave = { title, desc, mealType, day, minutes, rawIngs, rawSteps ->
                recipeViewModel.createNewDynamicRecipe(
                    title = title,
                    description = desc,
                    mealType = mealType,
                    dayOfWeek = day,
                    prepTimeMinutes = minutes,
                    difficulty = "Fácil",
                    rawIngredientsText = rawIngs,
                    rawStepsText = rawSteps
                )
                showAddRecipeDialog = false
            }
        )
    }
}

@Composable
private fun AddDynamicRecipeDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        mealType: String,
        dayOfWeek: String,
        minutes: Int,
        rawIngredients: String,
        rawSteps: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf("Comida") }
    var dayOfWeek by remember { mutableStateOf(todayName()) }
    var minutesText by remember { mutableStateOf("25") }
    var ingredientsText by remember {
        mutableStateOf("3 piezas de tortilla de maíz|6.0\n150 g de pollo|25.0\n2 piezas de jitomate|5.0")
    }
    var stepsText by remember {
        mutableStateOf("Cocina el pollo y deshébralo.\nPrepara la salsa con el jitomate.\nSirve caliente con las tortillas.")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.border(2.dp, TintaComic, RoundedCornerShape(16.dp)),
        containerColor = FondoCrema,
        title = {
            Text(
                text = "Publicar nueva receta en catálogo",
                fontWeight = FontWeight.Bold,
                color = TintaComic,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del platillo") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción breve") },
                    maxLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Desayuno", "Comida", "Cena").forEach { type ->
                        Button(
                            onClick = { mealType = type },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mealType == type) AmarilloMostaza else BlancoPuro
                            ),
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Text(type, color = TintaComic, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { if (it.all(Char::isDigit)) minutesText = it },
                    label = { Text("Tiempo (minutos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ingredientsText,
                    onValueChange = { ingredientsText = it },
                    label = { Text("Ingredientes (1 por línea, opcional |Costo)") },
                    minLines = 3
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Pasos (1 por línea)") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && ingredientsText.isNotBlank()) {
                        onSave(
                            title,
                            description,
                            mealType,
                            dayOfWeek,
                            minutesText.toIntOrNull() ?: 25,
                            ingredientsText,
                            stepsText
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VerdeFresco)
            ) {
                Text("Guardar en AWS + App", color = BlancoPuro, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TintaComic, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DayOptionsSection(
    uiState: RecipeUiState,
    onToggleFavorite: (Long) -> Unit,
    onOpenRecipe: (Long) -> Unit
) {
    Text(
        text = "OPCIONES PARA HOY · ${uiState.selectedDay.uppercase()}",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TintaComic.copy(alpha = 0.7f)
    )
    Text(
        text = "Elige la alternativa que más se te antoje.",
        fontSize = 11.sp,
        color = TintaComic.copy(alpha = 0.6f)
    )
    Spacer(modifier = Modifier.height(10.dp))

    uiState.mealOptions.forEach { group ->
        MealSectionHeader(mealType = group.mealType)
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(group.options, key = { it.recipe.id }) { breakdown ->
                val currentRecipe = uiState.recipes
                    .find { it.id == breakdown.recipe.id }
                    ?: breakdown.recipe

                RecommendationCard(
                    breakdown = breakdown,
                    isFavorite = currentRecipe.isFavorite,
                    onToggleFavorite = { onToggleFavorite(currentRecipe.id) },
                    onOpenRecipe = { onOpenRecipe(currentRecipe.id) },
                    modifier = Modifier.width(292.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun WeeklyPlanSection(
    plans: List<DayPlan>,
    onOpenRecipe: (Long) -> Unit
) {
    Text(
        text = "PLANEACIÓN SEMANAL",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TintaComic.copy(alpha = 0.7f)
    )
    Text(
        text = "Toca cualquier comida para ver la receta completa.",
        fontSize = 11.sp,
        color = TintaComic.copy(alpha = 0.6f)
    )
    Spacer(modifier = Modifier.height(10.dp))

    plans.forEach { day ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .border(2.dp, TintaComic, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BlancoPuro)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = day.dayOfWeek,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TintaComic
                    )
                    Text(
                        text = "$${day.estimatedCost.toInt()} estimado",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeFresco
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (day.options.isEmpty()) {
                    Text(
                        text = "Sin opciones para este día.",
                        fontSize = 11.sp,
                        color = TintaComic.copy(alpha = 0.6f)
                    )
                } else {
                    day.options.forEach { group ->
                        val best = group.options.firstOrNull() ?: return@forEach
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenRecipe(best.recipe.id) }
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = mealEmoji(group.mealType), fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = group.mealType.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TintaComic.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = best.recipe.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TintaComic,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "$${best.totalCost.toInt()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (best.fitsBudget) VerdeFresco else NaranjaCoral
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Ver receta",
                                tint = NaranjaCoral,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealSectionHeader(mealType: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .border(1.5.dp, TintaComic, RoundedCornerShape(20.dp))
                .background(mealColor(mealType))
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "${mealEmoji(mealType)} ${mealType.uppercase()}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = if (mealType == "Desayuno") TintaComic else BlancoPuro
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(TintaComic.copy(alpha = 0.15f))
        )
    }
}

@Composable
private fun RecommendationCard(
    breakdown: RecipeCostBreakdown,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenRecipe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recipe = breakdown.recipe
    Card(
        modifier = modifier
            .border(2.dp, TintaComic, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BlancoPuro)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TintaComic
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = recipe.description,
                        fontSize = 11.sp,
                        color = TintaComic.copy(alpha = 0.7f),
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(38.dp)
                        .border(2.dp, TintaComic, CircleShape)
                        .clip(CircleShape)
                        .background(if (isFavorite) NaranjaCoral else BlancoPuro)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = if (isFavorite) BlancoPuro else TintaComic,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgePill(text = "$${recipe.estimatedPrice.toInt()} estimado", color = BlancoPuro)
                BadgePill(text = "${recipe.prepTimeMinutes} min", color = BlancoPuro)
                BadgePill(text = recipe.difficulty, color = AmarilloMostaza)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Desglose de costos contra la despensa del usuario
            CostRow(
                label = "Ya tienes (${breakdown.owned.size})",
                value = "$${breakdown.ownedCost.toInt()}",
                color = VerdeFresco
            )
            CostRow(
                label = "Te falta (${breakdown.missing.size})",
                value = "$${breakdown.missingCost.toInt()}",
                color = NaranjaCoral
            )
            HorizontalDivider(color = TintaComic.copy(alpha = 0.12f))
            CostRow(
                label = "Costo total",
                value = "$${breakdown.totalCost.toInt()}",
                color = TintaComic,
                bold = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, TintaComic, RoundedCornerShape(8.dp))
                    .background(
                        if (breakdown.fitsBudget) VerdeFresco.copy(alpha = 0.18f)
                        else NaranjaCoral.copy(alpha = 0.15f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (breakdown.fitsBudget) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (breakdown.fitsBudget) VerdeFresco else NaranjaCoral,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (breakdown.fitsBudget) {
                            "Dentro de tu presupuesto de $${breakdown.budget.toInt()}"
                        } else {
                            "Te pasas por $${(-breakdown.remainingBudget).toInt()} de tu presupuesto"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (breakdown.fitsBudget) VerdeFresco else NaranjaCoral
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = onOpenRecipe,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Ver receta",
                        color = NaranjaCoral,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NaranjaCoral,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CostRow(
    label: String,
    value: String,
    color: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = TintaComic.copy(alpha = 0.7f),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BadgePill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .border(1.5.dp, TintaComic, RoundedCornerShape(20.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (color == BlancoPuro || color == AmarilloMostaza) TintaComic else BlancoPuro
        )
    }
}

private fun mealEmoji(mealType: String): String = when (mealType) {
    "Desayuno" -> "🍳"
    "Comida" -> "🍲"
    "Cena" -> "🌙"
    else -> ""
}

private fun mealColor(mealType: String): Color = when (mealType) {
    "Desayuno" -> AmarilloMostaza
    "Comida" -> NaranjaCoral
    "Cena" -> VerdeFresco
    else -> TintaComic
}
