package com.example.proyecto.data.repository

import com.example.proyecto.data.api.*
import com.example.proyecto.data.model.Medicine

class MedicineRepository {
    suspend fun getMedicamentos(): List<Medicine> = RetrofitInstance.api.getMedicamentos()
    suspend fun addMedicine(medicine: Medicine): SimpleResponse = RetrofitInstance.api.addMedicine(medicine)
    suspend fun updateMedicine(medicine: Medicine): SimpleResponse = RetrofitInstance.api.updateMedicine(medicine)
    suspend fun deleteMedicine(id: Int): SimpleResponse = RetrofitInstance.api.deleteMedicine(IdRequest(id))
}