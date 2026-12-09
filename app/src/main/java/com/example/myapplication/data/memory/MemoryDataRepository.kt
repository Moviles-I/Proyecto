package com.example.myapplication.data.memory

import com.example.myapplication.data.db.SQLiteDataRepository
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository

class MemoryDataRepository : ReportRepository {

    companion object {
        private val memoryList = mutableListOf<Report>()
        private var nextId = 1
    }

    override fun getReports(): List<Report> {
        if (SQLiteDataRepository.hasInstance()) {
            return SQLiteDataRepository.getInstance().getReports()
        }
        return memoryList
    }

    override fun getReportById(id: Int): Report? {
        if (SQLiteDataRepository.hasInstance()) {
            return SQLiteDataRepository.getInstance().getReportById(id)
        }
        return memoryList.find { it.id == id }
    }

    override fun saveReport(report: Report) {
        if (SQLiteDataRepository.hasInstance()) {
            SQLiteDataRepository.getInstance().saveReport(report)
            return
        }
        val newReport = report.copy(id = nextId)
        nextId++
        memoryList.add(newReport)
    }

    override fun updateReport(report: Report) {
        if (SQLiteDataRepository.hasInstance()) {
            SQLiteDataRepository.getInstance().updateReport(report)
            return
        }
        val index = memoryList.indexOfFirst { it.id == report.id }
        if (index != -1) {
            memoryList[index] = report
        }
    }

    override fun deleteReport(id: Int) {
        if (SQLiteDataRepository.hasInstance()) {
            SQLiteDataRepository.getInstance().deleteReport(id)
            return
        }
        memoryList.removeAll { it.id == id }
    }

    override fun searchReports(query: String): List<Report> {
        if (SQLiteDataRepository.hasInstance()) {
            return SQLiteDataRepository.getInstance().searchReports(query)
        }
        return memoryList.filter { it.title.contains(query, ignoreCase = true) || it.id.toString() == query }
    }

    override fun filterReports(category: Category?, status: Status?): List<Report> {
        if (SQLiteDataRepository.hasInstance()) {
            return SQLiteDataRepository.getInstance().filterReports(category, status)
        }
        var list = memoryList.toList()
        if (category != null) {
            list = list.filter { it.category == category }
        }
        if (status != null) {
            list = list.filter { it.status == status }
        }
        return list
    }

    override fun getNextId(): Int {
        if (SQLiteDataRepository.hasInstance()) {
            return SQLiteDataRepository.getInstance().getNextId()
        }
        var maxId = 0
        for (r in memoryList) {
            if (r.id > maxId) {
                maxId = r.id
            }
        }
        return maxId + 1
    }
}