package com.fred.motocontrolapp.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.fred.motocontrolapp.data.entity.CarreraEntity
import com.fred.motocontrolapp.data.entity.GastoEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ExportUtils {

    fun exportToCSV(
        context: Context,
        carreras: List<CarreraEntity>,
        gastos: List<GastoEntity>,
        filtro: String
    ) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fileName = "Reporte_MotoPilot_${filtro}_${System.currentTimeMillis()}.csv"
        val csvHeader = "Tipo,Fecha,Categoria/Destino,Monto (S/),Metodo Pago\n"
        
        val sb = StringBuilder()
        sb.append(csvHeader)

        // Agregar Carreras
        carreras.forEach {
            sb.append("Ingreso,${dateFormat.format(Date(it.fecha))},${it.destino.ifBlank { "Carrera" }},${it.precio},${it.metodoPago}\n")
        }

        // Agregar Gastos
        gastos.forEach {
            sb.append("Gasto,${dateFormat.format(Date(it.fecha))},${it.tipo},${it.monto},-\n")
        }

        try {
            val file = File(context.cacheDir, fileName)
            file.writeText(sb.toString())
            
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Reporte Moto Pilot - $filtro")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Enviar reporte vía..."))
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
