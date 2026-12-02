package com.example.chefsito

import com.example.chefsito.data.domain.RecipeCostBreakdown
import com.example.chefsito.data.domain.RecipeCosting
import com.example.chefsito.data.local.RecipeSeed
import com.example.chefsito.data.local.entity.IngredientEntity
import com.example.chefsito.data.local.entity.RecipeEntity
import com.example.chefsito.data.repository.IngredientRepository
import com.example.chefsito.data.repository.RecipeRepository
import com.example.chefsito.domain.usecase.GenerateRecipePlanUseCase
import com.example.chefsito.utils.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias de la lógica principal de Chefsito:
 * - Motor determinista de costos (RecipeCosting)
 * - Catálogo base mexicano (RecipeSeed)
 * - Generación de planes Día / Semana (GenerateRecipePlanUseCase)
 * - Hash de contraseñas local (PasswordHasher)
 */
class ChefsitoDomainTest {

    @Test
    fun recipeSeed_contains24CompleteMexicanRecipesAcrossMealsAndDays() {
        val recipes = RecipeSeed.recipes
        assertEquals(24, recipes.size)

        val desayunos = recipes.count { it.mealType == "Desayuno" }
        val comidas = recipes.count { it.mealType == "Comida" }
        val cenas = recipes.count { it.mealType == "Cena" }

        assertEquals(8, desayunos)
        assertEquals(8, comidas)
        assertEquals(8, cenas)

        recipes.forEach { recipe ->
            assertTrue("Título vacío", recipe.title.isNotBlank())
            assertTrue("Descripción vacía en ${recipe.title}", recipe.description.isNotBlank())
            assertTrue("Sin ingredientes en ${recipe.title}", RecipeCosting.parseIngredients(recipe).isNotEmpty())
            assertTrue("Sin pasos en ${recipe.title}", RecipeCosting.parseSteps(recipe).size >= 4)
            assertTrue("Precio estimado inválido en ${recipe.title}", recipe.estimatedPrice > 0.0)
        }
    }

    @Test
    fun recipeCosting_calculatesOwnedVsMissingCostsWithAccentTolerance() {
        val recipe = RecipeEntity(
            id = 1L,
            title = "Sincronizadas de prueba",
            estimatedPrice = 30.0,
            prepTimeMinutes = 15,
            mealType = "Cena",
            dayOfWeek = "Lunes",
            ingredients = "4 piezas de tortilla de harina|8.0\n2 rebanadas de jamón|10.0\n100 g de quesillo|15.0",
            steps = "1. Calienta las tortillas.\n2. Rellena con jamón y quesillo."
        )

        val pantry = listOf(
            IngredientEntity(id = 1, userId = 1, name = "Jamon", category = "Proteínas", userCost = 12.0),
            IngredientEntity(id = 2, userId = 1, name = "Tortilla de harina", category = "Abarrotes", userCost = 7.0)
        )

        val breakdown = RecipeCosting.breakdown(recipe, pantry, budget = 50.0)

        assertEquals(2, breakdown.owned.size)
        assertEquals(1, breakdown.missing.size)
        assertEquals(19.0, breakdown.ownedCost, 0.01)
        assertEquals(15.0, breakdown.missingCost, 0.01)
        assertEquals(34.0, breakdown.totalCost, 0.01)
        assertTrue(breakdown.fitsBudget)
        assertEquals(16.0, breakdown.remainingBudget, 0.01)
    }

    @Test
    fun recipeCosting_detectsWhenRecipeExceedsBudget() {
        val recipe = RecipeSeed.recipes.first()
        val breakdown = RecipeCosting.breakdown(recipe, emptyList(), budget = 10.0)

        assertFalse(breakdown.fitsBudget)
        assertTrue(breakdown.remainingBudget < 0.0)
    }

