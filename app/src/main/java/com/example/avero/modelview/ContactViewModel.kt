package com.example.avero.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avero.model.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch

class ContactViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val usersRef = db.collection("users")

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    init {
        searchQuery
            .debounce(600)
            .onEach { query ->
                val q = query.trim()
                if (q.length >= 6) {
                    _isSearching.value = true
                    searchExact(q)
                    _isSearching.value = false
                } else {
                    _searchResults.value = emptyList()
                }
            }
            .launchIn(viewModelScope)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private suspend fun searchExact(input: String) {
        try {
            val results = mutableSetOf<User>()

            // 1. Nếu là email → tìm trực tiếp
            if (input.contains("@")) {
                val emailQuery = usersRef
                    .whereEqualTo("email", input.lowercase())
                    .limit(5)
                    .get().await()

                emailQuery.documents.forEach { doc ->
                    doc.toObject(User::class.java)?.let {
                        results.add(it.copy(uid = doc.id))
                    }
                }
            }

            // 2. Nếu là số điện thoại → chuẩn hóa về +84
            val normalizedPhone = normalizeToInternational(input)
            if (normalizedPhone != null) {
                val phoneQuery = usersRef
                    .whereEqualTo("phone", normalizedPhone)
                    .limit(5)
                    .get().await()

                phoneQuery.documents.forEach { doc ->
                    doc.toObject(User::class.java)?.let {
                        results.add(it.copy(uid = doc.id))
                    }
                }
            }

            _searchResults.value = results.toList()
        } catch (e: Exception) {
            _searchResults.value = emptyList()
        }
    }

    // Hàm chuẩn hóa mọi định dạng về +84
    private fun normalizeToInternational(input: String): String? {
        val digits = input.replace("\\D".toRegex(), "") // chỉ giữ số

        return when {
            digits.startsWith("84") && digits.length == 11 -> "+$digits"
            digits.startsWith("0") && digits.length == 10 -> "+84${digits.substring(1)}"
            digits.startsWith("84") && digits.length == 11 -> "+$digits"
            digits.length == 9 -> "+849${digits}" // hiếm, nhưng vẫn hỗ trợ
            digits.length == 10 && !digits.startsWith("0") -> "+84$digits"
            else -> null
        }
    }
}