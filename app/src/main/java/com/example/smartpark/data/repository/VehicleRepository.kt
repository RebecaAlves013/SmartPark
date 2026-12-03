
package com.example.smartpark.data.repository

import com.example.smartpark.data.dao.VehicleDao
import com.example.smartpark.data.dao.AccessRecordDao
import com.example.smartpark.data.entity.VehicleEntity
import com.example.smartpark.data.entity.AccessRecordEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.example.smartpark.data.dao.ParkingConfigurationDao
import com.example.smartpark.data.entity.ParkingConfigurationEntity

class VehicleRepository(
    private val vehicleDao: VehicleDao,
    private val accessRecordDao: AccessRecordDao,
    private val parkingConfigurationDao: ParkingConfigurationDao
) {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    suspend fun registerVehicle(vehicle: VehicleEntity): Result<Long> {
        return try {
            val plate = normalizePlate(vehicle.plate)

            if (plate.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("A placa é obrigatória.")
                )
            }

            if (vehicle.ownerName.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("O responsável é obrigatório.")
                )
            }

            if (vehicle.model.isBlank() ||
                vehicle.color.isBlank() ||
                vehicle.type.isBlank()
            ) {
                return Result.failure(
                    IllegalArgumentException(
                        "Modelo, cor e tipo são obrigatórios."
                    )
                )
            }

            if (!isValidBrazilianPlate(plate)) {
                return Result.failure(
                    IllegalArgumentException("Formato de placa inválido.")
                )
            }

            if (vehicleDao.findByPlate(plate) != null) {
                return Result.failure(
                    IllegalArgumentException("Esta placa já está cadastrada.")
                )
            }

            if (vehicle.isActive &&
                vehicleDao.countActiveVehicles(vehicle.ownerName) >= 3
            ) {
                return Result.failure(
                    IllegalArgumentException(
                        "O servidor já possui três veículos ativos."
                    )
                )
            }

            if (vehicle.isTemporary) {
                val start = vehicle.startDate
                val end = vehicle.endDate

                if (vehicle.temporaryType.isNullOrBlank() ||
                    start.isNullOrBlank() ||
                    end.isNullOrBlank()
                ) {
                    return Result.failure(
                        IllegalArgumentException(
                            "Informe o tipo e o período do veículo temporário."
                        )
                    )
                }

                val startDate = try {
                    LocalDate.parse(start)
                } catch (exception: Exception) {
                    return Result.failure(
                        IllegalArgumentException(
                            "A data inicial deve estar no formato AAAA-MM-DD e ser válida."
                        )
                    )
                }

                val endDate = try {
                    LocalDate.parse(end)
                } catch (exception: Exception) {
                    return Result.failure(
                        IllegalArgumentException(
                            "A data final deve estar no formato AAAA-MM-DD e ser válida."
                        )
                    )
                }

                if (endDate.isBefore(startDate)) {
                    return Result.failure(
                        IllegalArgumentException(
                            "A data final não pode ser anterior à inicial."
                        )
                    )
                }
            }

            val normalizedVehicle = vehicle.copy(plate = plate)
            val id = vehicleDao.insert(normalizedVehicle)

            Result.success(id)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getVehiclesByOwner(
        ownerName: String
    ): List<VehicleEntity> {
        return vehicleDao.getVehiclesByOwner(ownerName)
    }

    suspend fun updateVehicle(
        vehicle: VehicleEntity
    ): Result<Unit> {
        return try {
            if (vehicle.model.isBlank() ||
                vehicle.color.isBlank() ||
                vehicle.type.isBlank()
            ) {
                return Result.failure(
                    IllegalArgumentException(
                        "Modelo, cor e tipo são obrigatórios."
                    )
                )
            }

            vehicleDao.update(vehicle)
            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun changeVehicleStatus(
        vehicle: VehicleEntity,
        active: Boolean
    ): Result<Unit> {
        return try {
            if (active && !vehicle.isActive) {
                val activeCount = vehicleDao.countActiveVehicles(
                    vehicle.ownerName
                )

                if (activeCount >= 3) {
                    return Result.failure(
                        IllegalArgumentException(
                            "O servidor já possui três veículos ativos."
                        )
                    )
                }
            }

            vehicleDao.update(vehicle.copy(isActive = active))
            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun findVehicleByPlate(
        plate: String
    ): VehicleEntity? {
        val normalizedPlate = normalizePlate(plate)
        return vehicleDao.findByPlate(normalizedPlate)
    }

    // REGISTRO DE ENTRADA

    suspend fun registerEntry(
        plate: String,
        parkingType: String
    ): Result<Long> {
        return try {
            val normalizedPlate = normalizePlate(plate)

            if (normalizedPlate.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Informe a placa do veículo.")
                )
            }

            val validParkingTypes = listOf(
                "Comum", "PCD", "Idoso", "Diretoria"
            )

            if (parkingType !in validParkingTypes) {
                return Result.failure(
                    IllegalArgumentException("Selecione uma categoria de vaga válida.")
                )
            }

            val vehicle = vehicleDao.findByPlate(normalizedPlate)

            if (vehicle == null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Veículo não cadastrado. Verifique a placa."
                    )
                )
            }

            if (!vehicle.isActive) {
                return Result.failure(
                    IllegalArgumentException(
                        "Este veículo está desativado e não pode entrar no estacionamento."
                    )
                )
            }

            val openRecord = accessRecordDao.findOpenRecord(normalizedPlate)

            if (openRecord != null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Este veículo já possui uma entrada em aberto."
                    )
                )
            }

            val authorized = when (parkingType) {
                "PCD" -> vehicle.usesPcdSpace
                "Idoso" -> vehicle.usesElderlySpace
                "Diretoria" -> vehicle.usesDirectorateSpace
                "Comum" -> true
                else -> false
            }

            if (!authorized) {
                return Result.failure(
                    IllegalArgumentException(
                        "Este veículo não possui autorização para essa vaga."
                    )
                )
            }

            val configuration = parkingConfigurationDao.getConfiguration()

            if (configuration == null) {
                return Result.failure(
                    IllegalStateException(
                        "O administrador ainda não configurou a capacidade do estacionamento."
                    )
                )
            }

            val openRecords = accessRecordDao.getAllRecords()
                .filter { it.exitDateTime == null }

            if (openRecords.size >= configuration.totalCapacity) {
                return Result.failure(
                    IllegalStateException(
                        "Estacionamento lotado. Não há vagas disponíveis."
                    )
                )
            }

            val occupiedInCategory = openRecords.count {
                it.parkingType == parkingType
            }

            val categoryCapacity = when (parkingType) {
                "Comum" -> configuration.commonSpaces
                "PCD" -> configuration.pcdSpaces
                "Idoso" -> configuration.elderlySpaces
                "Diretoria" -> configuration.directorateSpaces
                else -> 0
            }

            if (occupiedInCategory >= categoryCapacity) {
                return Result.failure(
                    IllegalStateException(
                        "Não há vagas disponíveis na categoria $parkingType."
                    )
                )
            }

            val record = AccessRecordEntity(
                plate = normalizedPlate,
                entryDateTime = LocalDateTime.now().format(dateFormatter),
                parkingType = parkingType
            )

            val id = accessRecordDao.insert(record)

            Result.success(id)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    // REGISTRO DE VISITANTE

    suspend fun registerVisitor(
        plate: String,
        visitorName: String,
        visitReason: String
    ): Result<Long> {
        return try {
            val normalizedPlate = normalizePlate(plate)

            if (normalizedPlate.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Informe a placa do visitante.")
                )
            }

            if (!isValidBrazilianPlate(normalizedPlate)) {
                return Result.failure(
                    IllegalArgumentException("Formato de placa inválido.")
                )
            }

            if (visitorName.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Informe o nome do visitante.")
                )
            }

            if (visitReason.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Informe o motivo da visita.")
                )
            }

            if (vehicleDao.findByPlate(normalizedPlate) != null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Esta placa pertence a um veículo cadastrado. Utilize o registro de entrada normal."
                    )
                )
            }

            if (accessRecordDao.findOpenRecord(normalizedPlate) != null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Já existe uma entrada em aberto para esta placa."
                    )
                )
            }

            val configuration = parkingConfigurationDao.getConfiguration()

            if (configuration == null) {
                return Result.failure(
                    IllegalStateException(
                        "O administrador ainda não configurou a capacidade do estacionamento."
                    )
                )
            }

            val openRecords = accessRecordDao.getAllRecords()
                .filter { it.exitDateTime == null }

            if (openRecords.size >= configuration.totalCapacity) {
                return Result.failure(
                    IllegalStateException(
                        "Estacionamento lotado. Não há vagas disponíveis."
                    )
                )
            }

            val occupiedCommon = openRecords.count {
                it.parkingType == "Comum"
            }

            if (occupiedCommon >= configuration.commonSpaces) {
                return Result.failure(
                    IllegalStateException(
                        "Não há vagas comuns disponíveis para visitantes."
                    )
                )
            }

            val record = AccessRecordEntity(
                plate = normalizedPlate,
                entryDateTime = LocalDateTime.now().format(dateFormatter),
                parkingType = "Comum",
                isVisitor = true,
                visitorName = visitorName.trim(),
                visitReason = visitReason.trim()
            )

            val id = accessRecordDao.insert(record)

            Result.success(id)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }


    // REGISTRO DE SAÍDA

    suspend fun registerExit(
        plate: String
    ): Result<Unit> {
        return try {
            val normalizedPlate = normalizePlate(plate)

            if (normalizedPlate.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Informe a placa do veículo.")
                )
            }

            val openRecord = accessRecordDao.findOpenRecord(normalizedPlate)

            if (openRecord == null) {
                return Result.failure(
                    IllegalArgumentException(
                        "Não existe uma entrada em aberto para esta placa."
                    )
                )
            }

            val exitDateTime = LocalDateTime.now().format(dateFormatter)

            val updatedRows = accessRecordDao.registerExit(
                recordId = openRecord.id,
                exitDateTime = exitDateTime
            )

            if (updatedRows == 0) {
                return Result.failure(
                    IllegalStateException(
                        "Não foi possível registrar a saída. Consulte novamente."
                    )
                )
            }

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // CONSULTA DE PERMANÊNCIA

    suspend fun getOpenRecord(
        plate: String
    ): AccessRecordEntity? {
        return accessRecordDao.findOpenRecord(normalizePlate(plate))
    }

    suspend fun countVehiclesInside(): Int {
        return accessRecordDao.countVehiclesInside()
    }

    suspend fun getAllAccessRecords(): List<AccessRecordEntity> {
        return accessRecordDao.getAllRecords()
    }

    private fun normalizePlate(plate: String): String {
        return plate
            .uppercase()
            .replace("-", "")
            .replace(" ", "")
    }

    private fun isValidBrazilianPlate(plate: String): Boolean {
        val oldFormat = Regex("^[A-Z]{3}[0-9]{4}$")
        val mercosulFormat = Regex("^[A-Z]{3}[0-9][A-Z][0-9]{2}$")

        return oldFormat.matches(plate) ||
                mercosulFormat.matches(plate)
    }

    suspend fun getParkingConfiguration(): ParkingConfigurationEntity? {
        return parkingConfigurationDao.getConfiguration()
    }

    suspend fun saveParkingConfiguration(
        configuration: ParkingConfigurationEntity
    ): Result<Unit> {
        return try {
            if (
                configuration.totalCapacity < 0 ||
                configuration.commonSpaces < 0 ||
                configuration.pcdSpaces < 0 ||
                configuration.elderlySpaces < 0 ||
                configuration.directorateSpaces < 0
            ) {
                return Result.failure(
                    IllegalArgumentException(
                        "As quantidades não podem ser negativas."
                    )
                )
            }

            val sum = configuration.commonSpaces +
                    configuration.pcdSpaces +
                    configuration.elderlySpaces +
                    configuration.directorateSpaces

            if (sum != configuration.totalCapacity) {
                return Result.failure(
                    IllegalArgumentException(
                        "A soma das vagas por categoria deve ser igual à capacidade total."
                    )
                )
            }

            val openRecords = accessRecordDao.getAllRecords()
                .filter { it.exitDateTime == null }

            if (configuration.totalCapacity < openRecords.size) {
                return Result.failure(
                    IllegalArgumentException(
                        "A capacidade total não pode ser menor que a quantidade de veículos atualmente no estacionamento."
                    )
                )
            }

            val occupiedCommon = openRecords.count { it.parkingType == "Comum" }
            val occupiedPcd = openRecords.count { it.parkingType == "PCD" }
            val occupiedElderly = openRecords.count { it.parkingType == "Idoso" }
            val occupiedDirectorate = openRecords.count { it.parkingType == "Diretoria" }

            if (
                configuration.commonSpaces < occupiedCommon ||
                configuration.pcdSpaces < occupiedPcd ||
                configuration.elderlySpaces < occupiedElderly ||
                configuration.directorateSpaces < occupiedDirectorate
            ) {
                return Result.failure(
                    IllegalArgumentException(
                        "A quantidade de vagas de uma categoria não pode ser menor que a ocupação atual dessa categoria."
                    )
                )
            }

            parkingConfigurationDao.saveConfiguration(configuration)
            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun updateExclusivePermissions(
        vehicle: VehicleEntity,
        pcd: Boolean,
        elderly: Boolean,
        directorate: Boolean
    ): Result<Unit> {
        return try {
            vehicleDao.update(
                vehicle.copy(
                    usesPcdSpace = pcd,
                    usesElderlySpace = elderly,
                    usesDirectorateSpace = directorate
                )
            )
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    suspend fun getAllVehicles(): List<VehicleEntity> {
        return vehicleDao.getAllVehicles()
    }
}
