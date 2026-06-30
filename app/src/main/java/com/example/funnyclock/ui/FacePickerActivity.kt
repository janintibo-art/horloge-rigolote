package com.example.funnyclock.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.funnyclock.R
import com.example.funnyclock.clock.ClockStyles
import com.example.funnyclock.data.AppPrefs
import com.example.funnyclock.data.ImageLibrary
import com.example.funnyclock.databinding.ActivityFacePickerBinding

/**
 * Creates a new center image: pick any picture, position it inside the
 * circular guide, preview the real clock (hands over the image), optionally
 * name it, then save it to the library and make it active. The image does not
 * have to be a person.
 */
class FacePickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFacePickerBinding

    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            binding.faceView.setImageUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFacePickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Live preview uses the currently selected style.
        binding.preview.style = ClockStyles.byId(AppPrefs.getSelectedStyleId(this))
        binding.preview.showSeconds = false
        binding.preview.darkenPhoto = AppPrefs.getDarkenImage(this)

        binding.darkenSwitch.isChecked = AppPrefs.getDarkenImage(this)
        binding.darkenSwitch.setOnCheckedChangeListener { _, checked ->
            AppPrefs.setDarkenImage(this, checked)
            binding.preview.darkenPhoto = checked
        }

        // Refresh the preview whenever the user adjusts the image.
        binding.faceView.onAdjusted = { updatePreview() }

        binding.pickButton.setOnClickListener {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.saveButton.setOnClickListener { saveImage() }
    }

    private fun updatePreview() {
        if (!binding.faceView.hasImage() || binding.faceView.width == 0) {
            binding.preview.photo = null
            return
        }
        binding.preview.photo = binding.faceView.exportCircleBitmap(256)
    }

    private fun saveImage() {
        if (!binding.faceView.hasImage()) {
            Toast.makeText(this, R.string.pick_first, Toast.LENGTH_SHORT).show()
            return
        }
        val bitmap = binding.faceView.exportCircleBitmap(512)
        if (bitmap == null) {
            Toast.makeText(this, R.string.pick_first, Toast.LENGTH_SHORT).show()
            return
        }
        val typed = binding.nameInput.text?.toString()?.trim().orEmpty()
        val name = typed.ifEmpty { ImageLibrary.nextDefaultName(this) }
        val saved = ImageLibrary.add(this, name, bitmap)
        AppPrefs.setActiveImageId(this, saved.id)
        Toast.makeText(this, R.string.face_saved, Toast.LENGTH_SHORT).show()
        finish()
    }
}
