package com.example.nammamela.data.model

data class Seat(
    val id: String = "",
    val row: String = "",
    val number: Int = 0,
    val status: String = "AVAILABLE",
    val bookedBy: String = "",
    val date: String = ""
)
