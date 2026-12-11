package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.ReportRoomRepository
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.repository.ReportRepository
import kotlinx.coroutines.launch

class ReportDetailViewModel(
    private var repository: ReportRepository? = null
) : ViewModel() {

    fun initRepository(context: Context) {
        if (repository == null) {
            val database = AppDatabase.getDatabase(context)
            repository = ReportRoomRepository(database.reportDao())
        }
    }

    fun getReportById(context: Context, id: Int, onResult: (Report?) -> Unit) {
        initRepository(context)
        viewModelScope.launch {
            val report = repository?.getReportById(id)
            onResult(report)
        }
    }

    fun saveReport(context: Context, report: Report, onComplete: (() -> Unit)? = null) {
        initRepository(context)
        viewModelScope.launch {
            repository?.saveReport(report)
            onComplete?.invoke()
        }
    }

    fun updateReport(context: Context, report: Report, onComplete: (() -> Unit)? = null) {
        initRepository(context)
        viewModelScope.launch {
            repository?.updateReport(report)
            onComplete?.invoke()
        }
    }

    fun removeReport(context: Context, id: Int, onComplete: (() -> Unit)? = null) {
        initRepository(context)
        viewModelScope.launch {
            repository?.deleteReport(id)
            onComplete?.invoke()
        }
    }
}