package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

private val AccessGreen = Color(0xFF176B45)
private val AccessBackground = Color(0xFFF7FAF8)
private val AccessText = Color(0xFF183B2B)

@Composable
fun AccessControlScreen(
    repository: VehicleRepository,
    isEntry: Boolean,
    onBack: () -> Unit
) {
    var plate by remember { mutableStateOf("") }
    var parkingType by remember { mutableStateOf("Comum") }
    var typeExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val parkingTypes = listOf("Comum", "PCD", "Idoso", "Diretoria")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AccessBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AccessGreen)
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
                text = if (isEntry) "Registrar entrada" else "Registrar saída",
                color = AccessGreen,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (isEntry) {
                    "Informe a placa e a categoria da vaga para registrar a entrada."
                } else {
                    "Informe a placa do veículo para registrar sua saída."
                },
                color = AccessText,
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
                            message = ""
                            success = false
                        },
                        label = { Text("Placa do veículo *") },
                        placeholder = { Text("ABC1D23") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (isEntry) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { typeExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Categoria da vaga: $parkingType")
                            }
                            DropdownMenu(
                                expanded = typeExpanded,
                                onDismissRequest = { typeExpanded = false }
                            ) {
                                parkingTypes.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            parkingType = option
                                            typeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (plate.isBlank()) {
                                message = "Informe a placa do veículo."
                                success = false
                                return@Button
                            }

                            scope.launch {
                                saving = true
                                message = ""

                                val result = if (isEntry) {
                                    repository.registerEntry(
                                        plate = plate,
                                        parkingType = parkingType
                                    )
                                } else {
                                    repository.registerExit(plate)
                                }

                                result.fold(
                                    onSuccess = {
                                        success = true
                                        message = if (isEntry) {
                                            "Entrada registrada com sucesso!"
                                        } else {
                                            "Saída registrada com sucesso!"
                                        }
                                        plate = ""
                                    },
                                    onFailure = {
                                        success = false
                                        message = it.message
                                            ?: "Não foi possível registrar a operação."
                                    }
                                )
                                saving = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccessGreen
                        )
                    ) {
                        Text(
                            if (saving) "Registrando..."
                            else if (isEntry) "Confirmar entrada"
                            else "Confirmar saída"
                        )
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = if (success) AccessGreen else Color(0xFFB3261E),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar à portaria", color = AccessGreen)
            }
        }
    }
}
