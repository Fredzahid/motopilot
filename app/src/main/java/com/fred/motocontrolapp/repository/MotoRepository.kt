package com.fred.motocontrolapp.repository

import android.util.Log
import com.fred.motocontrolapp.data.dao.CarreraDao
import com.fred.motocontrolapp.data.dao.GastoDao
import com.fred.motocontrolapp.data.dao.UserDao
import com.fred.motocontrolapp.data.entity.CarreraEntity
import com.fred.motocontrolapp.data.entity.GastoEntity
import com.fred.motocontrolapp.data.entity.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class MotoRepository(
    private val carreraDao: CarreraDao,
    private val gastoDao: GastoDao,
    private val userDao: UserDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val allCarreras: Flow<List<CarreraEntity>> = carreraDao.getAllCarreras()
    val allGastos: Flow<List<GastoEntity>> = gastoDao.getAllGastos()

    private fun getUserId(): String? = auth.currentUser?.uid

    suspend fun insertCarrera(carrera: CarreraEntity) {
        val uid = getUserId() ?: return
        val finalCarrera = carrera.copy(userId = uid)
        
        // 1. Guardar localmente
        carreraDao.insertCarrera(finalCarrera)
        
        // 2. Subir a Firestore usando el mismo ID
        try {
            val carreraMap = hashMapOf(
                "origen" to finalCarrera.origen,
                "destino" to finalCarrera.destino,
                "precio" to finalCarrera.precio,
                "metodoPago" to finalCarrera.metodoPago,
                "fecha" to finalCarrera.fecha,
                "userId" to uid
            )
            firestore.collection("carreras").document(finalCarrera.id).set(carreraMap).await()
        } catch (e: Exception) {
            Log.e("Firebase", "Error al subir carrera: ${e.message}")
        }
    }

    suspend fun insertGasto(gasto: GastoEntity) {
        val uid = getUserId() ?: return
        val finalGasto = gasto.copy(userId = uid)
        
        gastoDao.insertGasto(finalGasto)
        
        try {
            val gastoMap = hashMapOf(
                "tipo" to finalGasto.tipo,
                "monto" to finalGasto.monto,
                "fecha" to finalGasto.fecha,
                "userId" to uid
            )
            firestore.collection("gastos").document(finalGasto.id).set(gastoMap).await()
        } catch (e: Exception) {
            Log.e("Firebase", "Error al subir gasto: ${e.message}")
        }
    }

    suspend fun deleteCarrera(carrera: CarreraEntity) {
        carreraDao.deleteCarrera(carrera)
        try {
            firestore.collection("carreras").document(carrera.id).delete().await()
        } catch (e: Exception) {}
    }

    suspend fun deleteGasto(gasto: GastoEntity) {
        gastoDao.deleteGasto(gasto)
        try {
            firestore.collection("gastos").document(gasto.id).delete().await()
        } catch (e: Exception) {}
    }

    suspend fun fetchCloudData() {
        val uid = getUserId() ?: return
        Log.d("Firebase", "Sincronizando datos para: $uid")
        
        try {
            // Descargar Carreras
            val carrerasSnapshot = firestore.collection("carreras")
                .whereEqualTo("userId", uid)
                .get().await()
            
            carrerasSnapshot.documents.forEach { doc ->
                val carrera = CarreraEntity(
                    id = doc.id,
                    origen = doc.getString("origen") ?: "",
                    destino = doc.getString("destino") ?: "",
                    precio = doc.get("precio").toString().toDoubleOrNull() ?: 0.0,
                    metodoPago = doc.getString("metodoPago") ?: "Efectivo",
                    fecha = doc.getLong("fecha") ?: 0L,
                    userId = uid
                )
                carreraDao.insertCarreraSync(carrera)
            }

            // Descargar Gastos
            val gastosSnapshot = firestore.collection("gastos")
                .whereEqualTo("userId", uid)
                .get().await()
                
            gastosSnapshot.documents.forEach { doc ->
                val gasto = GastoEntity(
                    id = doc.id,
                    tipo = doc.getString("tipo") ?: "",
                    monto = doc.get("monto").toString().toDoubleOrNull() ?: 0.0,
                    fecha = doc.getLong("fecha") ?: 0L,
                    userId = uid
                )
                gastoDao.insertGastoSync(gasto)
            }
            Log.d("Firebase", "Sincronización terminada")
        } catch (e: Exception) {
            Log.e("Firebase", "Error en fetch: ${e.message}")
        }
    }

    suspend fun registerUser(user: UserEntity): Boolean = userDao.insertUser(user) != -1L
    suspend fun loginUser(username: String, password: String): Boolean {
        val user = userDao.getUserByUsername(username)
        return user != null && user.password == password
    }
}
