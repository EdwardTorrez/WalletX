package com.ia.walletx.ui.dashboard

import android.app.DatePickerDialog
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.ia.walletx.R
import com.ia.walletx.adapter.SpinnerAdapter
import com.ia.walletx.customSpinner.CustomSpinner
import com.ia.walletx.data.DataEgresos
import com.ia.walletx.data.DataMetas
import com.ia.walletx.data.DataMoneda
import com.ia.walletx.databinding.FragmentDashboardBinding
import java.util.Calendar
import com.google.ai.client.generativeai.GenerativeModel
import com.ia.walletx.adapter.GuideStep
import com.ia.walletx.database.AppDatabase
import com.ia.walletx.database.model.MetaEntity
import com.ia.walletx.models.ItemCustom
import com.ia.walletx.ui.home.GoalAdapter
import com.ia.walletx.utils.AsesorFinancieroIA
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.roundToInt

//import com.google.ai.client.generativeai.type.GoogleSearch
//import com.google.ai.client.generativeai.type.tool
//import com.google.ai.client.generativeai.type.systemInstruction

class DashboardFragment : Fragment(), CustomSpinner.OnSpinnerEventsListener {

    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private lateinit var adapter: GoalAdapter
    private lateinit var adapterGuide: GuideAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val dashboardViewModel =
            ViewModelProvider(this).get(DashboardViewModel::class.java)

        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        val root: View = binding.root


        adapter = GoalAdapter(emptyList()) { meta ->
            abrirDetalle(meta)
//            // Aquí puedes abrir detalles o lo que quieras
//            Toast.makeText(requireContext(), "Meta: ${meta.titulo}", Toast.LENGTH_SHORT).show()
        }

        binding.rvMetas.adapter = adapter
        binding.rvMetas.layoutManager = LinearLayoutManager(requireContext())

//        adapter = GoalAdapter(emptyList()) { meta ->
//            abrirDetalle(meta)
//        }



        cargarMetas()

        binding.floatingActionButton.setOnClickListener {
            showPlanDialog()
        }


