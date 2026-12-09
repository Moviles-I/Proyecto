package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status

interface ReportRepository {
    fun getReports(): List<Report>
    fun getReportById(id: Int): Report?
    fun saveReport(report: Report)
    fun updateReport(report: Report)
    fun deleteReport(id: Int)
    fun searchReports(query: String): List<Report>
    fun filterReports(category: Category?, status: Status?): List<Report>
    fun getNextId(): Int
}