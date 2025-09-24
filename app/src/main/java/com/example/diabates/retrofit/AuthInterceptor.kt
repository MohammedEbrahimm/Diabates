package com.example.diabates.retrofit

import android.content.Context
import com.example.diabates.room.UserPreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val context: Context
) : Interceptor {
    @Inject
    lateinit var userPreferences: UserPreferences

    override fun intercept(chain: Interceptor.Chain): Response {

        val token = userPreferences.getToken()

        val requestBuilder = chain.request().newBuilder()
        token?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        return chain.proceed(requestBuilder.build())
    }
}