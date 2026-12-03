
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.repository.VehicleRepository

private val SmartParkGreen = Color(0xFF176B45)
private val SmartParkBackground = Color(0xFFF7FAF8)
private val SmartParkText = Color(0xFF183B2B)

@Composable
fun SmartParkNavigation(repository: VehicleRepository) {

    var currentScreen by remember {
        mutableStateOf("profiles")
    }

    when (currentScreen) {

        "profiles" -> ProfileSelectionScreen(
            onSelectProfile = { profile ->
                currentScreen = when (profile) {
                    "Servidor" -> "server_home"
                    "Porteiro" -> "gate_home"
                    "Administrador" -> "admin_home"
                    else -> "profiles"
                }
            }
        )

        // ÁREA DO SERVIDOR

        "server_home" -> ServerHomeScreen(
            onBack = {
                currentScreen = "profiles"
            },
            onRegisterVehicle = {
                currentScreen = "register_vehicle"
            },
            onTemporaryVehicle = {
                currentScreen = "temporary_vehicle"
            },
            onMyVehicles = {
                currentScreen = "my_vehicles"
            }
        )

        "register_vehicle" -> VehicleRegistrationScreen(
            repository = repository,
            initialTemporary = false,
            onCancel = {
                currentScreen = "server_home"
            }
        )

        "temporary_vehicle" -> VehicleRegistrationScreen(
            repository = repository,
            initialTemporary = true,
            onCancel = {
                currentScreen = "server_home"
            }
        )

        "my_vehicles" -> MyVehiclesScreen(
            repository = repository,
            onBack = {
                currentScreen = "server_home"
            },
            onRegisterVehicle = {
                currentScreen = "register_vehicle"
            }
        )

        // ÁREA DO PORTEIRO

        "gate_home" -> GateHomeScreen(
            onConsultPlate = {
                currentScreen = "consult_plate"
            },
            onRegisterEntry = {
                currentScreen = "register_entry"
            },
            onRegisterExit = {
                currentScreen = "register_exit"
            },
            onRegisterVisitor = {
                currentScreen = "register_visitor"
            },
            onBack = {
                currentScreen = "profiles"
            }
        )

        "consult_plate" -> PlateConsultationScreen(
            repository = repository,
            onBack = {
                currentScreen = "gate_home"
            }
        )

        "register_entry" -> AccessControlScreen(
            repository = repository,
            isEntry = true,
            onBack = {
                currentScreen = "gate_home"
            }
        )

        "register_exit" -> AccessControlScreen(
            repository = repository,
            isEntry = false,
            onBack = {
                currentScreen = "gate_home"
            }
        )

        "register_visitor" -> VisitorRegistrationScreen(
            repository = repository,
            onBack = {
                currentScreen = "gate_home"
            }
        )

        // ÁREA DO ADMINISTRADOR

        "admin_home" -> AdminDashboardScreen(
            repository = repository,
            onBack = {
                currentScreen = "profiles"
            },
            onConfigure = {
                currentScreen = "parking_configuration"
            },
            onManageVehicles = {
                currentScreen = "admin_vehicles"
            }
        )

        "admin_vehicles" -> MyVehiclesScreen(
            repository = repository,
            onBack = {
                currentScreen = "admin_home"
            },
            onRegisterVehicle = {
                currentScreen = "admin_register_vehicle"
            },
            isAdmin = true
        )

        "admin_register_vehicle" -> VehicleRegistrationScreen(
            repository = repository,
            initialTemporary = false,
            onCancel = {
                currentScreen = "admin_vehicles"
            }
        )

        "parking_configuration" -> ParkingConfigurationScreen(
            repository = repository,
            onBack = {
                currentScreen = "admin_home"
            }
        )

        else -> ProfileSelectionScreen(
            onSelectProfile = {
                currentScreen = when (it) {
                    "Servidor" -> "server_home"
                    "Porteiro" -> "gate_home"
                    "Administrador" -> "admin_home"
                    else -> "profiles"
                }
            }
        )
    }
}

@Composable
private fun ProfileSelectionScreen(
    onSelectProfile: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmartParkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "P",
            color = Color.White,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(
                    SmartParkGreen,
                    RoundedCornerShape(22.dp)
                )
                .padding(
                    horizontal = 28.dp,
                    vertical = 12.dp
                )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SmartPark",
            color = SmartParkGreen,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Selecione seu perfil de acesso",
            color = SmartParkText,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        ProfileButton(
            "Servidor",
            "Cadastrar e gerenciar veículos"
        ) {
            onSelectProfile("Servidor")
        }

        ProfileButton(
            "Porteiro",
            "Consultar placas e controlar acessos"
        ) {
            onSelectProfile("Porteiro")
        }

        ProfileButton(
            "Administrador",
            "Acompanhar a ocupação do campus"
        ) {
            onSelectProfile("Administrador")
        }
    }
}

@Composable
private fun ProfileButton(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                color = SmartParkGreen,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = SmartParkText,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ServerHomeScreen(
    onBack: () -> Unit,
    onRegisterVehicle: () -> Unit,
    onTemporaryVehicle: () -> Unit,
    onMyVehicles: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmartParkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SmartParkGreen)
                .padding(
                    horizontal = 24.dp,
                    vertical = 20.dp
                )
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SmartPark",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Área do Servidor",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = SmartParkGreen
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = "Trocar perfil",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "O que deseja fazer?",
                color = SmartParkText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            HomeOption(
                title = "Meus Veículos",
                description = "Visualize seus veículos cadastrados",
                onClick = onMyVehicles
            )

            HomeOption(
                title = "Cadastrar Veículo",
                description = "Adicione um veículo ao estacionamento",
                onClick = onRegisterVehicle
            )

            HomeOption(
                title = "Veículo Temporário",
                description = "Cadastre um veículo alugado ou de familiar",
                onClick = onTemporaryVehicle
            )
        }
    }
}

@Composable
private fun HomeOption(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                color = SmartParkGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = description,
                color = SmartParkText,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    message: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SmartParkBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = SmartParkGreen,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = message,
            color = SmartParkText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(
                containerColor = SmartParkGreen
            )
        ) {
            Text("Voltar")
        }
    }
}
