package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.api.RetrofitInstance
import com.example.proyecto.data.model.Medicine
import kotlinx.coroutines.launch

class CatalogViewModel : ViewModel() {
    private val _medicines = MutableLiveData<List<Medicine>>()
    val medicines: LiveData<List<Medicine>> = _medicines

    private val _filteredMedicines = MutableLiveData<List<Medicine>>()
    val filteredMedicines: LiveData<List<Medicine>> = _filteredMedicines

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadMedicines()
    }

    fun loadMedicines() {
        viewModelScope.launch {
            _isLoading.value = true
            val list = try {
                RetrofitInstance.api.getMedicamentos()  // Usar getMedicamentos()
            } catch (e: Exception) {
                emptyList()
            }
            _medicines.value = list
            _filteredMedicines.value = list
            _isLoading.value = false
        }
    }

    fun search(query: String) {
        val current = _medicines.value ?: return
        _filteredMedicines.value = if (query.isBlank()) current
        else current.filter {
            it.nombre.contains(query, ignoreCase = true) ||
                    it.categoria.contains(query, ignoreCase = true)
        }
    }

    fun filterByCategory(category: String) {
        val current = _medicines.value ?: return
        _filteredMedicines.value = if (category == "Todo") current
        else current.filter { it.categoria == category }
    }
}