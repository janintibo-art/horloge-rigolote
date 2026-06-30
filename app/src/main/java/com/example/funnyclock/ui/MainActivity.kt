package com.example.funnyclock.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.funnyclock.R
import com.example.funnyclock.clock.ClockStyles
import com.example.funnyclock.data.AppPrefs
import com.example.funnyclock.data.ImageLibrary
import com.example.funnyclock.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Home screen: a live clock preview, a horizontal list of styles, and a
 * gallery of saved center images (select / add / delete), plus a button to
 * the alarms screen.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var styleAdapter: StyleAdapter
    private lateinit var imageAdapter: ImageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        styleAdapter = StyleAdapter(ClockStyles.all) { style ->
            AppPrefs.setSelectedStyleId(this, style.id)
            binding.clock.style = style
            styleAdapter.setSelected(style.id)
        }
        binding.styleList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.styleList.adapter = styleAdapter

        imageAdapter = ImageAdapter(
            onSelect = { image ->
                AppPrefs.setActiveImageId(this, image.id)
                refreshGallery()
                refreshClock()
            },
            onAdd = {
                startActivity(Intent(this, FacePickerActivity::class.java))
            },
            onDelete = { image -> confirmDelete(image.id) }
        )
        binding.imageList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.imageList.adapter = imageAdapter

        binding.alarmsButton.setOnClickListener {
            startActivity(Intent(this, AlarmsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshGallery()
        refreshClock()
    }

    private fun confirmDelete(imageId: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_image_title)
            .setMessage(R.string.delete_image_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                ImageLibrary.delete(this, imageId)
                refreshGallery()
                refreshClock()
            }
            .show()
    }

    private fun refreshGallery() {
        imageAdapter.submit(ImageLibrary.all(this), AppPrefs.getActiveImageId(this))
    }

    private fun refreshClock() {
        val style = ClockStyles.byId(AppPrefs.getSelectedStyleId(this))
        binding.clock.style = style
        binding.clock.photo = ImageLibrary.load(this, AppPrefs.getActiveImageId(this))
        binding.clock.showSeconds = true
        binding.clock.darkenPhoto = AppPrefs.getDarkenImage(this)
        styleAdapter.setSelected(style.id)
    }
}
