package com.sunrise.enterprise.data.models

data class Transaction(
    val id: String = "",
    val date: String = "",
    val amount: Double = 0.0,
    val type: String = "",
    val category: String = "",
    val site_id: String = "",
    val employer_id: String? = null,
    val item: String? = null,
    val description: String? = null,
    val status: String = "pending"
)

data class TransactionCreate(
    val amount: Double,
    val type: String,
    val category: String,
    val site_id: String,
    val employer_id: String? = null,
    val item: String? = null,
    val description: String? = null
)

data class Site(
    val id: String = "",
    val name: String = "",
    val total_in: Double = 0.0,
    val total_out: Double = 0.0,
    val balance: Double = 0.0
)

data class Employer(
    val id: String = "",
    val name: String = "",
    val work_type: String = "",
    val phone: String? = null,
    val total_paid: Double = 0.0
)

data class TodaySummary(
    val today_in: Double = 0.0,
    val today_out: Double = 0.0,
    val balance: Double = 0.0
)

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val role: String
)

data class CreateResponse(
    val id: String,
    val status: String? = null
)