    @Test
    fun generateRecipePlanUseCase_generatesDailyAndWeeklyPlansCleanly() = runBlocking {
        val fakeRecipeRepo = FakeRecipeRepository(RecipeSeed.recipes)
        val fakePantryRepo = FakeIngredientRepository(
            listOf(
                IngredientEntity(id = 1, userId = 1, name = "Huevo", category = "Proteínas", userCost = 8.0),
                IngredientEntity(id = 2, userId = 1, name = "Tortilla de maíz", category = "Abarrotes", userCost = 6.0),
                IngredientEntity(id = 3, userId = 1, name = "Frijol", category = "Abarrotes", userCost = 7.0)
            )
        )

        val useCase = GenerateRecipePlanUseCase(fakeRecipeRepo, fakePantryRepo)

        // 1. Presupuesto inválido
        val invalidResult = useCase.execute(budget = 0.0, planType = "Día", dayOfWeek = "Lunes")
        assertTrue(invalidResult.isFailure)

        // 2. Plan Diario
        val dailyResult = useCase.execute(budget = 150.0, planType = "Día", dayOfWeek = "Lunes")
        assertTrue(dailyResult.isSuccess)
        val dailyPlan = dailyResult.getOrThrow()
        assertEquals("Día", dailyPlan.planType)
        assertEquals(3, dailyPlan.mealOptions.size) // Desayuno, Comida, Cena
        assertFalse(
            "El mensaje no debe contener variables sin interpolar",
            dailyPlan.message.contains("\$totalOptions") || dailyPlan.message.contains("\${")
        )

        // 3. Plan Semanal
        val weeklyResult = useCase.execute(budget = 700.0, planType = "Semana")
        assertTrue(weeklyResult.isSuccess)
        val weeklyPlan = weeklyResult.getOrThrow()
        assertEquals("Semana", weeklyPlan.planType)
        assertEquals(7, weeklyPlan.weeklyPlans.size)
        assertFalse(
            "El mensaje semanal no debe contener variables sin interpolar",
            weeklyPlan.message.contains("\$daysWithOptions")
        )
    }

    @Test
    fun passwordHasher_producesDeterministicSha256Hex() {
        val hash1 = PasswordHasher.sha256("Chefsito123")
        val hash2 = PasswordHasher.sha256("Chefsito123")
        val hashOther = PasswordHasher.sha256("OtraClave123")

        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(hash1, hashOther)
    }

    private class FakeIngredientRepository(
        items: List<IngredientEntity>
    ) : IngredientRepository {
        private val flow = MutableStateFlow(items)
        override fun getAllIngredients(): Flow<List<IngredientEntity>> = flow
        override fun getPantryIngredients(): Flow<List<IngredientEntity>> = flow
        override suspend fun getIngredientById(id: Long): IngredientEntity? = flow.value.find { it.id == id }
        override suspend fun insertIngredient(ingredient: IngredientEntity) {}
        override suspend fun updateIngredient(ingredient: IngredientEntity) {}
        override suspend fun deleteIngredient(ingredient: IngredientEntity) {}
        override suspend fun togglePantryStatus(ingredient: IngredientEntity) {}
    }

    private class FakeRecipeRepository(
        seed: List<RecipeEntity>
    ) : RecipeRepository {
        private val catalog = seed.mapIndexed { idx, r -> r.copy(id = idx + 1L) }
        private val flow = MutableStateFlow(catalog)

        override fun getAllRecipes(): Flow<List<RecipeEntity>> = flow
        override fun getFavoriteRecipes(): Flow<List<RecipeEntity>> = MutableStateFlow(emptyList())
        override suspend fun getRecipeById(id: Long): RecipeEntity? = catalog.find { it.id == id }
        override suspend fun getRecipeCount(): Int = catalog.size
        override suspend fun insertRecipe(recipe: RecipeEntity) {}
        override suspend fun updateRecipe(recipe: RecipeEntity) {}
        override suspend fun deleteRecipe(recipe: RecipeEntity) {}
        override suspend fun toggleFavoriteForCurrentUser(recipeId: Long) {}
        override suspend fun syncWithCloudCatalog(fetchNewExternal: Boolean): Result<Int> = Result.success(catalog.size)
        override suspend fun createDynamicRecipe(
            title: String,
            description: String,
            mealType: String,
            dayOfWeek: String,
            prepTimeMinutes: Int,
            difficulty: String,
            rawIngredientsText: String,
            rawStepsText: String
        ): Result<RecipeEntity> = Result.success(catalog.first())

        override suspend fun recommendRecipes(
            pantry: List<IngredientEntity>,
            budget: Double,
            dayOfWeek: String?
        ): List<RecipeCostBreakdown> = recommendRecipeOptions(pantry, budget, dayOfWeek, 1)

        override suspend fun recommendRecipeOptions(
            pantry: List<IngredientEntity>,
            budget: Double,
            dayOfWeek: String?,
            maxPerMeal: Int
        ): List<RecipeCostBreakdown> {
            val breakdowns = catalog.map { RecipeCosting.breakdown(it, pantry, budget) }
            return listOf("Desayuno", "Comida", "Cena").flatMap { meal ->
                breakdowns
                    .filter { it.recipe.mealType == meal }
                    .sortedByDescending { it.matchCount }
                    .take(maxPerMeal)
            }
        }

        override suspend fun seedIfEmpty() {}
    }
}
