package com.example.myapplication.data.memory

import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class MemoryDataRepository : ReportRepository {

    companion object {
        private val memoryList = mutableListOf<Report>()
        private var nextId = 1
    }

    override fun getReports(): Flow<List<Report>> {
        return flowOf(memoryList.toList())
    }

    override fun searchReports(query: String): Flow<List<Report>> {
        val filtered = memoryList.filter { it.title.contains(query, ignoreCase = true) || it.id.toString() == query }
        return flowOf(filtered)
    }

    override fun filterReports(category: Category?, status: Status?): Flow<List<Report>> {
        var list = memoryList.toList()
        if (category != null) {
            list = list.filter { it.category == category }
        }
        if (status != null) {
            list = list.filter { it.status == status }
        }
        return flowOf(list)
    }

    override suspend fun getReportById(id: Int): Report? {
        return memoryList.find { it.id == id }
    }

    override suspend fun saveReport(report: Report) {
        val newReport = report.copy(id = nextId)
        nextId++
        memoryList.add(newReport)
    }

    override suspend fun updateReport(report: Report) {
        val index = memoryList.indexOfFirst { it.id == report.id }
        if (index != -1) {
            memoryList[index] = report
        }
    }

    override suspend fun deleteReport(id: Int) {
        memoryList.removeAll { it.id == id }
    }

    override suspend fun getNextId(): Int {
        return nextId
    }
}