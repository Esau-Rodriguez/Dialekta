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

/**
 * ViewModel para la pantalla de información de una Unidad (Módulo).
 * Carga el módulo y sus temas (lecciones/nodos) desde la base de datos local
 * a través del Repositorio.
 */
class InformacionModuloViewModel(
    private val moduloId: Int,
    private val repository: ModuloRepository = ModuloRepositoryImpl()
) : ViewModel() {

    private val _modulo = MutableStateFlow<Modulo?>(null)
    val modulo: StateFlow<Modulo?> = _modulo.asStateFlow()

    init {
        cargarModulo()
    }

    /** Carga el módulo y sus temas desde la base de datos (con respaldo de ejemplo). */
    fun cargarModulo() {
        viewModelScope.launch {
            _modulo.value = repository.getModuloPorId(moduloId)
        }
    }

    class Factory(
        private val moduloId: Int,
        private val repository: ModuloRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return InformacionModuloViewModel(moduloId, repository) as T
        }
    }
}
