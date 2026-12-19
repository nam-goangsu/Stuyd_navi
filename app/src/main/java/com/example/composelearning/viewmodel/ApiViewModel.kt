package com.example.composelearning.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.data.api.ApiRepository
import com.example.composelearning.data.api.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ApiViewModel : ViewModel() {
    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadData(postId: Int = 1) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _post.value = ApiRepository.api.getPost(postId)
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "알 수 없는 통신 오류"
            } finally {
                _loading.value = false
            }
        }
    }
}
