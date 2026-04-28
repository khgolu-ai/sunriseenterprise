package com.sunrise.enterprise.data.api

import com.sunrise.enterprise.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<LoginResponse>

    @GET("finance/")
    suspend fun getTransactions(
        @Query("site_id") siteId: String? = null
    ): Response<List<Transaction>>

    @GET("finance/pending")
    suspend fun getPendingTransactions(): Response<List<Transaction>>

    @POST("finance/")
    suspend fun createTransaction(
        @Body body: TransactionCreate
    ): Response<CreateResponse>

    @PATCH("finance/{id}/approve")
    suspend fun approveTransaction(
        @Path("id") id: String
    ): Response<Map<String, String>>

    @PATCH("finance/{id}/reject")
    suspend fun rejectTransaction(
        @Path("id") id: String
    ): Response<Map<String, String>>

    @GET("finance/summary/today")
    suspend fun getTodaySummary(
        @Query("site_id") siteId: String? = null
    ): Response<TodaySummary>

    @GET("sites/")
    suspend fun getSites(): Response<List<Site>>

    @GET("employers/")
    suspend fun getEmployers(): Response<List<Employer>>
}