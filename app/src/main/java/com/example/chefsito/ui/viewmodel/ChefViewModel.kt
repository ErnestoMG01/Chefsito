package com.example.chefsito.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chefsito.data.local.ChefsitoDatabase
import com.example.chefsito.data.local.entity.IngredientEntity
import com.example.chefsito.data.remote.ChefsitoCloudApiService
import com.example.chefsito.domain.usecase.DeleteIngredientUseCase
import com.example.chefsito.domain.usecase.DeleteProfileImageUseCase
import com.example.chefsito.domain.usecase.GetAllIngredientsUseCase
import com.example.chefsito.domain.usecase.GetBudgetUseCase
import com.example.chefsito.domain.usecase.GetPantryIngredientsUseCase
import com.example.chefsito.domain.usecase.SaveIngredientUseCase
import com.example.chefsito.domain.usecase.TogglePantryStatusUseCase
import com.example.chefsito.domain.usecase.UpdateBudgetUseCase
import com.example.chefsito.domain.usecase.UpdateProfileDataUseCase
import com.example.chefsito.domain.usecase.UpdateProfileImageUseCase
import com.example.chefsito.utils.PasswordHasher
import com.example.chefsito.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChefViewModel(
    application: Application,
    private val getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val getPantryIngredientsUseCase: GetPantryIngredientsUseCase,
    private val saveIngredientUseCase: SaveIngredientUseCase,
    private val deleteIngredientUseCase: DeleteIngredientUseCase,
    private val togglePantryStatusUseCase: TogglePantryStatusUseCase,
    private val getBudgetUseCase: GetBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val updateProfileImageUseCase: UpdateProfileImageUseCase,
    private val deleteProfileImageUseCase: DeleteProfileImageUseCase,
    private val updateProfileDataUseCase: UpdateProfileDataUseCase
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = ChefsitoDatabase.getDatabase(application)
    private val ingredientDao = database.ingredientDao()
    private val userDao = database.userDao()

    /**
     * Despensa reactiva aislada por el usuario con sesión activa (vía Use Case + Repository).
     */
    val pantryIngredients: StateFlow<List<IngredientEntity>> =
        getPantryIngredientsUseCase()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _userBudget = MutableStateFlow(150.0)
    val userBudget: StateFlow<Double> = _userBudget.asStateFlow()

    private val _profileImagePath = MutableStateFlow<String?>(null)
    val profileImagePath: StateFlow<String?> = _profileImagePath.asStateFlow()

    private val _profileName = MutableStateFlow("")
    val profileName: StateFlow<String> = _profileName.asStateFlow()

    private val _profileEmail = MutableStateFlow("")
    val profileEmail: StateFlow<String> = _profileEmail.asStateFlow()

    private val _profilePhone = MutableStateFlow("")
    val profilePhone: StateFlow<String> = _profilePhone.asStateFlow()

    private val _awsApiBaseUrl = MutableStateFlow(SessionManager.getApiBaseUrl(application))
    val awsApiBaseUrl: StateFlow<String> = _awsApiBaseUrl.asStateFlow()

    init {
        viewModelScope.launch {
            SessionManager.activeUserIdFlow.collect { userId ->
                reloadUserPreferences(userId)
                syncPantryFromCloudIfAuthenticated(userId)
            }
        }
    }

    private fun reloadUserPreferences(userId: Long) {
        viewModelScope.launch {
            _userBudget.value = getBudgetUseCase()
            val prefs = appContext.getSharedPreferences("chefsito_prefs_$userId", Context.MODE_PRIVATE)
            _profileImagePath.value = prefs.getString("profile_image_path", null)
                ?: SessionManager.getProfileImagePath(appContext)
            _profileName.value = prefs.getString("profile_name", "")
                ?.ifBlank { SessionManager.getUserName(appContext).orEmpty() }
                .orEmpty()
            _profileEmail.value = prefs.getString("profile_email", "")
                ?.ifBlank { SessionManager.getUserEmail(appContext).orEmpty() }
                .orEmpty()
            _profilePhone.value = prefs.getString("profile_phone", "").orEmpty()
            _awsApiBaseUrl.value = SessionManager.getApiBaseUrl(appContext)
        }
    }

    fun syncPantryFromCloudIfAuthenticated(userId: Long = SessionManager.activeUserIdFlow.value) {
        if (!SessionManager.hasCloudJwt(appContext)) return
        val token = SessionManager.getSessionToken(appContext) ?: return
        val baseUrl = SessionManager.getApiBaseUrl(appContext)

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val remoteItems = ChefsitoCloudApiService.fetchUserPantry(baseUrl, token, userId)
                for (remote in remoteItems) {
                    val existing = ingredientDao.getIngredientByUserAndName(userId, remote.name)
                    if (existing == null) {
                        ingredientDao.insertIngredient(remote.copy(id = 0L, userId = userId))
                    } else {
                        ingredientDao.updateIngredient(
                            existing.copy(
                                category = remote.category,
                                userCost = remote.userCost,
                                isInPantry = remote.isInPantry
                            )
                        )
                    }
                }
            }
        }
    }

    fun updateBudget(newBudget: Double) {
        _userBudget.value = newBudget
        viewModelScope.launch {
            updateBudgetUseCase(newBudget)
        }
    }

    fun updateAwsApiBaseUrl(newUrl: String) {
        SessionManager.saveApiBaseUrl(appContext, newUrl)
        _awsApiBaseUrl.value = SessionManager.getApiBaseUrl(appContext)
        syncPantryFromCloudIfAuthenticated()
    }

    fun updateProfileImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            val path = updateProfileImageUseCase(uri)
            path?.let { _profileImagePath.value = it }
        }
    }

    fun deleteProfileImage(context: Context) {
        viewModelScope.launch {
            val success = deleteProfileImageUseCase()
            if (success) {
                _profileImagePath.value = null
            }
        }
    }

    fun updateProfileData(name: String, email: String, phone: String) {
        _profileName.value = name.trim()
        _profileEmail.value = email.trim()
        _profilePhone.value = phone.trim()
        viewModelScope.launch {
            updateProfileDataUseCase(name, email, phone)
        }
    }

    /**
     * Cambia la contraseña del usuario activo.
     *
     * 1. Si hay sesión en la nube (JWT), valida y actualiza contra
     *    `POST /api/v1/auth/change-password` (Bcrypt en el backend).
     * 2. Si el backend no está disponible, valida contra el hash local de Room
     *    para conservar el modo offline-first.
     * 3. Mantiene sincronizado el hash local tras un cambio exitoso en la nube.
     */
    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        viewModelScope.launch {
            val email = SessionManager.getUserEmail(appContext).orEmpty().trim()
            if (email.isBlank()) {
                onResult(false, "No hay una sesión activa.")
                return@launch
            }

            val token = SessionManager.getSessionToken(appContext)
            var cloudUnavailable: String? = null
            if (SessionManager.hasCloudJwt(appContext) && !token.isNullOrBlank()) {
                try {
                    ChefsitoCloudApiService.changePassword(
                        baseUrl = SessionManager.getApiBaseUrl(appContext),
                        jwtToken = token,
                        currentPassword = currentPassword,
                        newPassword = newPassword
                    )
                    userDao.updatePasswordHash(email, PasswordHasher.sha256(newPassword))
                    onResult(true, "Tu contraseña se cambió correctamente.")
                    return@launch
                } catch (e: Exception) {
                    val detail = e.message.orEmpty()
                    if (detail.contains("actual", ignoreCase = true) ||
                        detail.contains("diferente", ignoreCase = true)
                    ) {
                        onResult(false, detail.ifBlank { "La contraseña actual no es correcta." })
                        return@launch
                    }
                    cloudUnavailable = detail
                }
            }

            val localUser = userDao.getUserByEmail(email)
            if (localUser == null) {
                onResult(false, "No se encontró la cuenta local. Inicia sesión de nuevo.")
                return@launch
            }
            if (localUser.passwordHash != PasswordHasher.sha256(currentPassword)) {
                onResult(false, "La contraseña actual no es correcta.")
                return@launch
            }

            userDao.updatePasswordHash(email, PasswordHasher.sha256(newPassword))
            onResult(
                true,
                if (cloudUnavailable.isNullOrBlank()) {
                    "Tu contraseña se cambió correctamente."
                } else {
                    "Contraseña actualizada en el dispositivo. El servidor no respondió: $cloudUnavailable"
                }
            )
        }
    }

    fun saveIngredient(name: String, category: String, userCost: Double, id: Long = 0L) {
        val currentUserId = SessionManager.activeUserIdFlow.value
        viewModelScope.launch {
            saveIngredientUseCase(
                IngredientEntity(
                    id = id,
                    userId = currentUserId,
                    name = name.trim(),
                    category = category,
                    userCost = userCost
                )
            )
        }
    }

    fun removeIngredient(ingredient: IngredientEntity) {
        viewModelScope.launch {
            deleteIngredientUseCase(ingredient)
        }
    }

    fun togglePantryStatus(ingredient: IngredientEntity) {
        viewModelScope.launch {
            togglePantryStatusUseCase(ingredient)
        }
    }
}

