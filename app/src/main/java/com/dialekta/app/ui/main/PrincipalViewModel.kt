package com.dialekta.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dialekta.app.data.repository.ModuloRepository
import com.dialekta.app.data.repository.ModuloRepositoryImpl
import com.dialekta.app.model.Modulo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel para gestionar el estado de la pantalla principal con desacoplamiento para pruebas unitarias. */
class PrincipalViewModel(
    private val repository: ModuloRepository = ModuloRepositoryImpl()
) : ViewModel() {

    private val _modulos = MutableStateFlow<List<Modulo>>(emptyList())
    val modulos: StateFlow<List<Modulo>> = _modulos.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()
    private var carga: kotlinx.coroutines.Job? = null

    init {
        cargarModulos()
    }

    /** Carga los módulos sincronizando caché local y servidor. */
    fun cargarModulos() {
        if (carga?.isActive == true) return
        carga = viewModelScope.launch {
            _cargando.value = true
            try {
                _modulos.value = repository.getModulos()
            } finally { _cargando.value = false }
        }
    }

    class Factory(private val repository: ModuloRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrincipalViewModel(repository) as T
        }
    }
}
