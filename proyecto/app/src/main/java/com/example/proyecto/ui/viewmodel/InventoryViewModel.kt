package com.example.proyecto.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.data.repository.MedicineRepository
import kotlinx.coroutines.launch

class InventoryViewModel : ViewModel() {
    private val repo = MedicineRepository()
    private val _medicines = MutableLiveData<List<Medicine>>()
    val medicines: LiveData<List<Medicine>> = _medicines
    private val _operationResult = MutableLiveData<Result<Boolean>>()
    val operationResult: LiveData<Result<Boolean>> = _operationResult

    fun loadMedicines() {
        viewModelScope.launch {
            try {
                val medicines = repo.getMedicamentos()
                _medicines.value = medicines
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                val response = repo.addMedicine(medicine)
                if (response.success) {
                    loadMedicines()
                    _operationResult.value = Result.success(true)
                } else {
                    _operationResult.value = Result.failure(Exception(response.message ?: "Error"))
                }
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                val response = repo.updateMedicine(medicine)
                if (response.success) {
                    loadMedicines()
                    _operationResult.value = Result.success(true)
                } else {
                    _operationResult.value = Result.failure(Exception(response.message ?: "Error"))
                }
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun deleteMedicine(id: Int) {
        viewModelScope.launch {
            try {
                val response = repo.deleteMedicine(id)
                if (response.success) {
                    loadMedicines()
                    _operationResult.value = Result.success(true)
                } else {
                    _operationResult.value = Result.failure(Exception(response.message ?: "Error"))
                }
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }
}