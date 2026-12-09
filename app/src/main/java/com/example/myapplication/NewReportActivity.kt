package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.data.db.SQLiteDataRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.util.Utils
import com.example.myapplication.viewmodel.ReportFormViewModel

class NewReportActivity : AppCompatActivity() {

    private lateinit var tvFormTitle: TextView
    private lateinit var etSearchIdOrTitle: EditText
    private lateinit var btnSearchForm: Button
    private lateinit var etProblemTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerFormCategory: Spinner
    private lateinit var spinnerFormStatus: Spinner
    private lateinit var etLocation: EditText
    private lateinit var btnSelectLocation: Button
    private lateinit var etEvidenceDescription: EditText
    private lateinit var btnDelete: Button
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private var isEditMode: Boolean = false
    private lateinit var reportFormViewModel: ReportFormViewModel

    private val locationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val selectedLocation = result.data?.getStringExtra(Utils.EXTRA_SELECTED_LOCATION)
            val lat = result.data?.getDoubleExtra(Utils.EXTRA_LATITUDE, Utils.DEFAULT_LATITUDE) ?: Utils.DEFAULT_LATITUDE
            val lon = result.data?.getDoubleExtra(Utils.EXTRA_LONGITUDE, Utils.DEFAULT_LONGITUDE) ?: Utils.DEFAULT_LONGITUDE
            if (!selectedLocation.isNullOrBlank()) {
                etLocation.setText(selectedLocation)
                reportFormViewModel.latitude = lat
                reportFormViewModel.longitude = lon
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_report)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        reportFormViewModel = ReportFormViewModel()
        reportFormViewModel.init(this)

        initViews()
        setupSpinners()
        setupListeners()

