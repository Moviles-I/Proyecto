package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.util.Utils

class LocationActivity : AppCompatActivity() {

    private lateinit var txtSearch: EditText
    private lateinit var btnSearch: ImageButton
    private lateinit var tvSelectedLocation: TextView
    private lateinit var lvLocations: ListView
    private lateinit var btnConfirm: Button
    private lateinit var imgMyLocation: ImageView

    private var selectedLocation: String = ""

    private val locationList = listOf(
        "Orotina, Alajuela",
        "San José Centro, San José",
        "Alajuela Centro, Alajuela",
        "Cartago Centro, Cartago",
        "Heredia Centro, Heredia",
        "Puntarenas Centro, Puntarenas",
        "Esparza, Puntarenas",
        "San Ramón, Alajuela",
        "Atenas, Alajuela",
        "Liberia, Guanacaste",
        "Limón Centro, Limón",
        "Jacó, Garabito, Puntarenas",
        "Pérez Zeledón, San José",
        "Escazú, San José",
        "Santa Ana, San José",
        "Belén, Heredia",
        "La Fortuna, San Carlos, Alajuela",
        "Tamarindo, Guanacaste",
        "Turrialba, Cartago",
        "Golfito, Puntarenas"
    )

    private val locationCoordinates = mapOf(
        "Orotina, Alajuela" to Pair(9.9114, -84.5236),
        "San José Centro, San José" to Pair(9.9281, -84.0907),
        "Alajuela Centro, Alajuela" to Pair(10.0163, -84.2116),
        "Cartago Centro, Cartago" to Pair(9.8644, -83.9194),
        "Heredia Centro, Heredia" to Pair(9.9989, -84.1199),
        "Puntarenas Centro, Puntarenas" to Pair(9.9763, -84.8384),
        "Esparza, Puntarenas" to Pair(9.9928, -84.6661),
        "San Ramón, Alajuela" to Pair(10.0877, -84.4697),
        "Atenas, Alajuela" to Pair(9.9783, -84.3789),
        "Liberia, Guanacaste" to Pair(10.6350, -85.4377),
        "Limón Centro, Limón" to Pair(9.9907, -83.0360),
        "Jacó, Garabito, Puntarenas" to Pair(9.6150, -84.6297),
        "Pérez Zeledón, San José" to Pair(9.3733, -83.7028),
        "Escazú, San José" to Pair(9.9189, -84.1394),
        "Santa Ana, San José" to Pair(9.9325, -84.1828),
        "Belén, Heredia" to Pair(9.9794, -84.1783),
        "La Fortuna, San Carlos, Alajuela" to Pair(10.4709, -84.6453),
        "Tamarindo, Guanacaste" to Pair(10.2994, -85.8402),
        "Turrialba, Cartago" to Pair(9.9047, -83.6835),
        "Golfito, Puntarenas" to Pair(8.6389, -83.1656),
        "Orotina (Mi ubicación actual)" to Pair(9.9114, -84.5236)
    )

    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_location)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupList()
        setupListeners()
    }

    private fun initViews() {
        txtSearch = findViewById(R.id.txtSearch_Location)
        btnSearch = findViewById(R.id.btnSearch_Location)
        tvSelectedLocation = findViewById(R.id.tvSelectedLocation_Location)
        lvLocations = findViewById(R.id.lvLocations_Location)
        btnConfirm = findViewById(R.id.btnConfirm_Location)
        imgMyLocation = findViewById(R.id.imgMyLocation_Location)
    }

    private fun setupList() {
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            locationList
        )
        lvLocations.adapter = adapter
        lvLocations.choiceMode = ListView.CHOICE_MODE_SINGLE

        val initialLocation = intent.getStringExtra(Utils.EXTRA_SELECTED_LOCATION)
        if (!initialLocation.isNullOrBlank()) {
            selectedLocation = initialLocation
            tvSelectedLocation.text = getString(R.string.label_selected_location, selectedLocation)
            val index = locationList.indexOf(initialLocation)
            if (index != -1) {
                lvLocations.setItemChecked(index, true)
            }
        }
    }

    private fun setupListeners() {
        val btnBack = findViewById<ImageButton>(R.id.btnBack_Location)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu_Location)
        val btnZoomIn = findViewById<Button>(R.id.btnZoomIn_Location)
        val btnZoomOut = findViewById<Button>(R.id.btnZoomOut_Location)

        btnBack.setOnClickListener {
            finish()
        }

        btnMenu.setOnClickListener { view ->
            Utils.showMainMenu(this, view)
        }

        lvLocations.onItemClickListener = AdapterView.OnItemClickListener { parent, _, position, _ ->
            val item = parent.getItemAtPosition(position) as String
            selectedLocation = item
            tvSelectedLocation.text = getString(R.string.label_selected_location, selectedLocation)
        }

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnSearch.setOnClickListener {
            val query = txtSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                adapter.filter.filter(query)
            }
        }

        imgMyLocation.setOnClickListener {
            selectedLocation = "Orotina (Mi ubicación actual)"
            tvSelectedLocation.text = getString(R.string.label_selected_location, selectedLocation)
            Toast.makeText(this, getString(R.string.msg_my_location_orotina), Toast.LENGTH_SHORT).show()
        }

        btnZoomIn.setOnClickListener {
            Toast.makeText(this, getString(R.string.msg_zoom_in), Toast.LENGTH_SHORT).show()
        }

        btnZoomOut.setOnClickListener {
            Toast.makeText(this, getString(R.string.msg_zoom_out), Toast.LENGTH_SHORT).show()
        }

        btnConfirm.setOnClickListener {
            if (selectedLocation.isBlank()) {
                val searchInput = txtSearch.text.toString().trim()
                if (searchInput.isNotEmpty()) {
                    selectedLocation = searchInput
                } else {
                    Toast.makeText(this, getString(R.string.msg_select_location_required), Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val coords = locationCoordinates[selectedLocation] ?: Pair(Utils.DEFAULT_LATITUDE, Utils.DEFAULT_LONGITUDE)
            val resultIntent = Intent()
            resultIntent.putExtra(Utils.EXTRA_SELECTED_LOCATION, selectedLocation)
            resultIntent.putExtra(Utils.EXTRA_LATITUDE, coords.first)
            resultIntent.putExtra(Utils.EXTRA_LONGITUDE, coords.second)
            setResult(RESULT_OK, resultIntent)

            Toast.makeText(
                this,
                getString(R.string.msg_location_confirmed),
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }
}