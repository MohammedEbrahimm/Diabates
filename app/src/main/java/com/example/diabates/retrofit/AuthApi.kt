package com.example.diabates.retrofit

import com.example.diabates.data.CGMResponse
import com.example.diabates.data.DayMealPlanResponse
import com.example.diabates.data.LoginRequest
import com.example.diabates.data.LoginResponse
import com.example.diabates.data.ManualMealInput
import com.example.diabates.data.ManualRiskResponse
import com.example.diabates.data.NewRecordRequest
import com.example.diabates.data.NewRecordResponse
import com.example.diabates.data.NewRegisterRequest
import com.example.diabates.data.NewRegisterResponse
import com.example.diabates.data.TypeRequest
import com.example.diabates.data.TypeResponse
import com.example.diabates.data.UserConstantsRequest
import com.example.diabates.data.UserConstantsResponse
import com.example.diabates.data.UserProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT


interface AuthApi {


    @POST("auth/register")
    suspend fun registerUser(@Body request: NewRegisterRequest): Response<NewRegisterResponse>


    @POST("auth/login")
    suspend fun loginUser(@Body loginRequest: LoginRequest): Response<LoginResponse>


    @POST("records")
    suspend fun createRecord(
        @Body request: NewRecordRequest,
        @Header("Authorization") token: String
    ): Response<NewRecordResponse>

    // Step 1 - Update User Constants
    @PUT("User")
    suspend fun updateUserConstants(
        @Body userConstants: UserConstantsRequest,
        @Header("Authorization") token: String
    ): Response<UserConstantsResponse>


    @POST("DiabetesType")
    suspend fun diabetesType(
        @Body typeRequest: TypeRequest,
        @Header("Authorization") token: String

    ): Response<TypeResponse>

    @GET("auth/me")
    suspend fun getUserProfile(
        @Header("Authorization") token: String
    ): UserProfileResponse

    @GET("CGM")
    suspend fun getCGMData(
        @Header("Authorization") token: String
    ): Response<CGMResponse>

    @GET("meals")
    suspend fun getWeeklyMealPlan(
        @Header("Authorization") token: String
    ): Response<Map<String, DayMealPlanResponse>>

    @POST("GlucosePredictionmanual")
    suspend fun predictManualRisk(
        @Body mealInput: ManualMealInput,
        @Header("Authorization") token: String
    ): Response<ManualRiskResponse>

}