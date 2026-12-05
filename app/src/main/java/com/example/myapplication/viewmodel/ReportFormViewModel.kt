package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.myapplication.data.db.SQLiteDataRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository
import com.example.myapplication.util.Utils

class ReportFormViewModel : ViewModel() {

    private var repository: ReportRepository? = null

    var photoUri: String = ""
    var latitude: Double = 0.0
    var longitude: Double = 0.0
    var editingReport: Report? = null

    fun init(context: Context) {
        repository = SQLiteDataRepository.getInstance(context)
    }

    fun loadReport(context: Context, id: Int) {
        init(context)
        val report = repository?.getReportById(id)
        if (report != null) {
            editingReport = report
            photoUri = report.photoUri
            latitude = report.latitude
            longitude = report.longitude
        }
    }

    fun searchReportByIdOrTitle(context: Context, query: String): Report? {
        init(context)
        val id = query.toIntOrNull()
        if (id != null) {
            val report = repository?.getReportById(id)
            if (report != null) {
                editingReport = report
                return report
            }
        }
        val results = repository?.searchReports(query)
        val found = results?.firstOrNull()
        if (found != null) {
            editingReport = found
        }
        return found
    }

    fun isFormValid(title: String, description: String): Boolean {
        return title.isNotBlank() && description.isNotBlank()
    }

    fun saveReport(
        context: Context,
        title: String,
        description: String,
        category: Category,
        status: Status,
        location: String,
        evidenceDescription: String
    ) {
        init(context)
        val old = editingReport

        if (old == null) {
            val newReport = Report(
                title = title,
                description = description,
                category = category,
                status = status,
                photoUri = photoUri,
                location = location,
                evidenceDescription = evidenceDescription,
                latitude = latitude,
                longitude = longitude,
                date = Utils.getCurrentDate()
            )
            repository?.saveReport(newReport)
        } else {
            val updated = old.copy(
                title = title,
                description = description,
                category = category,
                status = status,
                photoUri = photoUri,
                location = location,
                evidenceDescription = evidenceDescription,
                latitude = latitude,
                longitude = longitude
            )
            repository?.updateReport(updated)
        }
    }

    fun deleteReport(context: Context, id: Int) {
        init(context)
        repository?.deleteReport(id)
    }
}