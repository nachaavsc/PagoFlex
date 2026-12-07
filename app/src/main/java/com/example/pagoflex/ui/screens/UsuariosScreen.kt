package com.example.pagoflex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagoflex.data.local.RolUsuario
import com.example.pagoflex.ui.components.EstadoVacio
import com.example.pagoflex.ui.components.TarjetaResumen
import com.example.pagoflex.ui.theme.*
import com.example.pagoflex.viewmodel.UsuarioConRol
import com.example.pagoflex.viewmodel.UsuariosViewModel

/** Solo para el ejecutivo: revisa quiénes usan PagoFlex y con qué rol. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel,
    onVolver: () -> Unit
) {
    val usuarios by viewModel.usuarios.collectAsState()
    val conteo by viewModel.conteoPorRol.collectAsState()

    Scaffold(
        containerColor = FondoClaro,
        topBar = {
            TopAppBar(
                title = {
                    Text("Usuarios", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulCorporativo),
                navigationIcon = {
                    TextButton(onClick = onVolver) {
                        Text("Volver", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaResumen("Clientes", (conteo[RolUsuario.CLIENTE] ?: 0).toString(), AzulCorporativo, Modifier.weight(1f))
                    TarjetaResumen("Agentes", (conteo[RolUsuario.AGENTE] ?: 0).toString(), VerdeEsmeralda, Modifier.weight(1f))
                    TarjetaResumen("Ejecutivos", (conteo[RolUsuario.EJECUTIVO] ?: 0).toString(), Ambar, Modifier.weight(1f))
                }
            }

            if (usuarios.isEmpty()) {
                item {
                    EstadoVacio(
                        titulo = "Sin usuarios",
                        mensaje = "Aún no hay usuarios sincronizados con el servidor."
                    )
                }
            }

            items(usuarios, key = { it.usuario.id }) { item ->
                TarjetaUsuario(item)
            }
        }
    }
}

@Composable
private fun TarjetaUsuario(item: UsuarioConRol) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = TarjetaBlanca)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(item.usuario.nombre, color = TextoOscuro, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(item.usuario.correo, color = TextoGris, fontSize = 13.sp)
            Text(item.etiquetaRol, color = AzulCorporativo, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}
