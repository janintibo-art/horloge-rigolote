package com.example.funnyclock.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.funnyclock.R
import com.example.funnyclock.clock.ClockStyles
import com.example.funnyclock.data.AppPrefs
import com.example.funnyclock.data.ImageLibrary
import com.example.funnyclock.databinding.ActivityWidgetConfigBinding

/**
 * Configuration screen shown when a widget is dropped on the home screen.
 * Lets the user choose a style and which saved image (or none) to display.
 */
class ClockWidgetConfigActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWidgetConfigBinding
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    private var selectedStyleId = ClockStyles.default.id

    // Parallel to the image spinner entries; index 0 is "none" (null).
    private var imageIds: List<String?> = listOf(null)
    private var selectedImageId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // If the user backs out, the widget should not be added.
        setResult(Activity.RESULT_CANCELED)

        binding = ActivityWidgetConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)

        widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setupStyleSpinner()
        setupImageSpinner()

        binding.addButton.setOnClickListener { confirm() }
        updatePreview()
    }

    private fun setupStyleSpinner() {
        selectedStyleId = AppPrefs.getWidgetStyle(this, widgetId)
        val names = ClockStyles.all.map { it.displayName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.styleSpinner.adapter = adapter
        binding.styleSpinner.setSelection(
            ClockStyles.all.indexOfFirst { it.id == selectedStyleId }.coerceAtLeast(0)
        )
        binding.styleSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    selectedStyleId = ClockStyles.all[position].id
                    updatePreview()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun setupImageSpinner() {
        val images = ImageLibrary.all(this)
        val labels = mutableListOf(getString(R.string.none))
        val ids = mutableListOf<String?>(null)
        images.forEach { labels.add(it.name); ids.add(it.id) }
        imageIds = ids

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.imageSpinner.adapter = adapter

        val current = AppPrefs.getWidgetImageId(this, widgetId)
        val index = ids.indexOf(current).let { if (it >= 0) it else 0 }
        binding.imageSpinner.setSelection(index)
        selectedImageId = ids[index]

        binding.imageSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    selectedImageId = imageIds.getOrNull(position)
                    updatePreview()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun updatePreview() {
        binding.preview.style = ClockStyles.byId(selectedStyleId)
        binding.preview.photo = ImageLibrary.load(this, selectedImageId)
        binding.preview.showSeconds = false
        binding.preview.darkenPhoto = AppPrefs.getDarkenImage(this)
    }

    private fun confirm() {
        AppPrefs.setWidgetStyle(this, widgetId, selectedStyleId)
        AppPrefs.setWidgetImageId(this, widgetId, selectedImageId)

        val appWidgetManager = AppWidgetManager.getInstance(this)
        ClockWidgetProvider().onUpdate(this, appWidgetManager, intArrayOf(widgetId))

        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        setResult(Activity.RESULT_OK, resultValue)
        finish()
    }
}
