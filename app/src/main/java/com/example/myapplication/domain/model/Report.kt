package com.example.myapplication.domain.model

data class Report(
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: Category,
    val status: Status = Status.PENDIENTE,
    val photoUri: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val date: String = "",
    val location: String = "",
    val evidenceDescription: String = ""
)