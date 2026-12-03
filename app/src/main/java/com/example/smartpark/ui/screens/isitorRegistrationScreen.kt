
package com.example.smartpark.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
fun VisitorRegistrationScreen(
    repository: VehicleRepository,
    onBack: () -> Unit
) {
    var plate by remember { mutableStateOf("") }
    var visitorName by remember { mutableStateOf("") }
    var visitReason by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Cadastro de visitante")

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

        OutlinedTextField(
            value = visitorName,
            onValueChange = {
                visitorName = it
                message = ""
            },
            label = { Text("Nome do visitante") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = visitReason,
            onValueChange = {
                visitReason = it
                message = ""
            },
            label = { Text("Motivo da visita") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(
            onClick = {
                scope.launch {
                    saving = true
                    message = ""

                    val result = repository.registerVisitor(
                        plate = plate,
                        visitorName = visitorName,
                        visitReason = visitReason
                    )

                    message = result.fold(
                        onSuccess = {
                            plate = ""
                            visitorName = ""
                            visitReason = ""
                            "Visitante registrado com sucesso!"
                        },
                        onFailure = {
                            it.message ?: "Não foi possível registrar o visitante."
                        }
                    )

                    saving = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !saving
        ) {
            Text(if (saving) "Registrando..." else "Registrar visitante")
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
