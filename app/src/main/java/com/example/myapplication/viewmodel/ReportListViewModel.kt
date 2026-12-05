package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myapplication.data.db.SQLiteDataRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository

class ReportListViewModel : ViewModel() {

    private var repository: ReportRepository? = null

    private val _reports = MutableLiveData<List<Report>>()
    val reports: LiveData<List<Report>> = _reports

    private fun init(context: Context) {
        if (repository == null) {
            repository = SQLiteDataRepository.getInstance(context)
        }
    }

    fun getReports(
        context: Context,
        query: String,
        categoryFilter: Category?,
        statusFilter: Status?
    ): List<Report> {
        init(context)
        val repo = repository ?: return emptyList()

        var list = if (query.isNotBlank()) {
            repo.searchReports(query)
        } else {
            repo.getReports()
        }

        if (categoryFilter != null) {
            list = list.filter { it.category == categoryFilter }
        }
        if (statusFilter != null) {
            list = list.filter { it.status == statusFilter }
        }

        _reports.value = list
        return list
    }
}