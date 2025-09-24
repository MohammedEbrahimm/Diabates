package com.example.diabates.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [BasicUserInformation::class],version=6, exportSchema = false)
@TypeConverters(UserTypeConverter::class)
abstract class UserDatabase: RoomDatabase() {
    abstract fun userDao():UserDao



}