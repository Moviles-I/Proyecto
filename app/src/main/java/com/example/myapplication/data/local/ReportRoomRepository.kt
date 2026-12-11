package com.example.myapplication.data.local

import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReportRoomRepository(private val reportDao: ReportDao) : ReportRepository {

    override fun getReports(): Flow<List<Report>> {
        return reportDao.getAllReports().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchReports(query: String): Flow<List<Report>> {
        return reportDao.searchReports(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getReportById(id: Int): Report? {
        return reportDao.getReportById(id)?.toDomain()
    }

    override suspend fun saveReport(report: Report) {
        reportDao.insertReport(report.toEntity())
    }

    override suspend fun updateReport(report: Report) {
        reportDao.updateReport(report.toEntity())
    }

    override suspend fun deleteReport(id: Int) {
        reportDao.deleteReportById(id)
    }

    override fun filterReports(category: Category?, status: Status?): Flow<List<Report>> {
        return reportDao.getAllReports().map { entities ->
            entities.map { it.toDomain() }.filter { report ->
                (category == null || report.category == category) &&
                        (status == null || report.status == status)
            }
        }
    }

    override suspend fun getNextId(): Int {
        return 0
    }
}