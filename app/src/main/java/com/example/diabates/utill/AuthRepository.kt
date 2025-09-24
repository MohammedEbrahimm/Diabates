package com.example.diabates.utill

import android.util.Log
import com.example.diabates.data.CGMData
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
import com.example.diabates.retrofit.AuthApi
import javax.inject.Inject
import javax.inject.Singleton
import com.example.diabates.data.UserConstantsRequest
import com.example.diabates.data.UserConstantsResponse
import com.example.diabates.data.UserProfileResponse


@Singleton
class AuthRepository @Inject constructor(private val authApi: AuthApi) {

    suspend fun registerUser(request: NewRegisterRequest): Resource<NewRegisterResponse> {
        return try {
            val response = authApi.registerUser(request)
            Log.d("API_RESPONSE", "Raw: ${response.errorBody()?.string()}")

            if (response.isSuccessful) { response.body()?.let {
                return Resource.Success(it)
            } ?: Resource.Error("Empty response body")

            } else {
                Resource.Error("Unexpected response: ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.message}")
        }
    }

    suspend fun predictManualRisk(input: ManualMealInput, token: String): Resource<ManualRiskResponse> {
        return try {
            val response = authApi.predictManualRisk(input, token)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun getWeeklyMealPlan(token: String): Resource<Map<String, DayMealPlanResponse>> {
        return try {
            val response = authApi.getWeeklyMealPlan(token)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }


    suspend fun loginUser(email: String, password: String): Resource<LoginResponse> {
        return try {
            val response = authApi.loginUser(LoginRequest(email, password))
            if (response.isSuccessful) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error("Login failed: ${response.errorBody()?.string()}")
            }
        } catch (e: Exception) {
            Resource.Error("Network Error: ${e.message}")
        }
    }
    suspend fun getUserProfile(token: String): UserProfileResponse {
        return authApi.getUserProfile(token)
    }
    suspend fun createRecord(request: NewRecordRequest , token:String): Resource<NewRecordResponse> {
        return try {
            val response = authApi.createRecord(request,token)
            if (response.isSuccessful) {
                response.body()?.let {
                    Resource.Success(response.body()!!)
                } ?: Resource.Error("Empty Response")
            } else {
                Resource.Error("Error: ${response.message()}")
            }
        } catch (e: Exception) {
            Resource.Error("Exception: ${e.localizedMessage}")
        }
    }

    suspend fun detectType(typeRequest: TypeRequest,token: String):Resource<TypeResponse>{
        return try {
            val response = authApi.diabetesType(typeRequest,token)
            if (response.isSuccessful && response.body() != null){
                Resource.Success(response.body()!!)
            }else{
                Resource.Error(response.message())
            }
        }catch (e:Exception){
            Resource.Error(e.message ?: "An unexpected error occured.")
        }
    }

    suspend fun getCGMData(token: String): Resource<CGMData> {
        return try {
            val response = authApi.getCGMData("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!.data)
            } else {
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unexpected error")
        }
    }




    suspend fun updateUserConstants(userConstantsRequest: UserConstantsRequest,token:String): Resource<UserConstantsResponse> {
        return try {
            val response = authApi.updateUserConstants(userConstantsRequest,token)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                Resource.Error(response.message())
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An unexpected error occurred.")
        }
    }




}
