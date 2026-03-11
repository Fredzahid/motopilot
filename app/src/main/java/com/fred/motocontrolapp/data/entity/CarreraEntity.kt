package com.fred.motocontrolapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "carreras")
data class CarreraEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val origen: String = "",
    val destino: String = "",
    val precio: Double,
    val metodoPago: String = "Efectivo",
    val fecha: Long = System.currentTimeMillis(),
    val userId: String = "" // Guardamos el dueño directamente aquí también
)
