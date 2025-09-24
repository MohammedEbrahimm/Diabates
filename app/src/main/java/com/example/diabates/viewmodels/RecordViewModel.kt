package com.example.diabates.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.diabates.room.BasicUserInformation
import com.example.diabates.room.UserDao
import com.example.diabates.room.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class RecordViewModel @Inject constructor(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    fun insertUserData(basicUserInformation: BasicUserInformation) {
        viewModelScope.launch {
            userDao.upsert(basicUserInformation)
            basicUserInformation.patient_id?.let { userPreferences.saveUserId(it) }
        }
    }

    fun getUserById(patientId: Int, onResult: (BasicUserInformation?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = userDao.getUserByPatientId(patientId)
            withContext(Dispatchers.Main){
                onResult(user)
            }
        }
    }
}