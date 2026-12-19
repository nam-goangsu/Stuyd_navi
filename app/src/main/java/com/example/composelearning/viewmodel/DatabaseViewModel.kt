package com.example.composelearning.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.data.database.AppDatabase
import com.example.composelearning.data.database.UserEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DatabaseViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).userDao()

    val users = dao.getAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun insert(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.insert(UserEntity(name = name.trim())) }
    }

    fun update(user: UserEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { dao.update(user.copy(name = newName.trim())) }
    }

    fun delete(user: UserEntity) {
        viewModelScope.launch { dao.delete(user) }
    }

    fun deleteAll() {
        viewModelScope.launch { dao.deleteAll() }
    }
}
