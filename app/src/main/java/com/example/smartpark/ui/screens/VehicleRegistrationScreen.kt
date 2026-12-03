
package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smartpark.data.entity.VehicleEntity
import com.example.smartpark.data.repository.VehicleRepository
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api

private val ParkGreen = Color(0xFF176B45)
private val ParkBackground = Color(0xFFF7FAF8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleRegistrationScreen(
    repository: VehicleRepository,
    initialTemporary: Boolean = false,
    onCancel: () -> Unit = {}
) {
    var ownerName by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var type by remember {
        mutableStateOf(if (initialTemporary) "Alugado" else "Próprio")
    }

    var colorExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val colors = listOf(
        "Branco", "Preto", "Prata", "Cinza",
        "Vermelho", "Azul", "Outra"
    )

    val types = if (initialTemporary) {
        listOf("Alugado", "Familiar")
    } else {
        listOf("Próprio")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParkBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (initialTemporary) {
                "Veículo Temporário"
            } else {
                "Cadastrar Veículo"
            },
            color = ParkGreen,
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = ownerName,
            onValueChange = { ownerName = it },
            label = { Text("Nome do servidor *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = plate,
            onValueChange = { plate = it.uppercase() },
            label = { Text("Placa *") },
            placeholder = { Text("ABC1D23") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Modelo *") },
            placeholder = { Text("Onix") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        ExposedDropdownMenuBox(
            expanded = colorExpanded,
            onExpandedChange = { colorExpanded = it }
        ) {
            OutlinedTextField(
                value = color,
                onValueChange = {},
                readOnly = true,
                label = { Text("Cor *") },
                placeholder = { Text("Selecione a cor") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = colorExpanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
            )

            ExposedDropdownMenu(
                expanded = colorExpanded,
                onDismissRequest = { colorExpanded = false }
            ) {
                colors.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            color = option
                            colorExpanded = false
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = typeExpanded,
            onExpandedChange = { typeExpanded = it }
        ) {
            OutlinedTextField(
                value = type,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo *") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = typeExpanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
            )

            ExposedDropdownMenu(
                expanded = typeExpanded,
                onDismissRequest = { typeExpanded = false }
            ) {
                types.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            type = option
                            typeExpanded = false
                        }
                    )
                }
            }
        }

        if (initialTemporary) {
            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text("Data de início *") },
                placeholder = { Text("AAAA-MM-DD") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = endDate,
                onValueChange = { endDate = it },
                label = { Text("Data de fim *") },
                placeholder = { Text("AAAA-MM-DD") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        if (message.isNotBlank()) {
            Text(message, color = ParkGreen)
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancelar")
            }

            Button(
                onClick = {
                    if (saving) return@Button

                    saving = true
                    message = ""

                    val vehicle = VehicleEntity(
                        ownerName = ownerName.trim(),
                        plate = plate.trim(),
                        model = model.trim(),
                        color = color.trim(),
                        type = type.trim(),
                        isTemporary = initialTemporary,
                        temporaryType = if (initialTemporary) type.lowercase() else null,
                        startDate = if (initialTemporary) startDate.trim() else null,
                        endDate = if (initialTemporary) endDate.trim() else null
                    )

                    scope.launch {
                        repository.registerVehicle(vehicle)
                            .onSuccess {
                                message = "Veículo salvo com sucesso!"
                                ownerName = ""
                                plate = ""
                                model = ""
                                color = ""
                                type = if (initialTemporary) "Alugado" else "Próprio"
                                startDate = ""
                                endDate = ""
                            }
                            .onFailure {
                                message = it.message ?: "Erro ao salvar veículo."
                            }

                        saving = false
                    }
                },
                enabled = !saving,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ParkGreen
                )
            ) {
                Text(if (saving) "Salvando..." else "Salvar")
            }
        }
    }
}
