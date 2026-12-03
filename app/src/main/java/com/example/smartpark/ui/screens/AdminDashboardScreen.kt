
package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.entity.VehicleEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

private val AdminGreen = Color(0xFF176B45)
private val AdminBackground = Color(0xFFF7FAF8)

@Composable
fun AdminDashboardScreen(
    repository: VehicleRepository,
    onBack: () -> Unit,
    onConfigure: () -> Unit,
    onManageVehicles: () -> Unit
) {
    var totalInside by remember { mutableIntStateOf(0) }
    var commonSpaces by remember { mutableIntStateOf(0) }
    var pcdSpaces by remember { mutableIntStateOf(0) }
    var elderlySpaces by remember { mutableIntStateOf(0) }
    var directorateSpaces by remember { mutableIntStateOf(0) }
    var totalCapacity by remember { mutableIntStateOf(0) }
    var availableSpaces by remember { mutableIntStateOf(0) }
    var occupancyPercentage by remember { mutableIntStateOf(0) }

    var vehicles by remember {
        mutableStateOf<List<VehicleEntity>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    suspend fun loadDashboard() {
        loading = true
        errorMessage = ""

        try {
            val records = repository.getAllAccessRecords()
            val openRecords = records.filter {
                it.exitDateTime == null
            }

            totalInside = openRecords.size
            commonSpaces = openRecords.count {
                it.parkingType == "Comum"
            }
            pcdSpaces = openRecords.count {
                it.parkingType == "PCD"
            }
            elderlySpaces = openRecords.count {
                it.parkingType == "Idoso"
            }
            directorateSpaces = openRecords.count {
                it.parkingType == "Diretoria"
            }

            val configuration = repository.getParkingConfiguration()

            if (configuration != null) {
                totalCapacity = configuration.totalCapacity

                availableSpaces = (
                        totalCapacity - totalInside
                        ).coerceAtLeast(0)

                occupancyPercentage = if (totalCapacity > 0) {
                    (totalInside * 100) / totalCapacity
                } else {
                    0
                }
            } else {
                totalCapacity = 0
                availableSpaces = 0
                occupancyPercentage = 0
            }

            vehicles = repository.getAllVehicles()

        } catch (exception: Exception) {
            errorMessage = exception.message
                ?: "Não foi possível carregar os dados."
        }

        loading = false
    }

    LaunchedEffect(Unit) {
        loadDashboard()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackground)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminGreen)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                "SmartPark",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Área do Administrador",
                color = Color.White,
                fontSize = 16.sp
            )
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Painel do Administrador",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text("Veículos atualmente no estacionamento")

                Text(
                    if (loading) "..." else totalInside.toString(),
                    color = AdminGreen,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            "Ocupação por categoria",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text("Capacidade total: $totalCapacity")
                Text("Vagas disponíveis: $availableSpaces")
                Text("Ocupação: $occupancyPercentage%")
            }
        }

        OccupancyRow("Comum", commonSpaces)
        OccupancyRow("PCD", pcdSpaces)
        OccupancyRow("Idoso", elderlySpaces)
        OccupancyRow("Diretoria", directorateSpaces)

        Button(
            onClick = {
                scope.launch {
                    loadDashboard()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = AdminGreen,
                contentColor = Color.White
            )
        ) {
            Text("Atualizar ocupação")
        }

        Button(
            onClick = onConfigure,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = AdminGreen,
                contentColor = Color.White
            )
        ) {
            Text("Configurar estacionamento")
        }

        Button(
            onClick = onManageVehicles,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = AdminGreen,
                contentColor = Color.White
            )
        ) {
            Text("Gerenciar todos os veículos")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Autorizações de vagas exclusivas",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Selecione as permissões correspondentes a cada veículo."
        )

        if (vehicles.isEmpty() && !loading) {
            Text("Nenhum veículo cadastrado.")
        }

        vehicles.forEach { vehicle ->
            VehiclePermissionCard(
                vehicle = vehicle,
                repository = repository,
                onSaved = {
                    scope.launch {
                        loadDashboard()
                    }
                }
            )
        }

        if (errorMessage.isNotBlank()) {
            Text(
                errorMessage,
                color = Color.Red
            )
        }

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.OutlinedButtonDefaults.outlinedButtonColors(
                    contentColor = AdminGreen
                )
            ) {
                Text("Voltar")
            }
        }
    }
}

@Composable
private fun VehiclePermissionCard(
    vehicle: VehicleEntity,
    repository: VehicleRepository,
    onSaved: () -> Unit
) {
    var pcd by remember(vehicle.id) {
        mutableStateOf(vehicle.usesPcdSpace)
    }

    var elderly by remember(vehicle.id) {
        mutableStateOf(vehicle.usesElderlySpace)
    }

    var directorate by remember(vehicle.id) {
        mutableStateOf(vehicle.usesDirectorateSpace)
    }

    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "${vehicle.plate} - ${vehicle.model}",
                fontWeight = FontWeight.Bold
            )

            Text("Responsável: ${vehicle.ownerName}")

            PermissionOption(
                label = "Vaga PCD",
                checked = pcd,
                onCheckedChange = { pcd = it }
            )

            PermissionOption(
                label = "Vaga para idoso",
                checked = elderly,
                onCheckedChange = { elderly = it }
            )

            PermissionOption(
                label = "Vaga da Diretoria",
                checked = directorate,
                onCheckedChange = { directorate = it }
            )

            Button(
                onClick = {
                    scope.launch {
                        saving = true
                        message = ""

                        val result =
                            repository.updateExclusivePermissions(
                                vehicle = vehicle,
                                pcd = pcd,
                                elderly = elderly,
                                directorate = directorate
                            )

                        message = result.fold(
                            onSuccess = {
                                "Autorizações atualizadas."
                            },
                            onFailure = {
                                it.message
                                    ?: "Erro ao salvar autorizações."
                            }
                        )

                        saving = false

                        if (result.isSuccess) {
                            onSaved()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = AdminGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    if (saving) {
                        "Salvando..."
                    } else {
                        "Salvar autorizações"
                    }
                )
            }

            if (message.isNotBlank()) {
                Text(message)
            }
        }
    }
}

@Composable
private fun PermissionOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        Text(
            text = label,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun OccupancyRow(
    category: String,
    quantity: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(category)

            Text(
                quantity.toString(),
                fontWeight = FontWeight.Bold,
                color = AdminGreen
            )
        }
    }
}
