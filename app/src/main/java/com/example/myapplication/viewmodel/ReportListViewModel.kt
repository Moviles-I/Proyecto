package com.example.myapplication.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.ReportRoomRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ReportListViewModel : ViewModel() {

    private var repository: ReportRepository? = null

    private val _reports = MutableLiveData<List<Report>>()
    val reports: LiveData<List<Report>> = _reports

    private var filterJob: Job? = null

    fun init(context: Context) {
        if (repository == null) {
            val database = AppDatabase.getDatabase(context)
            repository = ReportRoomRepository(database.reportDao())
        }
    }

    fun loadReports(
        context: Context,
        query: String,
        categoryFilter: Category?,
        statusFilter: Status?
    ) {
        init(context)
        val repo = repository ?: return

        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            val flow = if (query.isNotBlank()) {
                repo.searchReports(query)
            } else {
                repo.filterReports(categoryFilter, statusFilter)
            }

            flow.collectLatest { list ->
                val filtered = list.filter { report ->
                    (categoryFilter == null || report.category == categoryFilter) &&
                            (statusFilter == null || report.status == statusFilter)
                }
                _reports.value = filtered
            }
        }
    }
}