package com.example.diabates.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.diabates.data.CGMData
import com.example.diabates.data.DayMealPlanResponse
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
import com.example.diabates.utill.AuthRepository
import com.example.diabates.utill.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {

    private val _registerState = MutableLiveData<Resource<NewRegisterResponse>>()
    val registerState: LiveData<Resource<NewRegisterResponse>> = _registerState


    private val _loginState = MutableSharedFlow<Resource<LoginResponse>>()
    val loginState = _loginState.asSharedFlow()

    private val _updateConstantsResult = MutableLiveData<Resource<UserConstantsResponse>>()
    val updateConstantsResult: LiveData<Resource<UserConstantsResponse>> = _updateConstantsResult

    private val _recordResult = MutableLiveData<Resource<NewRecordResponse>>()
    val recordResult: LiveData<Resource<NewRecordResponse>> = _recordResult
    private val _typeResult = MutableLiveData<Resource<TypeResponse>>()
    val typeResult: LiveData<Resource<TypeResponse>> = _typeResult

    private val _userProfileResult = MutableLiveData<Resource<UserProfileResponse>>()
    val userProfileResult: LiveData<Resource<UserProfileResponse>> get() = _userProfileResult

    private val _cgmResult = MutableLiveData<Resource<CGMData>>()
    val cgmResult: LiveData<Resource<CGMData>> = _cgmResult

    private val _mealPlanResponse = MutableLiveData<Resource<Map<String, DayMealPlanResponse>>>()
    val mealPlanResponse: LiveData<Resource<Map<String, DayMealPlanResponse>>> = _mealPlanResponse

    private val _manualRiskResult = MutableLiveData<Resource<ManualRiskResponse>>()
    val manualRiskResult: LiveData<Resource<ManualRiskResponse>> get() = _manualRiskResult

    fun predictManualRisk(input: ManualMealInput, token: String) {
        viewModelScope.launch {
            _manualRiskResult.postValue(Resource.Loading())
            _manualRiskResult.postValue(repository.predictManualRisk(input, token))
        }
    }

    fun getWeeklyMealPlan(token: String) {
        _mealPlanResponse.value = Resource.Loading()
        viewModelScope.launch {
            val result = repository.getWeeklyMealPlan(token)
            _mealPlanResponse.value = result
        }
    }

    fun fetchCGMData(token: String) {
        viewModelScope.launch {
            _cgmResult.postValue(Resource.Loading())
            _cgmResult.postValue(repository.getCGMData(token))
        }
    }



    fun getUserProfile(token: String) {
        viewModelScope.launch {
            _userProfileResult.postValue(Resource.Loading())
            try {
                val response = repository.getUserProfile(token)
                _userProfileResult.postValue(Resource.Success(response))
            } catch (e: Exception) {
                _userProfileResult.postValue(Resource.Error(e.message ?: "Unknown error"))
            }
        }
    }

    fun diabetesType(typeRequest: TypeRequest, token: String){
        viewModelScope.launch {
            _typeResult.postValue(Resource.Loading())

            val response = repository.detectType(typeRequest,token)
            _typeResult.postValue(response)
        }
    }


    fun updateUserConstants(userConstantsRequest: UserConstantsRequest,token:String) {
        viewModelScope.launch {
            _updateConstantsResult.postValue(Resource.Loading())

            val response = repository.updateUserConstants(userConstantsRequest,token)
            _updateConstantsResult.postValue(response)
        }
    }

    fun createRecord(request: NewRecordRequest,token: String) {


        viewModelScope.launch {
            _recordResult.postValue(Resource.Loading())
            val result = repository.createRecord(request,token)
            _recordResult.postValue(result)
        }
    }



    fun registerUser(
        name: String,
        lastname: String,
        email: String,
        password: String,
        birthday: String,
        phone: String,
        gender:String
    ) {
        viewModelScope.launch {
            _registerState.value = Resource.Loading()
            _registerState.value =
                repository.registerUser(NewRegisterRequest(name,lastname,email, password, birthday, phone, gender))
        }
    }


    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            _loginState.emit(Resource.Loading())
            val result = repository.loginUser(email, password)
            _loginState.emit(result)
        }
    }






}




