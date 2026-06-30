package com.example.funnyclock.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.funnyclock.R
import com.example.funnyclock.data.ImageLibrary
import com.example.funnyclock.data.SavedImage
import com.example.funnyclock.databinding.ItemImageBinding

/**
 * Horizontal gallery of saved center images, followed by an "add" tile.
 * Tap an image to make it active, long-press to delete, tap "add" to create one.
 */
class ImageAdapter(
    private val onSelect: (SavedImage) -> Unit,
    private val onAdd: () -> Unit,
    private val onDelete: (SavedImage) -> Unit
) : RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    private val items = mutableListOf<SavedImage>()
    private var activeId: String? = null

    fun submit(images: List<SavedImage>, activeImageId: String?) {
        items.clear()
        items.addAll(images)
        activeId = activeImageId
        notifyDataSetChanged()
    }

    inner class ImageViewHolder(val binding: ItemImageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemImageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ImageViewHolder(binding)
    }

    // The last position is the "add" tile.
    override fun getItemCount(): Int = items.size + 1

    private fun isAddTile(position: Int) = position == items.size

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val context = holder.binding.root.context
        val primary = ContextCompat.getColor(context, R.color.purple_500)
        val density = context.resources.displayMetrics.density

        if (isAddTile(position)) {
            holder.binding.thumb.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            holder.binding.thumb.setImageResource(R.drawable.ic_add)
            holder.binding.thumb.setColorFilter(primary)
            holder.binding.card.strokeWidth = (1 * density).toInt()
            holder.binding.card.setStrokeColor(primary)
            holder.binding.imageName.text = context.getString(R.string.add_image)
            holder.binding.root.alpha = 1f
            holder.binding.root.setOnClickListener { onAdd() }
            holder.binding.root.setOnLongClickListener(null)
            return
        }

        val image = items[position]
        holder.binding.thumb.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
        holder.binding.thumb.clearColorFilter()
        holder.binding.thumb.setImageBitmap(ImageLibrary.load(context, image.id))
        holder.binding.imageName.text = image.name

        val isActive = image.id == activeId
        holder.binding.card.strokeWidth = if (isActive) (3 * density).toInt() else 0
        holder.binding.card.setStrokeColor(if (isActive) primary else Color.TRANSPARENT)
        holder.binding.root.alpha = if (isActive) 1f else 0.6f

        holder.binding.root.setOnClickListener { onSelect(image) }
        holder.binding.root.setOnLongClickListener {
            onDelete(image)
            true
        }
    }
}
