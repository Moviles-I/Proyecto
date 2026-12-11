package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getReports(): Flow<List<Report>>
    fun searchReports(query: String): Flow<List<Report>>
    fun filterReports(category: Category?, status: Status?): Flow<List<Report>>
    suspend fun getReportById(id: Int): Report?
    suspend fun saveReport(report: Report)
    suspend fun updateReport(report: Report)
    suspend fun deleteReport(id: Int)
    suspend fun getNextId(): Int
}