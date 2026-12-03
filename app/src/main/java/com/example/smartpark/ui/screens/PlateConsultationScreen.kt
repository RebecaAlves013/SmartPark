package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.entity.VehicleEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

private val PlateGreen = Color(0xFF176B45)
private val PlateBackground = Color(0xFFF7FAF8)
private val PlateText = Color(0xFF183B2B)

@Composable
fun PlateConsultationScreen(
    repository: VehicleRepository,
    onBack: () -> Unit
) {
    var plate by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var searched by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PlateBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlateGreen)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text(
                text = "SmartPark",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Área da Portaria",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Consultar placa",
                color = PlateGreen,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Informe a placa para consultar os dados e a situação do veículo.",
                color = PlateText,
                style = MaterialTheme.typography.bodyMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = plate,
                        onValueChange = {
                            plate = it.uppercase()
                            vehicle = null
                            searched = false
                            message = ""
                        },
                        label = { Text("Placa do veículo *") },
                        placeholder = { Text("ABC1D23") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (plate.isBlank()) {
                                message = "Informe uma placa."
                                vehicle = null
                                searched = false
                            } else {
                                isSearching = true
                                message = ""

                                scope.launch {
                                    vehicle = repository.findVehicleByPlate(plate)
                                    searched = true

                                    if (vehicle == null) {
                                        message = "Nenhum veículo encontrado para esta placa."
                                    }

                                    isSearching = false
                                }
                            }
                        },
                        enabled = !isSearching,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PlateGreen
                        )
                    ) {
                        Text(if (isSearching) "Consultando..." else "Consultar placa")
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = if (vehicle == null && searched) {
                                Color(0xFFB3261E)
                            } else {
                                PlateGreen
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (searched && vehicle != null) {
                VehicleConsultationCard(vehicle = vehicle!!)
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar à portaria", color = PlateGreen)
            }
        }
    }
}

@Composable
private fun VehicleConsultationCard(vehicle: VehicleEntity) {
    val expired = remember(vehicle.endDate, vehicle.isTemporary) {
        if (vehicle.isTemporary && !vehicle.endDate.isNullOrBlank()) {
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

    val statusColor = when (status) {
        "Ativo" -> PlateGreen
        "Desativado" -> Color.Gray
        else -> Color(0xFFB26A00)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Dados do veículo",
                color = PlateGreen,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = vehicle.plate,
                color = PlateGreen,
                style = MaterialTheme.typography.headlineSmall
            )
            Text("Responsável: ${vehicle.ownerName}")
            Text("Modelo: ${vehicle.model}")
            Text("Cor: ${vehicle.color}")
            Text("Tipo: ${vehicle.type}")

            if (vehicle.isTemporary) {
                Text("Veículo temporário")
                Text("Categoria: ${vehicle.temporaryType ?: "Não informada"}")
                Text("Início: ${vehicle.startDate ?: "Não informado"}")
                Text("Término: ${vehicle.endDate ?: "Não informado"}")
            }

            Text(
                text = "Situação: $status",
                color = statusColor,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
