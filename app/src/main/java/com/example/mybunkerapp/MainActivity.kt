package com.example.mybunkerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mybunkerapp.databinding.ActivityMainBinding
import com.example.mybunkerapp.ui.CharacteristicAdapter
import com.example.mybunkerapp.ui.CharacteristicViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: CharacteristicViewModel
    private lateinit var adapter: CharacteristicAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Настройка ViewModel
        viewModel = ViewModelProvider(this).get(CharacteristicViewModel::class.java)
        
        // Настройка адаптера с передачей высоты карточки
        adapter = CharacteristicAdapter(
            onItemClick = { characteristic ->
                val updatedCharacteristic = characteristic.copy(isRevealed = !characteristic.isRevealed)
                viewModel.updateCharacteristic(updatedCharacteristic)
            },
            context = this
        )
        
        // GridLayout с 3 колонками
        val layoutManager = GridLayoutManager(this, 3)
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = adapter
        binding.recyclerView.itemAnimator = null
        
        // После измерения View устанавливаем высоту карточек
        binding.root.post {
            // Доступная высота = высота RecyclerView
            val availableHeight = binding.recyclerView.height
            
            // Высота карточки = половина доступной высоты минус margin
            // (8dp margin: 4dp сверху + 4dp снизу)
            val marginPx = (8 * resources.displayMetrics.density).toInt()
            val cardHeight = (availableHeight / 2) - marginPx
            
            // Устанавливаем высоту карточек в адаптер
            adapter.setCardHeight(cardHeight)
        }
        
        // Наблюдение за данными
        viewModel.allCharacteristics.observe(this) { characteristics ->
            adapter.setCharacteristics(characteristics)
        }
        
        // Обработка кнопки обновления
        binding.refreshButton.setOnClickListener {
            viewModel.regenerateCharacteristics()
        }
    }
}