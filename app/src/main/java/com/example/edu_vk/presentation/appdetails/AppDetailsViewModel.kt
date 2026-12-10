package com.example.edu_vk.presentation.appdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edu_vk.domain.model.App
import com.example.edu_vk.domain.repository.AppDetailsRepository
import com.example.edu_vk.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repo: AppRepository,
    private val appDetailsRepository: AppDetailsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private val _showcaseApps = MutableStateFlow<List<App>>(emptyList())
    val showcaseApps: StateFlow<List<App>> = _showcaseApps.asStateFlow()

    private val _events = MutableSharedFlow<AppDetailsEvent>()
    val events: SharedFlow<AppDetailsEvent> = _events.asSharedFlow()

    private var currentAppId: String? = null
    private var observeJob: Job? = null
    private var installJob: Job? = null

    fun load(appId: String) {
        if (currentAppId == appId && _state.value is AppDetailsState.Content) return

        currentAppId = appId
        _state.value = AppDetailsState.Loading
        observeJob?.cancel()

        observeAppDetails()

        viewModelScope.launch {
            try {
                val allApps = repo.getAllApps()
                _showcaseApps.value = allApps
                    .filter { it.id != currentAppId }
                    .shuffled()
                    .take(9)

                val networkApp = allApps.find { it.id == appId }

                if (networkApp != null) {
                    appDetailsRepository.syncAppDetails(networkApp)
                } else {
                    if (_state.value is AppDetailsState.Loading) {
                        _state.value = AppDetailsState.Error
                    }
                }
            } catch (e: Exception) {
                //Log.e("AppDetails", "Network error", e)
                if (_state.value is AppDetailsState.Loading) {
                    _state.value = AppDetailsState.Error
                }
            }
        }
    }

    private fun observeAppDetails() {
        observeJob = viewModelScope.launch {
            appDetailsRepository.observeAppDetails(currentAppId!!)
                .catch { _state.value = AppDetailsState.Error }
                .collect { app ->
                    //Log.d("WISHLIST", "Flow emitted: isInWishlist=${app.isInWishlist}")
                    val previousState = _state.value as? AppDetailsState.Content

                    _state.value = AppDetailsState.Content(
                        appDetails = app,
                        descriptionCollapsed = previousState?.descriptionCollapsed ?: true,
                        installState = previousState?.installState ?: InstallState.NotInstalled
                    )
                }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            //Log.d("WISHLIST", "toggleWishlist called, id=$currentAppId")
            currentAppId?.let { appDetailsRepository.toggleWishlist(it) }
            //Log.d("WISHLIST", "After toggle, DB updated")
        }
    }

    fun onInstallClick() {
        val curState = _state.value
        if (curState !is AppDetailsState.Content) return

        if (curState.installState is InstallState.Installing) {
            installJob?.cancel()
            _state.update {
                if (it is AppDetailsState.Content) it.copy(installState = InstallState.NotInstalled) else it
            }
        } else {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        try {
            for (progress in 0..100 step 5) {
                _state.update {
                    if (it is AppDetailsState.Content)
                        it.copy(installState = InstallState.Installing(progress))
                    else it
                }
                delay(150.milliseconds)
            }

            _state.update {
                if (it is AppDetailsState.Content)
                    it.copy(installState = InstallState.Installed)
                else it
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    fun expandDescription() {
        val currentState = _state.value
        if (currentState is AppDetailsState.Content) {
            _state.value = currentState.copy(descriptionCollapsed = false)
        }
    }

}

sealed interface AppDetailsEvent {
    data class ShowSnackbar(val message: String) : AppDetailsEvent
}