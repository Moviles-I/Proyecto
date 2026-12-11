package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.domain.model.Status
import com.example.myapplication.util.Utils
import com.example.myapplication.viewmodel.ReportDetailViewModel

class ReportDetailActivity : AppCompatActivity() {

    private lateinit var tvReportTitle: TextView
    private lateinit var tvCategoryDate: TextView
    private lateinit var btnStatus: Button
    private lateinit var tvDescription: TextView
    private lateinit var tvLocationValue: TextView
    private lateinit var tvLatValue: TextView
    private lateinit var tvLonValue: TextView
    private var reportId: Int = -1

    private lateinit var reportDetailViewModel: ReportDetailViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        reportDetailViewModel = ReportDetailViewModel()
        reportDetailViewModel.initRepository(this)

        tvReportTitle = findViewById(R.id.tvReportTitle_ReportDetail)
        tvCategoryDate = findViewById(R.id.tvCategoryDate_ReportDetail)
        btnStatus = findViewById(R.id.btnStatus_ReportDetail)
        tvDescription = findViewById(R.id.tvDescription_ReportDetail)
        tvLocationValue = findViewById(R.id.tvLocationValue_ReportDetail)
        tvLatValue = findViewById(R.id.tvLatValue_ReportDetail)
        tvLonValue = findViewById(R.id.tvLonValue_ReportDetail)

        val btnEdit = findViewById<Button>(R.id.btnEdit_ReportDetail)
        val btnDelete = findViewById<Button>(R.id.btnDelete_ReportDetail)
        val btnBack = findViewById<ImageButton>(R.id.btnBack_ReportDetail)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu_ReportDetail)

        btnBack.setOnClickListener {
            finish()
        }

        btnMenu.setOnClickListener { view ->
            Utils.showMainMenu(this, view)
        }
        reportId = intent.getIntExtra(Utils.EXTRA_REPORT_ID, -1)

        btnEdit.setOnClickListener {
            val intent = Intent(this, NewReportActivity::class.java).apply {
                putExtra(Utils.EXTRA_REPORT_ID, reportId)
            }
            startActivity(intent)
        }

        btnDelete.setOnClickListener {
            Utils.showDialogCondition(
                this,
                getString(R.string.msg_confirm_delete)
            ) { deleteReport() }
        }
    }

    override fun onResume() {
        super.onResume()
        showReport()
    }

    private fun showReport() {
        reportDetailViewModel.getReportById(this, reportId) { report ->
            if (report == null) {
                Toast.makeText(
                    this,
                    getString(R.string.msg_data_not_found),
                    Toast.LENGTH_LONG
                ).show()
                finish()
                return@getReportById
            }

            tvReportTitle.text = "ID #" + report.id + " - " + report.title
            tvCategoryDate.text = getString(R.string.label_category) + ": " + report.category.name + " " + report.date
            if (report.status == Status.PENDING) {
                btnStatus.text = getString(R.string.status_pending)
            } else {
                btnStatus.text = getString(R.string.status_processed)
            }
            tvDescription.text = report.description

            val locationStr = if (report.location.isNotBlank()) report.location else "Orotina, Alajuela"
            tvLocationValue.text = locationStr

            val latVal = if (report.latitude != 0.0) report.latitude else Utils.DEFAULT_LATITUDE
            val lonVal = if (report.longitude != 0.0) report.longitude else Utils.DEFAULT_LONGITUDE
            tvLatValue.text = latVal.toString()
            tvLonValue.text = lonVal.toString()
        }
    }

    private fun deleteReport() {
        reportDetailViewModel.removeReport(this, reportId) {
            Toast.makeText(
                this,
                getString(R.string.msg_deleted_success),
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }
}