        return root
    }

    fun abrirDetalle(meta: MetaEntity) {
        val dialogView = layoutInflater.inflate(R.layout.item_details_metas, null)
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(dialogView)

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.95).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val txtTitle = dialogView.findViewById<TextView>(R.id.tv_title)
        val txtTitleSub = dialogView.findViewById<TextView>(R.id.tv_subtitle)
        val txtMontoRequerido = dialogView.findViewById<TextView>(R.id.tv_required_amount)
        val txtFechaFin = dialogView.findViewById<TextView>(R.id.tv_due_date)
        val txtMontoActual = dialogView.findViewById<TextView>(R.id.tv_current_amount)
        val progress = dialogView.findViewById<ProgressBar>(R.id.progress_bar)
        val txtPorcentaje = dialogView.findViewById<TextView>(R.id.tv_percentage)
        val rvObject = dialogView.findViewById<RecyclerView>(R.id.rvObject)
        val btnClose = dialogView.findViewById<Button>(R.id.btn_cerrar)

        viewLifecycleOwner.lifecycleScope.launch { // Usar viewLifecycleOwner.lifecycleScope para un Fragment
            // 1. Obtener la suma de ingresos desde la fecha de inicio
            val db = AppDatabase.getDatabase(requireContext())
            val montoActual = db.ingresoProgramadoDao().getTotalIngresosDesdeFecha(meta.fechaInicio) ?: 0.0

            // 2. Calcular el porcentaje
            val porcentaje: Int = if (meta.montoRequerido > 0) {
                ((montoActual / meta.montoRequerido) * 100).roundToInt()
            } else {
                0
            }

            // 3. Actualizar la UI
            txtMontoActual.text = "Monto actual: ${"%.2f".format(montoActual)} ${meta.monedaAhorrada}"
            txtPorcentaje.text = "$porcentaje%"
            progress.progress = if (porcentaje > 100) 100 else porcentaje // Limitar la barra de progreso al 100%
        }

        txtTitle.text = meta.titulo
        txtTitleSub.text = meta.categoria
        txtMontoRequerido.text = "Monto requerido: ${meta.montoRequerido}"
        txtFechaFin.text = "Fecha límite: ${meta.fechaFin}"

        println(meta.jsonResponse)
        val gson = JSONObject(meta.jsonResponse)
        val objetivos = gson.getJSONObject("objetivos")

        val listSteps = mutableListOf<GuideStep>()

        val guideAdapter = GuideAdapter(listSteps)

        val keys = objetivos.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val obj = objetivos.getJSONObject(key)

            val titulo = obj.getString("titulo")
            val contenido = obj.getString("contenido")

            listSteps.add(GuideStep(titulo, contenido))
        }

        rvObject.layoutManager = LinearLayoutManager(requireContext())
        rvObject.adapter = guideAdapter

        dialog.show()

        btnClose.setOnClickListener {
            dialog.dismiss()
        }


    }

    private fun cargarMetas() {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val data = db.metaDao().getAll()   // Tu DAO
            adapter.updateData(data)
        }
    }



    private var spinner: CustomSpinner? = null
    private var spinnerMoneda: CustomSpinner? = null
    private var spinnerMoneda2: CustomSpinner? = null

    private fun showPlanDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_metas, null)
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(dialogView)

        val btnCrear = dialogView.findViewById<Button>(R.id.btnCrear)
        val btnCancelar = dialogView.findViewById<Button>(R.id.btnCancelar)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }




        val toolbar = dialogView.findViewById<MaterialToolbar>(R.id.toolbar)

        toolbar.setNavigationOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.95).toInt(), // 95% del ancho de pantalla
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val txtFecha = dialogView.findViewById<EditText>(R.id.txtFecha)
        txtFecha.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dpd = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    txtFecha.setText("$day/${month + 1}/$year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }

        val txtFecha1 = dialogView.findViewById<EditText>(R.id.txtFechaFin)
        txtFecha1.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dpd = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    txtFecha1.setText("$day/${month + 1}/$year")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }

        val calendar = Calendar.getInstance()
        val fechaActual = String.format(
            "%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR)
        )

        txtFecha.setText(fechaActual)

        spinnerMoneda = dialogView.findViewById(R.id.sp_moneda)
        spinnerMoneda?.setSpinnerEventsListener(this)
        val adapterMoneda = SpinnerAdapter(requireContext(), DataMoneda.getData())
        spinnerMoneda?.adapter = adapterMoneda

        spinnerMoneda2 = dialogView.findViewById(R.id.sp_moneda_2)
        spinnerMoneda2?.setSpinnerEventsListener(this)
        val adapterMoneda2 = SpinnerAdapter(requireContext(), DataMoneda.getData())
        spinnerMoneda2?.adapter = adapterMoneda2

        spinner = dialogView.findViewById(R.id.sp_categoria)
        spinner?.setSpinnerEventsListener(this)
        val adapter = SpinnerAdapter(requireContext(), DataMetas.getDataMetas())
        spinner?.adapter = adapter

        var editNombre = dialogView.findViewById<EditText>(R.id.editNombre)
        var editCantidad = dialogView.findViewById<EditText>(R.id.editCantidad)
        var editAhorrado = dialogView.findViewById<EditText>(R.id.editAhorrado)

        btnCrear.setOnClickListener {

            println(spinner?.selectedItem)
            val c = spinner?.selectedItem as? ItemCustom
            val categoria = c?.name.toString()

            val titulo = editNombre.text.toString()
            val montoReq = editCantidad.text.toString().toDouble()
            val monedaReq = spinnerMoneda?.selectedItem
            val montoAhor = editAhorrado.text.toString().toDouble()
            val monedaAh = spinnerMoneda2?.selectedItem
            val fechaIni = txtFecha.text.toString()
            val fechaFin = txtFecha1.text.toString()



            val ia = AsesorFinancieroIA()
            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(requireContext())

                // 1. Obtener ingresos y egresos reales
                val ingresos = db.ingresoProgramadoDao().getAllIngresosProgramados()
                    .first()
                    .filter { it.type == "Ingreso" }

                val egresos = db.ingresoProgramadoDao().getAllIngresosProgramados()
                    .first()
                    .filter { it.type == "Egreso" }

                val monedas = monedaReq as ItemCustom
                val monedas2 = monedaAh as ItemCustom

                val meta = MetaEntity(
                    categoria = categoria,
                    titulo = titulo,
                    montoRequerido = montoReq,
                    monedaRequerida = monedas.name.toString(),
                    montoAhorrado = montoAhor,
                    monedaAhorrada = monedas2.name.toString(),
                    fechaInicio = fechaIni,
                    fechaFin = fechaFin,
                    jsonResponse = ""
                )

                val jsonRespuesta = ia.generarPlanDeAccion(ingresos,egresos,meta)

                println(jsonRespuesta.toString())

                val metaFinal = meta.copy(jsonResponse = jsonRespuesta)


                AppDatabase.getDatabase(requireContext())
                    .metaDao()
                    .insert(metaFinal)

                Toast.makeText(requireContext(), "Meta guardada ✅", Toast.LENGTH_SHORT).show()

                dialog.dismiss()
//                dismiss()
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onPopupWindowOpened(spinner: Spinner?) {
        spinner?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit_up))
        spinnerMoneda?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit_up))
        spinnerMoneda2?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit_up))
    }

    override fun onPopupWindowClosed(spinner: Spinner?) {
        spinner?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit))
        spinnerMoneda?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit))
        spinnerMoneda2?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit))
    }
}