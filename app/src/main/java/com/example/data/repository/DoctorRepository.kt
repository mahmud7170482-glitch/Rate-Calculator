package com.example.data.repository

import com.example.data.database.Doctor
import com.example.data.database.DoctorDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DoctorRepository(private val doctorDao: DoctorDao) {
    val allDoctors: Flow<List<Doctor>> = doctorDao.getAllDoctors()

    suspend fun insert(doctor: Doctor): Long {
        return doctorDao.insertDoctor(doctor)
    }

    suspend fun insertAll(doctors: List<Doctor>) {
        doctorDao.insertAll(doctors)
    }

    suspend fun delete(doctor: Doctor) {
        doctorDao.deleteDoctor(doctor)
    }

    suspend fun deleteAll() {
        doctorDao.deleteAll()
    }

    suspend fun populateIfEmpty() {
        // Collect first list of doctors
        val list = allDoctors.first()
        if (list.isEmpty()) {
            val defaultDoctors = listOf(
                // --- Medicare Setup ---
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Mohammad Shahidulla Shamol",
                    specialty = "Medicine",
                    regularProducts = "Domin, Beltas, Shelcal"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Mahmudul Hasan",
                    specialty = "Dentist",
                    regularProducts = "Pregaba, Finix"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Golam Mostofa",
                    specialty = "ENT",
                    regularProducts = "Beltas"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Umme Atia",
                    specialty = "Derma",
                    regularProducts = "Firmvit, Beltas, Sertacon VS"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Md. Shafikul Islam",
                    specialty = "Neuro",
                    regularProducts = "Pregaba, Finix, Shelcal"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "2",
                    name = "Dr. Mohammad Ullah Shimul",
                    specialty = "Ortho",
                    regularProducts = "Pregaba",
                    hasServiceAgreement = true,
                    serviceValue = "2.5 Lac",
                    serviceProducts = "Clavusef, Pregaba"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "3",
                    name = "Dr. Aminul Islam",
                    specialty = "Gas+Med",
                    regularProducts = "Finix"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "3",
                    name = "Dr. Mahfuz Alam Khan Ratul",
                    specialty = "Ped Sur"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "3",
                    name = "Dr. Israt Jahan Sharna",
                    specialty = "Gynae",
                    regularProducts = "Sertacon VS, Shelcal"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "3",
                    name = "Dr. Mahmud Hasan Tamin",
                    specialty = "Urology"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "3",
                    name = "Dr. S M Sharif Uddin Pathan",
                    specialty = "Cardio",
                    regularProducts = "Finix",
                    hasServiceAgreement = true,
                    serviceValue = "3 Lac",
                    serviceProducts = "Finix, Ceftid, Pase"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "5",
                    name = "Dr. Sohel Rana Khan",
                    specialty = "Nep+Med"
                ),
                Doctor(
                    setupType = "Medicare",
                    floor = "5",
                    name = "Dr. Fahim Foysal Kallal",
                    specialty = "Surgery",
                    regularProducts = "Pregaba, Domin"
                ),

                // --- Pranto Setup ---
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Md. Sazzad Hossain Dipu",
                    specialty = "Ortho",
                    regularProducts = "Pregaba, Finix"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Md. Jonaid Hasan Fahad",
                    specialty = "Cardio",
                    regularProducts = "Pregaba, Domin, Shelcal"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3 / Rm 515",
                    name = "Dr. Sayed Hasanul Islam Akash",
                    specialty = "Nephro",
                    regularProducts = "Pregaba",
                    hasServiceAgreement = true,
                    serviceValue = "1 Lac",
                    serviceProducts = "Pregaba, Sanbur"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Mohammad Anamul Haque Sohel",
                    specialty = "Surgery",
                    regularProducts = "Pregaba, Domin"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Prof. Mohammad Habibullah",
                    specialty = "Eye",
                    regularProducts = "Clamox, Domin"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Md. Emran Hossain",
                    specialty = "Neu+Med",
                    regularProducts = "Pregaba",
                    hasServiceAgreement = true,
                    serviceValue = "2.5 Lac",
                    serviceProducts = "Pregaba, Clavusef"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Md. Asraful Alam",
                    specialty = "ENT",
                    regularProducts = "Finix, Beltas",
                    hasServiceAgreement = true,
                    serviceValue = "1 Lac",
                    serviceProducts = "Clavusef"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3",
                    name = "Dr. Md. Kamal Hossain",
                    specialty = "Neu+Sur",
                    regularProducts = "Ometid, Clamox"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 3 / Rm 501",
                    name = "Dr. Ummel Oyara Khan Chowdhury",
                    specialty = "Gynae",
                    regularProducts = "Sertacon VS, Shelcal"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Prof. Gonopoti Aditto",
                    specialty = "Cardio",
                    regularProducts = "Pregaba, Domin, Shelcal"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Nazrul Islam",
                    specialty = "Derma",
                    regularProducts = "Firmvit, Beltas"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Md. Asraf Hossain Bulbul",
                    specialty = "Medicine",
                    regularProducts = "Finix, Firmvit",
                    hasServiceAgreement = true,
                    serviceValue = "1 Lac",
                    serviceProducts = "Finix (Gift Card)"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Mithun Kumar Baksi",
                    specialty = "Surgery",
                    regularProducts = "Pregaba, Domin - Gift"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Prof. Nasir Uddin",
                    specialty = "Ortho",
                    regularProducts = "Pregaba, UCB, Finix",
                    hasServiceAgreement = true,
                    serviceValue = "1.5 Lac",
                    serviceProducts = "Pregaba, UCB, Myelin"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Arif Uddin Sumon",
                    specialty = "Gas+Med",
                    regularProducts = "Ralfate, Domin, Rifagut",
                    hasServiceAgreement = true,
                    serviceValue = "1 Lac",
                    serviceProducts = "Sanbur"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Debasis Biswas Palash",
                    specialty = "Medicine",
                    regularProducts = "Finix, Relfate, Domin",
                    hasServiceAgreement = true,
                    serviceValue = "1 Lac",
                    serviceProducts = "Finix"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 4",
                    name = "Dr. Shakila Taskin",
                    specialty = "Pedia",
                    regularProducts = "Finix, Domin, Beltas"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 5",
                    name = "Dr. Prof. Md. Jomshed Alam",
                    specialty = "Pedia",
                    regularProducts = "Finix, Domin, Beltas"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 5 / Rm 404",
                    name = "Dr. Muhammad Kabir Hasan Pervez",
                    specialty = "Psychia",
                    regularProducts = "Domin, Rifagut, Finix"
                ),
                Doctor(
                    setupType = "Pranto",
                    floor = "Fl 5",
                    name = "Dr. Sukla De Joya",
                    specialty = "Gynae",
                    regularProducts = "Sertacon VS, Shelcal"
                ),

                // --- Pranto Unit 1 Setup ---
                Doctor(
                    setupType = "PrantoUnit1",
                    floor = "Fl 3 / Rm 504",
                    name = "Dr. Md. Emdad Ullah Khan",
                    specialty = "Medicine",
                    regularProducts = "Finix, Relfate, Domin",
                    hasServiceAgreement = true,
                    serviceValue = "1.5 Lac",
                    serviceProducts = "Finix, Clavusef"
                )
            )
            doctorDao.insertAll(defaultDoctors)
        }
    }
}
