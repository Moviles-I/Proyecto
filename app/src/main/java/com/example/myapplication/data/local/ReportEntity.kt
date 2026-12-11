package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.Category
import com.example.myapplication.domain.model.Report
import com.example.myapplication.domain.model.Status

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: Category,
    val status: Status,
    val photoUri: String,
    val latitude: Double,
    val longitude: Double,
    val date: String,
    val location: String,
    val evidenceDescription: String
)

fun ReportEntity.toDomain(): Report {
    return Report(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        date = date,
        location = location,
        evidenceDescription = evidenceDescription
    )
}

fun Report.toEntity(): ReportEntity {
    return ReportEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        date = date,
        location = location,
        evidenceDescription = evidenceDescription
    )
}