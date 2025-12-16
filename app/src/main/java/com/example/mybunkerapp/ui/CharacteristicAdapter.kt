package com.example.mybunkerapp.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mybunkerapp.R
import com.example.mybunkerapp.data.*
import com.example.mybunkerapp.databinding.ItemCharacteristicBinding

class CharacteristicAdapter(
    private val onItemClick: (Characteristic) -> Unit,
    private val context: Context
) : RecyclerView.Adapter<CharacteristicAdapter.CharacteristicViewHolder>() {

    private var characteristics = emptyList<Characteristic>()
    private var cardHeight: Int = 0
    
    private val displayOrder = listOf(
        Category.PROFESSION,
        Category.BIO,
        Category.HEALTH,
        Category.PSYCHOLOGY,
        Category.SOCIAL,
        Category.BAGGAGE
    )
    
    private val orderedCharacteristics: List<Characteristic>
        get() = characteristics.sortedBy { displayOrder.indexOf(it.category) }

    class CharacteristicViewHolder(
        private val binding: ItemCharacteristicBinding,
        private val onItemClick: (Characteristic) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(characteristic: Characteristic, cardHeight: Int) {
            // Устанавливаем фиксированную высоту карточки
            val layoutParams = binding.cardView.layoutParams
            layoutParams.height = cardHeight
            binding.cardView.layoutParams = layoutParams
            
            binding.titleText.text = characteristic.title
            
            if (characteristic.isRevealed) {
                binding.valueText.text = characteristic.value
                binding.valueText.alpha = 1f
                binding.valueText.textSize = 14f
            } else {
                binding.valueText.text = "????"
                binding.valueText.alpha = 0.5f
                binding.valueText.textSize = 20f
            }

            val colorResId = when (characteristic.category) {
                Category.PROFESSION -> R.color.category_profession
                Category.BIO -> R.color.category_bio
                Category.HEALTH -> R.color.category_health
                Category.PSYCHOLOGY -> R.color.category_psychology
                Category.SOCIAL -> R.color.category_social
                Category.BAGGAGE -> R.color.category_baggage
                else -> R.color.category_bio
            }
            
            binding.cardView.setCardBackgroundColor(
                ContextCompat.getColor(binding.root.context, colorResId)
            )

            binding.root.setOnClickListener {
                onItemClick(characteristic)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacteristicViewHolder {
        val binding = ItemCharacteristicBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CharacteristicViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: CharacteristicViewHolder, position: Int) {
        val characteristic = orderedCharacteristics[position]
        holder.bind(characteristic, cardHeight)
    }

    override fun getItemCount(): Int = characteristics.size

    fun setCharacteristics(newCharacteristics: List<Characteristic>) {
        characteristics = newCharacteristics
        notifyDataSetChanged()
    }
    
    fun setCardHeight(height: Int) {
        cardHeight = height
        notifyDataSetChanged()
    }
}