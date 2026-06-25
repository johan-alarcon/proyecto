package com.example.proyecto.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.api.RetrofitInstance
import com.example.proyecto.data.api.SimpleResponse  // ← Importante
import com.example.proyecto.data.model.Medicine
import com.example.proyecto.data.repository.MedicineRepository
import com.example.proyecto.utils.imageToMultipart
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

class InventoryViewModel : ViewModel() {
    private val repo = MedicineRepository()
    private val _medicines = MutableLiveData<List<Medicine>>()
    val medicines: LiveData<List<Medicine>> = _medicines

    private val _operationResult = MutableLiveData<Result<Boolean>?>()
    val operationResult: LiveData<Result<Boolean>?> = _operationResult

    init {
        loadMedicines()
    }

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

    // ==================== MÉTODOS SIN IMAGEN ====================
    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            try {
                val response: SimpleResponse = repo.addMedicine(medicine)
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
                val response: SimpleResponse = repo.updateMedicine(medicine)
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
                val response: SimpleResponse = repo.deleteMedicine(id)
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

    // ==================== MÉTODOS CON IMAGEN ====================
    fun addMedicineWithImage(medicine: Medicine, imageUri: Uri?, context: Context) {
        viewModelScope.launch {
            try {
                val nombre = medicine.nombre.toRequestBody("text/plain".toMediaTypeOrNull())
                val categoria = medicine.categoria.toRequestBody("text/plain".toMediaTypeOrNull())
                val precio = medicine.precio.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val stock = medicine.stock.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val fecha = medicine.fecha_vencimiento.toRequestBody("text/plain".toMediaTypeOrNull())
                val desc = medicine.descripcion.toRequestBody("text/plain".toMediaTypeOrNull())
                val costo = medicine.costo_adquisicion?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
                val imagenPart = imageUri?.let { imageToMultipart(it, context) }

                val response: SimpleResponse = RetrofitInstance.api.addMedicineWithImage(
                    nombre, categoria, precio, stock, fecha, desc, costo, imagenPart
                )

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

    fun updateMedicineWithImage(medicine: Medicine, imageUri: Uri?, context: Context) {
        viewModelScope.launch {
            try {
                val method = "PUT".toRequestBody("text/plain".toMediaTypeOrNull())
                val id = medicine.id.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val nombre = medicine.nombre.toRequestBody("text/plain".toMediaTypeOrNull())
                val categoria = medicine.categoria.toRequestBody("text/plain".toMediaTypeOrNull())
                val precio = medicine.precio.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val stock = medicine.stock.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                val fecha = medicine.fecha_vencimiento.toRequestBody("text/plain".toMediaTypeOrNull())
                val desc = medicine.descripcion.toRequestBody("text/plain".toMediaTypeOrNull())
                val costo = medicine.costo_adquisicion?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
                val imagenExistente = medicine.imagen?.toRequestBody("text/plain".toMediaTypeOrNull())
                val imagenPart = imageUri?.let { imageToMultipart(it, context) }

                val response: SimpleResponse = RetrofitInstance.api.updateMedicineWithImage(
                    method, id, nombre, categoria, precio, stock, fecha, desc, costo, imagenExistente, imagenPart
                )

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

    fun clearOperationResult() {
        _operationResult.value = null
    }
}