class ChefViewModelFactory(
    private val application: Application,
    private val getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val getPantryIngredientsUseCase: GetPantryIngredientsUseCase,
    private val saveIngredientUseCase: SaveIngredientUseCase,
    private val deleteIngredientUseCase: DeleteIngredientUseCase,
    private val togglePantryStatusUseCase: TogglePantryStatusUseCase,
    private val getBudgetUseCase: GetBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val updateProfileImageUseCase: UpdateProfileImageUseCase,
    private val deleteProfileImageUseCase: DeleteProfileImageUseCase,
    private val updateProfileDataUseCase: UpdateProfileDataUseCase
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChefViewModel::class.java)) {
            return ChefViewModel(
                application = application,
                getAllIngredientsUseCase = getAllIngredientsUseCase,
                getPantryIngredientsUseCase = getPantryIngredientsUseCase,
                saveIngredientUseCase = saveIngredientUseCase,
                deleteIngredientUseCase = deleteIngredientUseCase,
                togglePantryStatusUseCase = togglePantryStatusUseCase,
                getBudgetUseCase = getBudgetUseCase,
                updateBudgetUseCase = updateBudgetUseCase,
                updateProfileImageUseCase = updateProfileImageUseCase,
                deleteProfileImageUseCase = deleteProfileImageUseCase,
                updateProfileDataUseCase = updateProfileDataUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
