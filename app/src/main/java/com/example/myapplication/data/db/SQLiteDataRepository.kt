package com.example.myapplication.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status
import com.example.myapplication.domain.repository.ReportRepository

class SQLiteDataRepository(context: Context) : ReportRepository {

    private val dbHelper = DatabaseHelper(context.applicationContext)

    companion object {
        private var instance: SQLiteDataRepository? = null

        fun getInstance(context: Context? = null): SQLiteDataRepository {
            if (instance == null && context != null) {
                instance = SQLiteDataRepository(context.applicationContext)
            }
            return instance ?: throw IllegalStateException("Repository context not initialized")
        }

        fun hasInstance(): Boolean {
            return instance != null
        }
    }

    override fun getReports(): List<Report> {
        val reportsList = mutableListOf<Report>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_REPORTS,
            null,
            null,
            null,
            null,
            null,
            DatabaseHelper.COLUMN_ID + " DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                reportsList.add(cursorToReport(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return reportsList
    }

    override fun getReportById(id: Int): Report? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_REPORTS,
            null,
            DatabaseHelper.COLUMN_ID + " = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        var report: Report? = null
        if (cursor.moveToFirst()) {
            report = cursorToReport(cursor)
        }
        cursor.close()
        return report
    }

    override fun saveReport(report: Report) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_TITLE, report.title)
            put(DatabaseHelper.COLUMN_DESCRIPTION, report.description)
            put(DatabaseHelper.COLUMN_CATEGORY, report.category.name)
            put(DatabaseHelper.COLUMN_STATUS, report.status.name)
            put(DatabaseHelper.COLUMN_LOCATION, report.location)
            put(DatabaseHelper.COLUMN_EVIDENCE_DESCRIPTION, report.evidenceDescription)
            put(DatabaseHelper.COLUMN_LATITUDE, report.latitude)
            put(DatabaseHelper.COLUMN_LONGITUDE, report.longitude)
            put(DatabaseHelper.COLUMN_DATE, report.date)
        }
        db.insert(DatabaseHelper.TABLE_REPORTS, null, values)
    }

    override fun updateReport(report: Report) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_TITLE, report.title)
            put(DatabaseHelper.COLUMN_DESCRIPTION, report.description)
            put(DatabaseHelper.COLUMN_CATEGORY, report.category.name)
            put(DatabaseHelper.COLUMN_STATUS, report.status.name)
            put(DatabaseHelper.COLUMN_LOCATION, report.location)
            put(DatabaseHelper.COLUMN_EVIDENCE_DESCRIPTION, report.evidenceDescription)
            put(DatabaseHelper.COLUMN_LATITUDE, report.latitude)
            put(DatabaseHelper.COLUMN_LONGITUDE, report.longitude)
            put(DatabaseHelper.COLUMN_DATE, report.date)
        }
        db.update(
            DatabaseHelper.TABLE_REPORTS,
            values,
            DatabaseHelper.COLUMN_ID + " = ?",
            arrayOf(report.id.toString())
        )
    }

    override fun deleteReport(id: Int) {
        val db = dbHelper.writableDatabase
        db.delete(
            DatabaseHelper.TABLE_REPORTS,
            DatabaseHelper.COLUMN_ID + " = ?",
            arrayOf(id.toString())
        )
    }

    override fun searchReports(query: String): List<Report> {
        val reportsList = mutableListOf<Report>()
        if (query.isBlank()) {
            return getReports()
        }
        val db = dbHelper.readableDatabase
        val selection = DatabaseHelper.COLUMN_TITLE + " LIKE ? OR " + DatabaseHelper.COLUMN_ID + " LIKE ?"
        val selectionArgs = arrayOf("%$query%", "%$query%")
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_REPORTS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            DatabaseHelper.COLUMN_ID + " DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                reportsList.add(cursorToReport(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return reportsList
    }

    override fun filterReports(category: Category?, status: Status?): List<Report> {
        val reportsList = mutableListOf<Report>()
        val db = dbHelper.readableDatabase
        val selections = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (category != null) {
            selections.add(DatabaseHelper.COLUMN_CATEGORY + " = ?")
            selectionArgs.add(category.name)
        }
        if (status != null) {
            selections.add(DatabaseHelper.COLUMN_STATUS + " = ?")
            selectionArgs.add(status.name)
        }

        val selection = if (selections.isNotEmpty()) selections.joinToString(" AND ") else null
        val args = if (selectionArgs.isNotEmpty()) selectionArgs.toTypedArray() else null

        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_REPORTS,
            null,
            selection,
            args,
            null,
            null,
            DatabaseHelper.COLUMN_ID + " DESC"
        )
        if (cursor.moveToFirst()) {
            do {
                reportsList.add(cursorToReport(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return reportsList
    }

    private fun cursorToReport(cursor: Cursor): Report {
        val idIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)
        val titleIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE)
        val descriptionIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)
        val categoryIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)
        val statusIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS)
        val locationIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)
        val evidenceIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EVIDENCE_DESCRIPTION)
        val latitudeIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LATITUDE)
        val longitudeIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LONGITUDE)
        val dateIndex = cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)

        val categoryStr = cursor.getString(categoryIndex) ?: Category.VIALIDAD.name
        val statusStr = cursor.getString(statusIndex) ?: Status.PENDIENTE.name

        val category = try {
            Category.valueOf(categoryStr)
        } catch (e: Exception) {
            Category.VIALIDAD
        }

        val status = try {
            Status.valueOf(statusStr)
        } catch (e: Exception) {
            Status.PENDIENTE
        }

        return Report(
            id = cursor.getInt(idIndex),
            title = cursor.getString(titleIndex) ?: "",
            description = cursor.getString(descriptionIndex) ?: "",
            category = category,
            status = status,
            photoUri = "",
            latitude = cursor.getDouble(latitudeIndex),
            longitude = cursor.getDouble(longitudeIndex),
            date = cursor.getString(dateIndex) ?: "",
            location = cursor.getString(locationIndex) ?: "",
            evidenceDescription = cursor.getString(evidenceIndex) ?: ""
        )
    }

    override fun getNextId(): Int {
        val reports = getReports()
        var maxId = 0
        for (r in reports) {
            if (r.id > maxId) {
                maxId = r.id
            }
        }
        return maxId + 1
    }
}