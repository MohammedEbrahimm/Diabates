package com.example.diabates.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
@Dao
interface UserDao {

    /* @Insert
    suspend fun insertMeal(meal: Meal)

    @Update
    suspend fun update(meal: Meal)*/
    // we can use this two functions in one function as following
    @Insert(onConflict = OnConflictStrategy.REPLACE) // if you try to add a meal is already exists the room is updated the table  by this command instead of add new meal
    // so we will command this two functions and keep the upsert only
    suspend fun upsert(basicUserInformation: BasicUserInformation)

    @Delete()
    suspend fun delete(basicUserInformation: BasicUserInformation)

    @Query("SELECT * FROM user_table")
    fun getAllUsers(): LiveData<List<BasicUserInformation>>

    @Query("SELECT * FROM user_table WHERE patient_id = :id LIMIT 1")
    suspend fun getUserByPatientId(id: Int): BasicUserInformation?
}