package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.ReportRoomRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository
import com.example.myapplication.util.Utils
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ReportFormViewModel : ViewModel() {

    private var repository: ReportRepository? = null

    var photoUri: String = ""
    var latitude: Double = 0.0
    var longitude: Double = 0.0
    var editingReport: Report? = null

    fun init(context: Context) {
        if (repository == null) {
            val database = AppDatabase.getDatabase(context)
            repository = ReportRoomRepository(database.reportDao())
        }
    }

    fun loadReport(context: Context, id: Int, onResult: (Report?) -> Unit) {
        init(context)
        viewModelScope.launch {
            val report = repository?.getReportById(id)
            if (report != null) {
                editingReport = report
                photoUri = report.photoUri
                latitude = report.latitude
                longitude = report.longitude
            }
            onResult(report)
        }
    }

    fun searchReportByIdOrTitle(context: Context, query: String, onResult: (Report?) -> Unit) {
        init(context)
        viewModelScope.launch {
            val id = query.toIntOrNull()
            if (id != null) {
                val report = repository?.getReportById(id)
                if (report != null) {
                    editingReport = report
                    onResult(report)
                    return@launch
                }
            }
            val results = repository?.searchReports(query)?.firstOrNull()
            val found = results?.firstOrNull()
            if (found != null) {
                editingReport = found
            }
            onResult(found)
        }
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
        evidenceDescription: String,
        onComplete: () -> Unit
    ) {
        init(context)
        viewModelScope.launch {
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
            onComplete()
        }
    }

    fun deleteReport(context: Context, id: Int, onComplete: () -> Unit) {
        init(context)
        viewModelScope.launch {
            repository?.deleteReport(id)
            onComplete()
        }
    }
}