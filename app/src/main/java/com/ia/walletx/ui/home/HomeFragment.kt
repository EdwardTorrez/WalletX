package com.ia.walletx.ui.home

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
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
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.appbar.MaterialToolbar
import com.ia.walletx.R
import com.ia.walletx.adapter.MonthAdapter
import com.ia.walletx.adapter.SpinnerAdapter
import com.ia.walletx.customSpinner.CustomSpinner
import com.ia.walletx.data.DataEgresos
import com.ia.walletx.data.DataIngresos
import com.ia.walletx.data.DataMoneda
import com.ia.walletx.database.AppDatabase
import com.ia.walletx.database.model.IngresoProgramadoEntity
import com.ia.walletx.databinding.FragmentHomeBinding
import com.ia.walletx.models.ItemCustom
import com.ia.walletx.models.Month
import com.ia.walletx.models.Week
import com.leinardi.android.speeddial.SpeedDialActionItem
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class HomeFragment : Fragment(), CustomSpinner.OnSpinnerEventsListener {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    val hoy = LocalDate.now()

    val start = hoy.minusYears(1).withDayOfMonth(1)
    val end = hoy.plusYears(1).withDayOfMonth(1)

    val formatterMes = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es","ES"))
    val formatterDia = DateTimeFormatter.ofPattern("MMM dd", Locale("es","ES"))



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel =
            ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root


        val dao = AppDatabase.getDatabase(requireContext()).ingresoProgramadoDao()

        val toolbar = binding.customToolbar

        val txtIngresos = toolbar.txtIntresos
        val txtEgresos = toolbar.txtEgresos
        val txtMonto = toolbar.txtMonto

        lifecycleScope.launch {
            val ingresos = dao.getTotalIngresos() ?: 0.0
            val egresos = dao.getTotalEgresos() ?: 0.0

            println("ingresos $ingresos")
            println("egresos $egresos")

            val saldo = ingresos - egresos

            if (txtIngresos != null) {
                txtIngresos.text = "$" + String.format("%.2f", ingresos)
            }
            if (txtEgresos != null) {
                txtEgresos.text = "$" + String.format("%.2f", egresos)
            }
            if (txtMonto != null) {
                txtMonto.text = "$" + String.format("%.2f", saldo)
            }
        }

        binding.rvMeses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMeses.setHasFixedSize(true)


        val listaMeses = mutableListOf<Month>()

        var cursor = YearMonth.from(start)
        val ultimoMes = YearMonth.from(end)

        val hoy = LocalDate.now()
        val monthActual = YearMonth.from(hoy)

        while (!cursor.isAfter(ultimoMes)) {

            listaMeses.add(
                Month(
                    yearMonth = cursor,
                    cursor.format(formatterMes).replaceFirstChar { it.uppercase() },
                    getDrawablePorMes(cursor.monthValue),  // tu función para escoger imagen
                    generarSemanas(cursor)
                )
            )

            cursor = cursor.plusMonths(1)
        }


        binding.rvMeses.adapter = MonthAdapter(listaMeses) { semana ->
//            mostrarDialogoResumen(this, semana)
            
        }

        val indexMesActual = listaMeses.indexOfFirst { it.yearMonth == monthActual }

        // si lo encuentra - scroll
        if (indexMesActual != -1) {
            binding.rvMeses.scrollToPosition(indexMesActual)
            // si querés animado:
            // recyclerView.smoothScrollToPosition(indexMesActual)
        }

        binding.speedDial.addActionItem(
            SpeedDialActionItem.Builder(R.id.fabIngresos, R.drawable.ic_crecimiento)
                .setFabBackgroundColor(ResourcesCompat.getColor(resources, R.color.md_theme_light_primary, null))
                .setLabel("Ingresos")
                .setLabelBackgroundColor(Color.parseColor("#0D2A4A"))
                .create()
        )

        binding.speedDial.addActionItem(
            SpeedDialActionItem.Builder(R.id.fabGastos, R.drawable.ic_disminucion)
                .setFabBackgroundColor(ResourcesCompat.getColor(resources, R.color.red, null))
                .setLabel("Gastos")
                .setLabelBackgroundColor(Color.parseColor("#0D2A4A"))
                .create()
        )


        binding.speedDial.setOnActionSelectedListener { item ->
            when (item.id) {
                R.id.fabIngresos -> {
                    type = "Ingreso"
                    title = "Planificar un ingreso"
                    listObject = DataIngresos.getDataIngresos()
                    showPlanDialog()

                    true
                }
                R.id.fabGastos -> {
                    type = "Egreso"
                    title = "Planificar un egresos"
                    listObject = DataEgresos.getDataEgresos()
                    showPlanDialog()
                    true
                }
                else -> false
            }
        }

        return root
    }


    var type = ""

    fun getDrawablePorMes(m: Int): Int {
        return when(m) {
            1 -> R.drawable.enero
            2 -> R.drawable.febrero
            3 -> R.drawable.marzo
            4 -> R.drawable.abril
            5 -> R.drawable.mayo
            6 -> R.drawable.junio
            7 -> R.drawable.julio
            8 -> R.drawable.agosto
            9 -> R.drawable.septiembre
            10 -> R.drawable.octubre
            11 -> R.drawable.noviembre
            12 -> R.drawable.diciembre
            else -> 0
        }
    }

    fun generarSemanas(mes: YearMonth): List<Week> {
        val weeks = mutableListOf<Week>()
        var startDay = mes.atDay(1)

        while (startDay.month == mes.month) {
            val endDay = startDay.plusDays(5)
                .let { if (it.month != mes.month) mes.atEndOfMonth() else it }

            val label = "${startDay.format(formatterDia)} - ${endDay.format(formatterDia)}"

            weeks.add(Week(label, 0.0, 0.0))

            startDay = endDay.plusDays(1)
        }

        return weeks
    }
    private var title = ""
    private var listObject : List<ItemCustom> = listOf()
    private var spinner: CustomSpinner? = null
    private var spinnerMoneda: CustomSpinner? = null

    private fun showPlanDialog() {
        // Inflar el layout personalizado
        val dialogView = layoutInflater.inflate(R.layout.income_planner, null)






        // Crear el AlertDialog
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(dialogView)

        // Configurar botones dentro del layout
        val btnCrear = dialogView.findViewById<Button>(R.id.btnCrear)
        val btnCancelar = dialogView.findViewById<Button>(R.id.btnCancelar)



        btnCrear.setOnClickListener {
            // Aquí manejas la creación del ingreso
            val categoria = spinner?.getSelectedItem().toString()
            val moneda = spinnerMoneda?.getSelectedItem().toString()
            val nombre = dialogView.findViewById<EditText>(R.id.editNombre).text.toString()
            val editText = dialogView.findViewById<EditText>(R.id.editCantidad)
            val cantidadStr = dialogView.findViewById<EditText>(R.id.editCantidad).text.toString()
            val fecha = dialogView.findViewById<EditText>(R.id.txtFecha).text.toString()
            val hora = dialogView.findViewById<EditText>(R.id.txtTime).text.toString()

            if (nombre.isBlank() || categoria.isBlank() || fecha.isBlank() || hora.isBlank() || cantidadStr.isBlank() || moneda.isBlank()) {
                Toast.makeText(requireContext(), "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cantidad: Double = try {
                cantidadStr.toDouble()
            } catch (e: NumberFormatException) {
                editText.error = "Ingresa una cantidad válida."
                Toast.makeText(requireContext(), "La cantidad debe ser un número válido.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Por ejemplo, puedes mostrar un Toast
            Toast.makeText(requireContext(), "Ingreso creado: $nombre $cantidad $fecha $hora", Toast.LENGTH_SHORT).show()

            val nuevoIngreso = IngresoProgramadoEntity(
                type = type,
                categoria = categoria,
                nombre = nombre,
                cantidad = cantidad,
                moneda = moneda,
                fecha = fecha,
                hora = hora
            )

            val db = AppDatabase.getDatabase(requireContext())
            val dao = db.ingresoProgramadoDao()

            lifecycleScope.launch {
                dao.insertIngresoProgramado(nuevoIngreso)
            }

            dialog.dismiss()
        }

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        val toolbar = dialogView.findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = title
        toolbar.setNavigationOnClickListener {
            dialog.dismiss()
        }

        // Mostrar el diálogo
        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.95).toInt(), // 95% del ancho de pantalla
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        // Fondo transparente para respetar los bordes redondeados
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Configurar DatePicker para el EditText de fecha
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

        // Configurar TimePicker para el EditText de hora
        val txtTime = dialogView.findViewById<EditText>(R.id.txtTime)
        txtTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val tpd = TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    txtTime.setText(String.format("%02d:%02d", hour, minute))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            tpd.show()
        }

        val calendar = Calendar.getInstance()
        val fechaActual = String.format(
            "%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR)
        )
        val horaActual = String.format(
            "%02d:%02d",
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE)
        )

        txtFecha.setText(fechaActual)
        txtTime.setText(horaActual)

        spinnerMoneda = dialogView.findViewById(R.id.sp_moneda)
        spinnerMoneda?.setSpinnerEventsListener(this)
        val adapterMoneda = SpinnerAdapter(requireContext(), DataMoneda.getData())
        spinnerMoneda?.adapter = adapterMoneda

        spinner = dialogView.findViewById(R.id.sp_categoria)
        spinner?.setSpinnerEventsListener(this)
        val adapter = SpinnerAdapter(requireContext(), listObject)
        spinner?.adapter = adapter

    }

    override fun onPopupWindowOpened(spinner: Spinner?) {
        spinner?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit_up))
        spinnerMoneda?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit_up))
    }

    override fun onPopupWindowClosed(spinner: Spinner?) {
        spinner?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit))
        spinnerMoneda?.setBackground(resources.getDrawable(R.drawable.bg_spinner_fruit))
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
    }

    override fun onStop() {
        super.onStop()
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}