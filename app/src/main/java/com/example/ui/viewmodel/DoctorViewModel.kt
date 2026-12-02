package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.Doctor
import com.example.data.repository.DoctorRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

data class AddDoctorState(
    val id: Long = 0,
    val name: String = "",
    val floor: String = "",
    val specialty: String = "",
    val regularProducts: String = "",
    val hasServiceAgreement: Boolean = false,
    val serviceValue: String = "",
    val serviceProducts: String = ""
)

data class DoctorUiState(
    val searchQuery: String = "",
    val selectedSetupType: String = "Medicare", // "Medicare", "Pranto", "PrantoUnit1"
    val isAddDoctorOpen: Boolean = false,
    val addDoctorState: AddDoctorState = AddDoctorState()
)

class DoctorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DoctorRepository

    private val _uiState = MutableStateFlow(DoctorUiState())
    val uiState: StateFlow<DoctorUiState> = _uiState.asStateFlow()

    private val _allDoctors = MutableStateFlow<List<Doctor>>(emptyList())

    init {
        val doctorDao = AppDatabase.getDatabase(application).doctorDao()
        repository = DoctorRepository(doctorDao)
        
        // Initial setup and population
        viewModelScope.launch {
            repository.populateIfEmpty()
            repository.allDoctors.collect { doctors ->
                _allDoctors.value = doctors
            }
        }
    }

    // List of doctors that are filtered by selected Setup Type and the Search Query
    val filteredDoctors: StateFlow<List<Doctor>> = combine(
        _allDoctors,
        _uiState.map { it.selectedSetupType }.distinctUntilChanged(),
        _uiState.map { it.searchQuery }.distinctUntilChanged()
    ) { doctors, setupType, query ->
        doctors.filter { doc ->
            doc.setupType.equals(setupType, ignoreCase = true) &&
                    (query.isBlank() || doc.name.contains(query, ignoreCase = true) || doc.specialty.contains(query, ignoreCase = true))
        }
    } // Convert to state flow
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSetupTypeChange(type: String) {
        _uiState.update { it.copy(selectedSetupType = type) }
    }

    fun setAddDoctorOpen(open: Boolean) {
        _uiState.update { 
            it.copy(
                isAddDoctorOpen = open,
                addDoctorState = if (open) AddDoctorState() else it.addDoctorState // Reset form on open
            ) 
        }
    }

    fun openEditDoctor(doctor: Doctor) {
        _uiState.update { 
            it.copy(
                isAddDoctorOpen = true,
                addDoctorState = AddDoctorState(
                    id = doctor.id,
                    name = doctor.name,
                    floor = doctor.floor,
                    specialty = doctor.specialty,
                    regularProducts = doctor.regularProducts,
                    hasServiceAgreement = doctor.hasServiceAgreement,
                    serviceValue = doctor.serviceValue,
                    serviceProducts = doctor.serviceProducts
                )
            ) 
        }
    }

    fun updateFormName(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(name = value)) }
    }

    fun updateFormFloor(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(floor = value)) }
    }

    fun updateFormSpecialty(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(specialty = value)) }
    }

    fun updateFormRegularProducts(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(regularProducts = value)) }
    }

    fun updateFormHasService(value: Boolean) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(hasServiceAgreement = value)) }
    }

    fun updateFormServiceValue(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(serviceValue = value)) }
    }

    fun updateFormServiceProducts(value: String) {
        _uiState.update { it.copy(addDoctorState = it.addDoctorState.copy(serviceProducts = value)) }
    }

    fun saveDoctor() {
        val form = _uiState.value.addDoctorState
        // Basic validation: name must not be blank
        if (form.name.isBlank()) return

        val newDoctor = Doctor(
            id = form.id,
            setupType = _uiState.value.selectedSetupType,
            floor = form.floor.ifBlank { "N/A" },
            name = form.name,
            specialty = form.specialty.ifBlank { "General" },
            regularProducts = form.regularProducts,
            hasServiceAgreement = form.hasServiceAgreement,
            serviceValue = if (form.hasServiceAgreement) form.serviceValue else "",
            serviceProducts = if (form.hasServiceAgreement) form.serviceProducts else ""
        )

        viewModelScope.launch {
            repository.insert(newDoctor)
            setAddDoctorOpen(false)
        }
    }

    fun deleteDoctor(doctor: Doctor) {
        viewModelScope.launch {
            repository.delete(doctor)
        }
    }

    // Import doctors from CSV Excel-formatted text
    fun importDoctorsFromCsv(csvText: String, onSuccess: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val list = withContext(Dispatchers.Default) {
                    DoctorCsvHelper.parseDoctorsFromCsv(csvText)
                }
                if (list.isEmpty()) {
                    onError("No valid doctors found in import file. Please check file structure.")
                    return@launch
                }
                repository.deleteAll()
                repository.insertAll(list)
                onSuccess(list.size)
            } catch (e: Exception) {
                onError("Failed to parse file: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    // Prepare doctors list for CSV Excel-formatted export
    fun getDoctorsForExport(onReady: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val allList = repository.allDoctors.first()
                val csvContent = withContext(Dispatchers.Default) {
                    DoctorCsvHelper.exportDoctorsToCsv(allList)
                }
                onReady(csvContent)
            } catch (e: Exception) {
                onReady("")
            }
        }
    }
}
