package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.UserDao
import com.esgi.a4alandroidgroupe16.data.local.UserEntity

class AuthRepository(
    private val userDao: UserDao
) {
    suspend fun register(
        email: String,
        password: String,
    ): Long? {
        val uid = userDao.insert(
            UserEntity(
                email = email,
                password = password
            )
        )

        return if (uid == -1L) null else uid
    }

    suspend fun login(
        email: String,
        password: String
    ): Long? {
        val user = userDao.findByEmail(email) ?: return null

        return if (password == user.password) user.id else null
    }
}
