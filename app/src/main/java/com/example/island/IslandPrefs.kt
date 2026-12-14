package com.example.island

import android.content.Context

object IslandPrefs {
    private const val FILE = "island_settings"
    private const val KEY_ACTIVE = "active"
    private const val KEY_MODE = "mode"
    private const val KEY_WIDTH = "width"
    private const val KEY_HEIGHT = "height"
    private const val KEY_DURATION = "duration"
    private const val KEY_ANIMATION = "animation"

    fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    fun active(context: Context) = prefs(context).getBoolean(KEY_ACTIVE, false)
    fun setActive(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_ACTIVE, value).apply()
    fun mode(context: Context) = prefs(context).getString(KEY_MODE, "island") ?: "island"
    fun setMode(context: Context, value: String) =
        prefs(context).edit().putString(KEY_MODE, value).apply()
    fun width(context: Context) = prefs(context).getInt(KEY_WIDTH, 310)
    fun setWidth(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_WIDTH, value).apply()
    fun height(context: Context) = prefs(context).getInt(KEY_HEIGHT, 92)
    fun setHeight(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_HEIGHT, value).apply()
    fun duration(context: Context) = prefs(context).getInt(KEY_DURATION, 5)
    fun setDuration(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_DURATION, value).apply()
    fun animation(context: Context) = prefs(context).getBoolean(KEY_ANIMATION, true)
    fun setAnimation(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_ANIMATION, value).apply()
}
