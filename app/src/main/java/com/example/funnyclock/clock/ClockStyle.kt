package com.example.funnyclock.clock

import androidx.annotation.DrawableRes

/**
 * Describes the visual appearance of a clock face.
 *
 * Colors are used for the *procedural* rendering (drawn with Canvas).
 * If you provide your own images (frame / hands as PNG drawables), set the
 * matching @DrawableRes field below and the renderer will use the image
 * instead of drawing that element by hand.
 *
 * Convention for hand images (hour / minute / second):
 *   - the hand must point UP (towards 12 o'clock)
 *   - the rotation pivot must be the CENTER of the image
 *   - transparent background, PNG
 *   - the image height is scaled to the clock diameter
 */
data class ClockStyle(
    val id: String,
    val displayName: String,
    val faceColor: Int,
    val rimColor: Int,
    val hourHandColor: Int,
    val minuteHandColor: Int,
    val secondHandColor: Int,
    val tickColor: Int,
    val showNumbers: Boolean,
    @DrawableRes val frameRes: Int = 0,
    @DrawableRes val hourHandRes: Int = 0,
    @DrawableRes val minuteHandRes: Int = 0,
    @DrawableRes val secondHandRes: Int = 0
)
