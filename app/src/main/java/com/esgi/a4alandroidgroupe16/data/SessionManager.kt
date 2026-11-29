package com.esgi.a4alandroidgroupe16.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager {
    private val _userId = MutableStateFlow<Long?>(null)
    val userId = _userId.asStateFlow()

    fun login(userId: Long){
        _userId.value = userId
    }

    fun logout(){
        _userId.value = null
    }
}