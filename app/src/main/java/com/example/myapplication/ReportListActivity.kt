package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.util.Utils
import com.example.myapplication.viewmodel.ReportListViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ReportListActivity : AppCompatActivity(), OnItemClickListener {

    private lateinit var reportListViewModel: ReportListViewModel
    private lateinit var etSearchReport: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerStatus: Spinner
    private lateinit var rvReports: RecyclerView
    private lateinit var fabAddReport: FloatingActionButton

    private lateinit var reportAdapter: ReportAdapter

    private var selectedCategory: Category? = null
    private var selectedStatus: Status? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es"))
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report_list)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        reportListViewModel = ReportListViewModel()
        reportListViewModel.init(this)

        initViews()
        setupSpinners()
        setupListeners()
        setupObservers()
    }

    private fun initViews() {
        etSearchReport = findViewById(R.id.etSearchReport)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        rvReports = findViewById(R.id.rvReports)
        fabAddReport = findViewById(R.id.fabAddReport)

        reportAdapter = ReportAdapter(emptyList(), this)
        rvReports.layoutManager = LinearLayoutManager(this)
        rvReports.adapter = reportAdapter
    }

    private fun setupObservers() {
        reportListViewModel.reports.observe(this) { reportsList ->
            reportAdapter.updateData(reportsList ?: emptyList())
        }
    }

    private fun setupSpinners() {
        val categoryOptions = mutableListOf(getString(R.string.filter_all_categories))
        categoryOptions.addAll(Category.entries.map { it.name })

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categoryOptions
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter

        val statusOptions = mutableListOf(getString(R.string.filter_all_statuses))
        statusOptions.addAll(Status.entries.map { it.name })

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusOptions
        )
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = statusAdapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategory = if (position == 0) null else Category.entries[position - 1]
                filterReports()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedStatus = if (position == 0) null else Status.entries[position - 1]
                filterReports()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupListeners() {
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        btnMenu.setOnClickListener { view ->
            Utils.showMainMenu(this, view)
        }

        etSearchReport.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterReports()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        fabAddReport.setOnClickListener {
            val intent = Intent(this, NewReportActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        filterReports()
    }

    private fun filterReports() {
        val query = etSearchReport.text.toString().trim()
        reportListViewModel.loadReports(this, query, selectedCategory, selectedStatus)
    }

    override fun onItemClick(report: Report) {
        val intent = Intent(this, ReportDetailActivity::class.java).apply {
            putExtra(Utils.EXTRA_REPORT_ID, report.id)
        }
        startActivity(intent)
    }
}