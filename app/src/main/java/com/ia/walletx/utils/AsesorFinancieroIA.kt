package com.ia.walletx.utils

import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson

import com.ia.walletx.database.model.IngresoProgramadoEntity
import com.ia.walletx.database.model.MetaEntity

class AsesorFinancieroIA {

    private val apiKey = "AIzaSyAm9NMlI_f6eP0gofttMdAM0i0yq8FNsq0"

    private val systemInstruction = """
        Eres un asesor financiero personal experto, amigable y paciente.
        Siempre responde en markdown.
    """.trimIndent()

    suspend fun generarPlanDeAccion(
        ingresos: List<IngresoProgramadoEntity>,
        egresos: List<IngresoProgramadoEntity>,
        meta: MetaEntity
    ): String {

        val model = GenerativeModel(
            modelName = "gemini-2.5-flash", // usa modelos reales existentes
            apiKey = apiKey
        )

        val ingresosJson = Gson().toJson(ingresos)
        val egresosJson = Gson().toJson(egresos)

        val userQuery = """
           Eres un asesor financiero experto. 
        Debes responder únicamente con un JSON válido. 
        No escribas nada fuera del JSON.

        Entradas:
        - Tipo de objetivo: ${meta.categoria}
        - Título: ${meta.titulo}
        - Monto objetivo: ${meta.montoRequerido}
        - Moneda: ${meta.monedaRequerida}
        - Monto ahorrado actual: ${meta.montoAhorrado}
        - Ingresos: $ingresosJson
        - Egresos: $egresosJson
        - Fecha Inicio: ${meta.fechaInicio}
        - Fecha Fin: ${meta.fechaFin}

        Estructura de salida:
        {
            //descripcion de todos los pasos que se deben seguir para cumplir la meta, punto por punto, pero hazlo en forma de json que cada punto nuevo sea un item del json
          objetivos {
            item1 : {titulo:"", contenido:""},
            ...
          }
        }
        """.trimIndent()

        return try {
            val response = model.generateContent(userQuery)
            var textoRespuesta = response.text ?: ""

            // LIMPIEZA DE SEGURIDAD:
            // Si la IA pone ```json al principio, lo quitamos para que GSON no falle luego.
            textoRespuesta = textoRespuesta.replace("```json", "").replace("```", "").trim()
            textoRespuesta
        } catch (e: Exception) {
            "Error al conectar con Gemini: ${e.message}"
        }
    }
}