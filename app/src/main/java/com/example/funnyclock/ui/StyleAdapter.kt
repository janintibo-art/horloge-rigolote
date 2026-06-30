package com.example.funnyclock.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.funnyclock.clock.ClockStyle
import com.example.funnyclock.databinding.ItemStyleBinding

/**
 * Horizontal list of clock styles, each shown as a small live preview.
 */
class StyleAdapter(
    private val styles: List<ClockStyle>,
    private val onClick: (ClockStyle) -> Unit
) : RecyclerView.Adapter<StyleAdapter.StyleViewHolder>() {

    private var selectedId: String? = null

    fun setSelected(id: String?) {
        selectedId = id
        notifyDataSetChanged()
    }

    inner class StyleViewHolder(val binding: ItemStyleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StyleViewHolder {
        val binding = ItemStyleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StyleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StyleViewHolder, position: Int) {
        val style = styles[position]
        holder.binding.miniClock.style = style
        holder.binding.miniClock.showSeconds = false
        holder.binding.styleName.text = style.displayName
        holder.binding.root.alpha = if (style.id == selectedId) 1f else 0.6f
        holder.binding.root.setOnClickListener { onClick(style) }
    }

    override fun getItemCount(): Int = styles.size
}
