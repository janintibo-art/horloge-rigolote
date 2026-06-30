package com.example.funnyclock.clock

import android.graphics.Color

/**
 * The catalog of available clock styles.
 *
 * To add YOUR OWN style using your own images, copy the commented "perso"
 * example at the bottom, drop your PNG files into app/src/main/res/drawable/
 * and reference them with R.drawable.your_file_name.
 */
object ClockStyles {

    val all: List<ClockStyle> = listOf(
        ClockStyle(
            id = "classic",
            displayName = "Classique",
            faceColor = Color.parseColor("#FAFAFA"),
            rimColor = Color.parseColor("#37474F"),
            hourHandColor = Color.parseColor("#212121"),
            minuteHandColor = Color.parseColor("#212121"),
            secondHandColor = Color.parseColor("#E53935"),
            tickColor = Color.parseColor("#212121"),
            showNumbers = true
        ),
        ClockStyle(
            id = "neon",
            displayName = "Néon",
            faceColor = Color.parseColor("#101018"),
            rimColor = Color.parseColor("#00E5FF"),
            hourHandColor = Color.parseColor("#00E5FF"),
            minuteHandColor = Color.parseColor("#18FFFF"),
            secondHandColor = Color.parseColor("#FF4081"),
            tickColor = Color.parseColor("#00B8D4"),
            showNumbers = false
        ),
        ClockStyle(
            id = "cartoon",
            displayName = "Cartoon",
            faceColor = Color.parseColor("#FFF59D"),
            rimColor = Color.parseColor("#FF7043"),
            hourHandColor = Color.parseColor("#5D4037"),
            minuteHandColor = Color.parseColor("#5D4037"),
            secondHandColor = Color.parseColor("#7E57C2"),
            tickColor = Color.parseColor("#FF7043"),
            showNumbers = true
        ),
        ClockStyle(
            id = "minimal",
            displayName = "Minimal",
            faceColor = Color.parseColor("#FFFFFF"),
            rimColor = Color.parseColor("#E0E0E0"),
            hourHandColor = Color.parseColor("#000000"),
            minuteHandColor = Color.parseColor("#000000"),
            secondHandColor = Color.parseColor("#9E9E9E"),
            tickColor = Color.parseColor("#BDBDBD"),
            showNumbers = false
        ),
        ClockStyle(
            id = "gold",
            displayName = "Or",
            faceColor = Color.parseColor("#1A1A1A"),
            rimColor = Color.parseColor("#FFD700"),
            hourHandColor = Color.parseColor("#FFD700"),
            minuteHandColor = Color.parseColor("#FFE57F"),
            secondHandColor = Color.parseColor("#FFFFFF"),
            tickColor = Color.parseColor("#C9A227"),
            showNumbers = true
        ),
        ClockStyle(
            id = "pastel",
            displayName = "Pastel",
            faceColor = Color.parseColor("#FFF0F5"),
            rimColor = Color.parseColor("#F48FB1"),
            hourHandColor = Color.parseColor("#7E57C2"),
            minuteHandColor = Color.parseColor("#9575CD"),
            secondHandColor = Color.parseColor("#4DD0E1"),
            tickColor = Color.parseColor("#CE93D8"),
            showNumbers = false
        ),
        ClockStyle(
            id = "licorice",
            displayName = "Réglisse",
            faceColor = Color.parseColor("#212121"),
            rimColor = Color.parseColor("#424242"),
            hourHandColor = Color.parseColor("#FAFAFA"),
            minuteHandColor = Color.parseColor("#E0E0E0"),
            secondHandColor = Color.parseColor("#FF7043"),
            tickColor = Color.parseColor("#9E9E9E"),
            showNumbers = true
        )

        // ----------------------------------------------------------------
        // EXEMPLE : style avec vos propres images (décommentez et adaptez)
        // ----------------------------------------------------------------
        // , ClockStyle(
        //     id = "perso",
        //     displayName = "Perso",
        //     faceColor = Color.WHITE,
        //     rimColor = Color.BLACK,
        //     hourHandColor = Color.BLACK,
        //     minuteHandColor = Color.BLACK,
        //     secondHandColor = Color.RED,
        //     tickColor = Color.BLACK,
        //     showNumbers = false,
        //     frameRes = R.drawable.mon_cadre,            // PNG du cadre
        //     hourHandRes = R.drawable.mon_aiguille_heure,  // PNG aiguille des heures
        //     minuteHandRes = R.drawable.mon_aiguille_minute,
        //     secondHandRes = R.drawable.mon_aiguille_seconde
        // )
    )

    val default: ClockStyle get() = all.first()

    fun byId(id: String?): ClockStyle = all.firstOrNull { it.id == id } ?: default
}
