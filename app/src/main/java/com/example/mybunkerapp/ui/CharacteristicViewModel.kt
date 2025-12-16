package com.example.mybunkerapp.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.*
import com.example.mybunkerapp.data.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.concurrent.thread

class CharacteristicViewModel(application: Application) : AndroidViewModel(application) {
    private val sharedPreferences: SharedPreferences
    private val gson = Gson()
    private val characteristicsLiveData = MutableLiveData<List<Characteristic>>()
    
    init {
        sharedPreferences = application.getSharedPreferences("bunker_prefs", Context.MODE_PRIVATE)
        
        thread {
            val characteristics = loadCharacteristics()
            if (characteristics.isEmpty()) {
                val newCharacteristics = generateInitialCharacteristics()
                saveCharacteristics(newCharacteristics)
                characteristicsLiveData.postValue(newCharacteristics)
            } else {
                characteristicsLiveData.postValue(characteristics)
            }
        }
    }
    
    val allCharacteristics: LiveData<List<Characteristic>> = characteristicsLiveData
    
    fun updateCharacteristic(characteristic: Characteristic) {
        thread {
            val currentList = characteristicsLiveData.value?.toMutableList() ?: mutableListOf()
            val index = currentList.indexOfFirst { it.id == characteristic.id }
            if (index != -1) {
                currentList[index] = characteristic
                characteristicsLiveData.postValue(currentList)
                saveCharacteristics(currentList)
            }
        }
    }
    
    fun regenerateCharacteristics() {
        thread {
            val newCharacteristics = generateInitialCharacteristics()
            characteristicsLiveData.postValue(newCharacteristics)
            saveCharacteristics(newCharacteristics)
        }
    }
    
    private fun generateBioData(): String {
        return """
            • Пол: ${GameData.genders.random()}
            • Возраст: ${GameData.ages.random()}
            • Рост: ${GameData.heights.random()}
            • Вес: ${GameData.weights.random()}
            • Национальность: ${GameData.nationalities.random()}
            • Глаза: ${GameData.eyeColors.random()}
            • Волосы: ${GameData.hairColors.random()}
        """.trimIndent()
    }
    
    private fun generateHealthData(): String {
        val chronic = GameData.chronicDiseases.random()
        val disability = GameData.disabilities.random()
        val allergy = GameData.allergies.random()
        
        // Фильтруем только не-"нет" значения
        val healthItems = mutableListOf<String>()
        
        if (chronic != "Нет") {
            healthItems.add("• Хронические: $chronic")
        }
        
        // Проверяем, нужно ли показывать инвалидность
        if (disability != "Нет") {
            // Убираем дублирование "инвалидность: инвалидность"
            val displayDisability = if (disability == "Инвалидность") {
                "Инвалидность"
            } else {
                disability
            }
            healthItems.add("• Инвалидность: $displayDisability")
        }
        
        if (allergy != "Нет") {
            healthItems.add("• Аллергии: $allergy")
        }
        
        // Если все "Нет" - пишем "Идеально здоров"
        return if (healthItems.isEmpty()) {
            "• Идеально здоров"
        } else {
            healthItems.joinToString("\n")
        }
    }
    
    private fun generatePsychologyData(): String {
        return """
            • Фобия: ${GameData.phobias.random()}
            • Хобби: ${GameData.hobbies.random()}
            • Черта: ${GameData.personalityTraits.random()}
            • Навык: ${GameData.specialSkills.random()}
        """.trimIndent()
    }
    
    private fun generateSocialData(): String {
        return """
            • Образование: ${GameData.educationLevels.random()}
            • Семья: ${GameData.maritalStatuses.random()}
            • Дети: ${GameData.childrenOptions.random()}
            • Религия: ${GameData.religions.random()}
            • Привычки: ${GameData.habits.random()}
        """.trimIndent()
    }
    
    private fun generateBaggageData(): String {
        return GameData.baggageItems.random()
    }
    
    private fun generateRandomProfession(): String {
        return GameData.professions.random()
    }
    
    private fun saveCharacteristics(characteristics: List<Characteristic>) {
        val json = gson.toJson(characteristics)
        sharedPreferences.edit().putString("characteristics", json).apply()
    }
    
    private fun loadCharacteristics(): List<Characteristic> {
        return try {
            val json = sharedPreferences.getString("characteristics", null)
            if (json != null) {
                val type = object : TypeToken<List<Characteristic>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun generateInitialCharacteristics(): List<Characteristic> {
        return try {
            listOf(
                Characteristic(1, "Биология", generateBioData(), Category.BIO),
                Characteristic(2, "Профессия", generateRandomProfession(), Category.PROFESSION),
                Characteristic(3, "Здоровье", generateHealthData(), Category.HEALTH),
                Characteristic(4, "Психология", generatePsychologyData(), Category.PSYCHOLOGY),
                Characteristic(5, "Социальное", generateSocialData(), Category.SOCIAL),
                Characteristic(6, "Багаж", generateBaggageData(), Category.BAGGAGE)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}