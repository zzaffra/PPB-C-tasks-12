package com.example.aplikasiloginuser.data.repository

import com.example.aplikasiloginuser.data.database.UserDao
import com.example.aplikasiloginuser.model.UserEntity

class UserRepository(private val userDao: UserDao) {
    suspend fun insertUser(user: UserEntity) = userDao.insertUser(user)
    suspend fun login(username: String, password: String) = userDao.login(username, password)
    suspend fun getUserByUsername(username: String) = userDao.getUserByUsername(username)
}
