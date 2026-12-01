package com.example.chefsito.data.repository

import android.content.Context
import com.example.chefsito.data.local.dao.IngredientDao
import com.example.chefsito.data.local.entity.IngredientEntity
import com.example.chefsito.data.remote.ChefsitoCloudApiService
import com.example.chefsito.utils.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(ExperimentalCoroutinesApi::class)
class IngredientRepositoryImpl(
    private val ingredientDao: IngredientDao,
    private val appContext: Context? = null
) : IngredientRepository {

    /**
     * Filtra automáticamente todos los ingredientes por el usuario activo
     * (`SessionManager.activeUserIdFlow`), garantizando aislamiento multiusuario.
     */
    override fun getAllIngredients(): Flow<List<IngredientEntity>> {
        return SessionManager.activeUserIdFlow.flatMapLatest { userId ->
            ingredientDao.getIngredientsByUser(userId)
        }
    }

    override fun getPantryIngredients(): Flow<List<IngredientEntity>> {
        return SessionManager.activeUserIdFlow.flatMapLatest { userId ->
            ingredientDao.getPantryIngredientsByUser(userId)
        }
    }

    override suspend fun getIngredientById(id: Long): IngredientEntity? {
        return ingredientDao.getIngredientById(id)
    }

    override suspend fun insertIngredient(ingredient: IngredientEntity) {
        val currentUserId = SessionManager.activeUserIdFlow.value
        val scoped = ingredient.copy(userId = currentUserId)
        ingredientDao.insertIngredient(scoped)
        syncUpsertToCloud(scoped)
    }

    override suspend fun updateIngredient(ingredient: IngredientEntity) {
        val currentUserId = SessionManager.activeUserIdFlow.value
        val scoped = ingredient.copy(userId = currentUserId)
        ingredientDao.updateIngredient(scoped)
        syncUpsertToCloud(scoped)
    }

    override suspend fun deleteIngredient(ingredient: IngredientEntity) {
        ingredientDao.deleteIngredient(ingredient)
        val context = appContext ?: return
        if (SessionManager.hasCloudJwt(context)) {
            val token = SessionManager.getSessionToken(context) ?: return
            val baseUrl = SessionManager.getApiBaseUrl(context)
            runCatching {
                ChefsitoCloudApiService.deletePantryItem(baseUrl, token, ingredient.name)
            }
        }
    }

    override suspend fun togglePantryStatus(ingredient: IngredientEntity) {
        val currentUserId = SessionManager.activeUserIdFlow.value
        val updated = ingredient.copy(
            userId = currentUserId,
            isInPantry = !ingredient.isInPantry
        )
        ingredientDao.updateIngredient(updated)
        syncUpsertToCloud(updated)
    }

    private suspend fun syncUpsertToCloud(ingredient: IngredientEntity) {
        val context = appContext ?: return
        if (SessionManager.hasCloudJwt(context)) {
            val token = SessionManager.getSessionToken(context) ?: return
            val baseUrl = SessionManager.getApiBaseUrl(context)
            runCatching {
                ChefsitoCloudApiService.upsertPantryItem(baseUrl, token, ingredient)
            }
        }
    }
}
