
package com.example.smartpark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GateGreen = Color(0xFF176B45)
private val GateBackground = Color(0xFFF7FAF8)

@Composable
fun GateHomeScreen(
    onConsultPlate: () -> Unit,
    onRegisterEntry: () -> Unit,
    onRegisterExit: () -> Unit,
    onRegisterVisitor: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GateBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GateGreen)
                .padding(horizontal = 24.dp, vertical = 28.dp)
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
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Controle de acesso",
                color = GateGreen,
                style = MaterialTheme.typography.titleLarge
            )

            GateOption(
                title = "Consultar Placa",
                description = "Consulte os dados e a situação do veículo",
                onClick = onConsultPlate
            )

            GateOption(
                title = "Registrar Entrada",
                description = "Registre a entrada de um veículo no campus",
                onClick = onRegisterEntry
            )

            GateOption(
                title = "Registrar Saída",
                description = "Registre a saída de um veículo do campus",
                onClick = onRegisterExit
            )

            GateOption(
                title = "Registrar Visitante",
                description = "Cadastre um visitante quando a placa não estiver registrada",
                onClick = onRegisterVisitor
            )

            Spacer(modifier = Modifier.weight(1f))

            TextButton(onClick = onBack) {
                Text("Voltar", color = GateGreen)
            }
        }
    }
}

@Composable
private fun GateOption(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                color = GateGreen,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = description,
                color = Color(0xFF183B2B),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
