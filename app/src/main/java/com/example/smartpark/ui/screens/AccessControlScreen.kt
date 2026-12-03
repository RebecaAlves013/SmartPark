
package com.example.smartpark.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

@Composable
fun AccessControlScreen(
    repository: VehicleRepository,
    isEntry: Boolean,
    onBack: () -> Unit
) {
    var plate by remember { mutableStateOf("") }
    var parkingType by remember { mutableStateOf("Comum") }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val parkingTypes = listOf("Comum", "PCD", "Idoso", "Diretoria")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isEntry) "Registrar entrada" else "Registrar saída"
        )

        OutlinedTextField(
            value = plate,
            onValueChange = {
                plate = it.uppercase()
                message = ""
            },
            label = { Text("Placa do veículo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (isEntry) {
            Text("Tipo de vaga")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                parkingTypes.forEach { type ->
                    OutlinedButton(
                        onClick = { parkingType = type },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (parkingType == type) "✓ $type" else type
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (plate.isBlank()) {
                    message = "Informe a placa do veículo."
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

                    message = result.fold(
                        onSuccess = {
                            if (isEntry) {
                                "Entrada registrada com sucesso!"
                            } else {
                                "Saída registrada com sucesso!"
                            }
                        },
                        onFailure = {
                            it.message ?: "Não foi possível registrar a operação."
                        }
                    )

                    saving = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !saving
        ) {
            Text(
                if (saving) "Registrando..."
                else if (isEntry) "Confirmar entrada"
                else "Confirmar saída"
            )
        }

        if (message.isNotBlank()) {
            Text(message)
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar")
        }
    }
}
