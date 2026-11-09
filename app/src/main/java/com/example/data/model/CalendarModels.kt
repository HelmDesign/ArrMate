package com.example.data.model

data class CalendarReleaseItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateUtc: String,
    val formattedDate: String,
    val isMovie: Boolean,
    val monitored: Boolean,
    val hasFile: Boolean,
    val posterUrl: String?,
    val overview: String?
)
