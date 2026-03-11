package com.fred.motocontrolapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "gastos")
data class GastoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val tipo: String,
    val monto: Double,
    val fecha: Long = System.currentTimeMillis(),
    val userId: String = ""
)
