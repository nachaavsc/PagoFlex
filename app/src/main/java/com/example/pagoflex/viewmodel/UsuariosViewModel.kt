package com.example.pagoflex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pagoflex.data.local.RolUsuario
import com.example.pagoflex.data.local.UsuarioEntity
import com.example.pagoflex.data.repository.PagoFlexRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UsuarioConRol(
    val usuario: UsuarioEntity,
    val etiquetaRol: String
)

/** Pantalla de supervisión del ejecutivo: lista todos los usuarios con su rol. */
@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosViewModel(private val repository: PagoFlexRepository) : ViewModel() {

    init {
        viewModelScope.launch { repository.sincronizar() }
    }

    val usuarios: StateFlow<List<UsuarioConRol>> = repository.usuarioActual
        .flatMapLatest { actual ->
            if (actual?.rol != RolUsuario.EJECUTIVO) {
                flowOf(emptyList())
            } else {
                repository.usuarios().map { lista ->
                    lista.map { UsuarioConRol(it, RolUsuario.etiqueta(it.rol)) }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conteoPorRol: StateFlow<Map<String, Int>> = usuarios
        .map { lista -> lista.groupingBy { it.usuario.rol }.eachCount() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}
