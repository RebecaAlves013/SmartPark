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
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

private val VisitorGreen = Color(0xFF176B45)
private val VisitorBackground = Color(0xFFF7FAF8)
private val VisitorText = Color(0xFF183B2B)

@Composable
fun VisitorRegistrationScreen(
    repository: VehicleRepository,
    onBack: () -> Unit
) {
    var plate by remember { mutableStateOf("") }
    var visitorName by remember { mutableStateOf("") }
    var visitReason by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VisitorBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VisitorGreen)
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
                text = "Cadastro de visitante",
                color = VisitorGreen,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Registre os dados do visitante quando a placa não estiver cadastrada.",
                color = VisitorText,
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

                    OutlinedTextField(
                        value = visitorName,
                        onValueChange = {
                            visitorName = it
                            message = ""
                            success = false
                        },
                        label = { Text("Nome do visitante *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = visitReason,
                        onValueChange = {
                            visitReason = it
                            message = ""
                            success = false
                        },
                        label = { Text("Motivo da visita *") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Button(
                        onClick = {
                            if (plate.isBlank() || visitorName.isBlank() || visitReason.isBlank()) {
                                message = "Preencha a placa, o nome e o motivo da visita."
                                success = false
                                return@Button
                            }

                            scope.launch {
                                saving = true
                                message = ""

                                val result = repository.registerVisitor(
                                    plate = plate,
                                    visitorName = visitorName,
                                    visitReason = visitReason
                                )

                                result.fold(
                                    onSuccess = {
                                        plate = ""
                                        visitorName = ""
                                        visitReason = ""
                                        success = true
                                        message = "Visitante registrado com sucesso!"
                                    },
                                    onFailure = {
                                        success = false
                                        message = it.message
                                            ?: "Não foi possível registrar o visitante."
                                    }
                                )
                                saving = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VisitorGreen
                        )
                    ) {
                        Text(if (saving) "Registrando..." else "Registrar visitante")
                    }

                    if (message.isNotBlank()) {
                        Text(
                            text = message,
                            color = if (success) VisitorGreen else Color(0xFFB3261E),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar à portaria", color = VisitorGreen)
            }
        }
    }
}
