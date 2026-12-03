
package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.entity.VehicleEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

private val ParkGreen = Color(0xFF176B45)
private val ParkBackground = Color(0xFFF7FAF8)

@Composable
fun MyVehiclesScreen(
    repository: VehicleRepository,
    onBack: () -> Unit,
    onRegisterVehicle: () -> Unit,
    isAdmin: Boolean = false
) {
    var ownerName by remember { mutableStateOf("") }
    var loadedOwner by remember { mutableStateOf("") }

    var vehicles by remember {
        mutableStateOf<List<VehicleEntity>>(emptyList())
    }

    var message by remember { mutableStateOf("") }

    var selectedVehicle by remember {
        mutableStateOf<VehicleEntity?>(null)
    }

    var editModel by remember { mutableStateOf("") }
    var editColor by remember { mutableStateOf("") }
    var editType by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    // Carrega os veículos conforme o perfil selecionado.
    suspend fun loadVehicles(name: String = "") {
        vehicles = if (isAdmin) {
            repository.getAllVehicles()
        } else {
            repository.getVehiclesByOwner(name.trim())
        }

        loadedOwner = name.trim()
    }

    // Ao abrir a tela do administrador, carrega todos os veículos.
    LaunchedEffect(isAdmin) {
        if (isAdmin) {
            loadVehicles()

            message = if (vehicles.isEmpty()) {
                "Nenhum veículo cadastrado."
            } else {
                ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParkBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isAdmin) {
                "Gerenciar Veículos"
            } else {
                "Meus Veículos"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = ParkGreen
        )

        // O servidor informa seu nome.
        // O administrador visualiza todos os veículos.
        if (!isAdmin) {
            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text("Nome do servidor") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Button(
            onClick = {
                if (!isAdmin && ownerName.isBlank()) {
                    message = "Informe o nome do servidor."
                } else {
                    scope.launch {
                        loadVehicles(ownerName)

                        message = if (vehicles.isEmpty()) {
                            "Nenhum veículo encontrado."
                        } else {
                            ""
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ParkGreen
            )
        ) {
            Text(
                if (isAdmin) {
                    "Consultar todos os veículos"
                } else {
                    "Consultar veículos"
                }
            )
        }

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = ParkGreen
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                vehicles,
                key = { it.id }
            ) { vehicle ->

                VehicleCard(
                    vehicle = vehicle,

                    onEdit = {
                        selectedVehicle = vehicle
                        editModel = vehicle.model
                        editColor = vehicle.color
                        editType = vehicle.type
                    },

                    onChangeStatus = { active ->
                        scope.launch {
                            repository.changeVehicleStatus(
                                vehicle,
                                active
                            ).onSuccess {

                                loadVehicles(loadedOwner)

                                message = if (active) {
                                    "Veículo reativado."
                                } else {
                                    "Veículo desativado."
                                }

                            }.onFailure {
                                message = it.message
                                    ?: "Não foi possível alterar a situação."
                            }
                        }
                    }
                )
            }
        }

        Button(
            onClick = onRegisterVehicle,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ParkGreen
            )
        ) {
            Text("+ Cadastrar Veículo")
        }

        TextButton(
            onClick = onBack
        ) {
            Text(
                "Voltar",
                color = ParkGreen
            )
        }
    }

    // Janela para editar os dados do veículo.
    selectedVehicle?.let { vehicle ->

        AlertDialog(
            onDismissRequest = {
                selectedVehicle = null
            },

            title = {
                Text("Editar veículo")
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Placa: ${vehicle.plate}")

                    OutlinedTextField(
                        value = editModel,
                        onValueChange = { editModel = it },
                        label = { Text("Modelo") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editColor,
                        onValueChange = { editColor = it },
                        label = { Text("Cor") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editType,
                        onValueChange = { editType = it },
                        label = { Text("Tipo") },
                        singleLine = true
                    )
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            repository.updateVehicle(
                                vehicle.copy(
                                    model = editModel.trim(),
                                    color = editColor.trim(),
                                    type = editType.trim()
                                )
                            ).onSuccess {

                                loadVehicles(loadedOwner)

                                message = "Cadastro atualizado."
                                selectedVehicle = null

                            }.onFailure {
                                message = it.message
                                    ?: "Não foi possível atualizar."
                            }
                        }
                    }
                ) {
                    Text("Salvar")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        selectedVehicle = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun VehicleCard(
    vehicle: VehicleEntity,
    onEdit: () -> Unit,
    onChangeStatus: (Boolean) -> Unit
) {
    val expired = remember(
        vehicle.endDate,
        vehicle.isTemporary
    ) {
        if (
            vehicle.isTemporary &&
            !vehicle.endDate.isNullOrBlank()
        ) {
            runCatching {
                LocalDate.parse(vehicle.endDate)
                    .isBefore(LocalDate.now())
            }.getOrDefault(false)
        } else {
            false
        }
    }

    val status = when {
        !vehicle.isActive -> "Desativado"
        expired -> "Vencido/Irregular"
        else -> "Ativo"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = vehicle.plate,
                style = MaterialTheme.typography.titleLarge,
                color = ParkGreen
            )

            Text(
                "${vehicle.model} • ${vehicle.color} • ${vehicle.type}"
            )

            Text("Responsável: ${vehicle.ownerName}")

            if (vehicle.isTemporary) {
                Text(
                    "Temporário • Até ${vehicle.endDate ?: "não informado"}"
                )
            }

            Text(
                text = "Situação: $status",
                color = when (status) {
                    "Ativo" -> ParkGreen
                    "Desativado" -> Color.Gray
                    else -> Color(0xFFB26A00)
                }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = onEdit
                ) {
                    Text("Editar")
                }

                if (vehicle.isActive) {
                    TextButton(
                        onClick = {
                            onChangeStatus(false)
                        }
                    ) {
                        Text("Desativar")
                    }
                } else {
                    TextButton(
                        onClick = {
                            onChangeStatus(true)
                        }
                    ) {
                        Text("Reativar")
                    }
                }
            }
        }
    }
}
