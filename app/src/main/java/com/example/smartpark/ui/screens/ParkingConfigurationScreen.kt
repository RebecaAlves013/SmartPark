
package com.example.smartpark.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.entity.ParkingConfigurationEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch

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
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Configuração do estacionamento")

        Text("Informe a capacidade total e a quantidade de vagas de cada categoria.")

        OutlinedTextField(
            value = totalCapacity,
            onValueChange = { totalCapacity = it },
            label = { Text("Capacidade total") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = commonSpaces,
            onValueChange = { commonSpaces = it },
            label = { Text("Vagas comuns") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = pcdSpaces,
            onValueChange = { pcdSpaces = it },
            label = { Text("Vagas PCD") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = elderlySpaces,
            onValueChange = { elderlySpaces = it },
            label = { Text("Vagas para idosos") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = directorateSpaces,
            onValueChange = { directorateSpaces = it },
            label = { Text("Vagas da Diretoria") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        if (message.isNotBlank()) {
            Text(message)
        }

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
                    message = "Preencha todos os campos com números válidos."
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

                    val result = repository.saveParkingConfiguration(configuration)

                    message = result.fold(
                        onSuccess = {
                            "Configuração salva com sucesso!"
                        },
                        onFailure = {
                            it.message ?: "Não foi possível salvar."
                        }
                    )

                    saving = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && !saving
        ) {
            Text(
                when {
                    loading -> "Carregando..."
                    saving -> "Salvando..."
                    else -> "Salvar configuração"
                }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Voltar")
        }
    }
}
