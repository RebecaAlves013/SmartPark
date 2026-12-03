package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.entity.ParkingConfigurationEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

private val ConfigGreen = Color(0xFF176B45)
private val ConfigBackground = Color(0xFFF7FAF8)
private val ConfigText = Color(0xFF183B2B)

@Composable
fun ParkingConfigurationScreen(
    repository: VehicleRepository,
    onBack: () -> Unit
) {
    var totalCapacity by remember { mutableStateOf("") }
    var commonSpaces by remember { mutableStateOf("") }
    var pcdSpaces by remember { mutableStateOf("") }
    var elderlySpaces by remember { mutableStateOf("") }
    var directorateSpaces by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val configuration = repository.getParkingConfiguration()
            if (configuration != null) {
                totalCapacity = configuration.totalCapacity.toString()
                commonSpaces = configuration.commonSpaces.toString()
                pcdSpaces = configuration.pcdSpaces.toString()
                elderlySpaces = configuration.elderlySpaces.toString()
                directorateSpaces = configuration.directorateSpaces.toString()
            }
        } catch (exception: Exception) {
            message = exception.message
                ?: "Não foi possível carregar as configurações."
        }
        loading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ConfigBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ConfigGreen)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Text(
                text = "SmartPark",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Área do Administrador",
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
                text = "Configurar estacionamento",
                color = ConfigGreen,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Defina a capacidade total e a quantidade de vagas de cada categoria.",
                color = ConfigText,
                style = MaterialTheme.typography.bodyMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CapacityField(
                        value = totalCapacity,
                        label = "Capacidade total",
                        onValueChange = { totalCapacity = it }
                    )
                    CapacityField(
                        value = commonSpaces,
                        label = "Vagas comuns",
                        onValueChange = { commonSpaces = it }
                    )
                    CapacityField(
                        value = pcdSpaces,
                        label = "Vagas PCD",
                        onValueChange = { pcdSpaces = it }
                    )
                    CapacityField(
                        value = elderlySpaces,
                        label = "Vagas para idosos",
                        onValueChange = { elderlySpaces = it }
                    )
                    CapacityField(
                        value = directorateSpaces,
                        label = "Vagas da Diretoria",
                        onValueChange = { directorateSpaces = it }
                    )

                    Button(
                        onClick = {
                            val total = totalCapacity.toIntOrNull()
                            val common = commonSpaces.toIntOrNull()
                            val pcd = pcdSpaces.toIntOrNull()
                            val elderly = elderlySpaces.toIntOrNull()
                            val directorate = directorateSpaces.toIntOrNull()

                            if (
                                total == null ||
                                common == null ||
                                pcd == null ||
                                elderly == null ||
                                directorate == null
                            ) {
                                message = "Preencha todos os campos com números inteiros válidos."
                                success = false
                                return@Button
                            }

                            val configuration = ParkingConfigurationEntity(
                                id = 1,
                                totalCapacity = total,
                                commonSpaces = common,
                                pcdSpaces = pcd,
                                elderlySpaces = elderly,
                                directorateSpaces = directorate
                            )

                            scope.launch {
                                saving = true
                                message = ""
                                success = false

                                val result = repository.saveParkingConfiguration(configuration)
                                result.fold(
                                    onSuccess = {
                                        success = true
                                        message = "Configuração salva com sucesso!"
                                    },
                                    onFailure = {
                                        message = it.message
                                            ?: "Não foi possível salvar a configuração."
                                    }
                                )
                                saving = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading && !saving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ConfigGreen
                        )
                    ) {
                        Text(
                            when {
                                loading -> "Carregando..."
                                saving -> "Salvando..."
                                else -> "Salvar configuração"
                            }
                        )
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = if (success) ConfigGreen else Color(0xFFB3261E),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar ao painel", color = ConfigGreen)
            }
        }
    }
}

@Composable
private fun CapacityField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            onValueChange(input.filter { it.isDigit() })
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}