        val reportId = intent.getIntExtra(Utils.EXTRA_REPORT_ID, -1)
        if (reportId != -1) {
            loadReportForEdit(reportId)
        }
    }

    private fun initViews() {
        tvFormTitle = findViewById(R.id.tvFormTitle)
        etSearchIdOrTitle = findViewById(R.id.etSearchIdOrTitle)
        btnSearchForm = findViewById(R.id.btnSearchForm)
        etProblemTitle = findViewById(R.id.etProblemTitle)
        etDescription = findViewById(R.id.etDescription)
        spinnerFormCategory = findViewById(R.id.spinnerFormCategory)
        spinnerFormStatus = findViewById(R.id.spinnerFormStatus)
        etLocation = findViewById(R.id.etLocation)
        btnSelectLocation = findViewById(R.id.btnSelectLocation)
        etEvidenceDescription = findViewById(R.id.etEvidenceDescription)
        btnDelete = findViewById(R.id.btnDelete)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
    }

    private fun setupSpinners() {
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            Category.entries.toTypedArray()
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFormCategory.adapter = categoryAdapter

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            Status.entries.toTypedArray()
        )
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFormStatus.adapter = statusAdapter
    }

    private fun setupListeners() {
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)

        btnBack.setOnClickListener {
            finish()
        }

        btnMenu.setOnClickListener { view ->
            Utils.showMainMenu(this, view)
        }

        btnSelectLocation.setOnClickListener {
            val intent = Intent(this, LocationActivity::class.java)
            intent.putExtra(Utils.EXTRA_SELECTED_LOCATION, etLocation.text.toString())
            locationLauncher.launch(intent)
        }

        btnSearchForm.setOnClickListener {
            performSearch()
        }

        btnSave.setOnClickListener {
            saveReport()
        }

        btnDelete.setOnClickListener {
            deleteReport()
        }

        btnCancel.setOnClickListener {
            cleanScreen()
            finish()
        }
    }

    private fun performSearch() {
        val query = etSearchIdOrTitle.text.toString().trim()
        if (query.isBlank()) {
            Toast.makeText(this, getString(R.string.msg_id_required), Toast.LENGTH_LONG).show()
            return
        }

        val report = reportFormViewModel.searchReportByIdOrTitle(this, query)
        if (report != null) {
            populateForm(report)
        } else {
            Toast.makeText(this, getString(R.string.msg_data_not_found), Toast.LENGTH_LONG).show()
        }
    }

    private fun loadReportForEdit(id: Int) {
        reportFormViewModel.loadReport(this, id)
        val report = reportFormViewModel.editingReport
        if (report != null) {
            populateForm(report)
        }
    }

    private fun populateForm(report: Report) {
        isEditMode = true
        tvFormTitle.text = getString(R.string.title_edit_report) + " (ID: " + report.id + ")"
        etSearchIdOrTitle.setText(report.id.toString())
        etProblemTitle.setText(report.title)
        etDescription.setText(report.description)
        spinnerFormCategory.setSelection(report.category.ordinal)
        spinnerFormStatus.setSelection(report.status.ordinal)
        etLocation.setText(report.location)
        etEvidenceDescription.setText(report.evidenceDescription)
        btnDelete.visibility = View.VISIBLE
    }

    private fun cleanScreen() {
        isEditMode = false
        reportFormViewModel.editingReport = null
        val nextId = SQLiteDataRepository.getInstance(this).getNextId()
        tvFormTitle.text = getString(R.string.title_new_report) + " (ID: " + nextId + ")"
        etSearchIdOrTitle.setText("")
        etProblemTitle.setText("")
        etDescription.setText("")
        spinnerFormCategory.setSelection(0)
        spinnerFormStatus.setSelection(0)
        etLocation.setText("")
        etEvidenceDescription.setText("")
        btnDelete.visibility = View.GONE
    }

    private fun isValidationData(): Boolean {
        var isValid = true
        val title = etProblemTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (title.isBlank()) {
            etProblemTitle.error = getString(R.string.msg_incomplete_data)
            isValid = false
        }
        if (description.isBlank()) {
            etDescription.error = getString(R.string.msg_incomplete_data)
            isValid = false
        }
        return isValid
    }

    private fun saveReport() {
        if (!isValidationData()) {
            Toast.makeText(this, getString(R.string.msg_incomplete_data), Toast.LENGTH_LONG).show()
            return
        }

        if (isEditMode) {
            showUpdateDialog()
        } else {
            executeSave()
        }
    }

    private fun executeSave() {
        val title = etProblemTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val category = spinnerFormCategory.selectedItem as Category
        val status = spinnerFormStatus.selectedItem as Status
        val location = etLocation.text.toString().trim()
        val evidenceDesc = etEvidenceDescription.text.toString().trim()

        reportFormViewModel.saveReport(
            context = this,
            title = title,
            description = description,
            category = category,
            status = status,
            location = location,
            evidenceDescription = evidenceDesc
        )

        val message = if (isEditMode) {
            getString(R.string.msg_updated_success)
        } else {
            getString(R.string.msg_saved_success)
        }

        cleanScreen()
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private fun showUpdateDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_title_update))
            .setMessage(getString(R.string.dialog_msg_update))
            .setPositiveButton(getString(R.string.btn_yes)) { _, _ ->
                executeSave()
            }
            .setNegativeButton(getString(R.string.btn_no), null)
            .show()
    }

    private fun deleteReport() {
        val report = reportFormViewModel.editingReport
        if (report != null) {
            showDeleteDialog(report.id)
        }
    }

    private fun showDeleteDialog(id: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_title_delete))
            .setMessage(getString(R.string.dialog_msg_delete))
            .setPositiveButton(getString(R.string.btn_yes)) { _, _ ->
                reportFormViewModel.deleteReport(this, id)
                cleanScreen()
                Toast.makeText(this, getString(R.string.msg_deleted_success), Toast.LENGTH_LONG).show()
                finish()
            }
            .setNegativeButton(getString(R.string.btn_no), null)
            .show()
    }
}