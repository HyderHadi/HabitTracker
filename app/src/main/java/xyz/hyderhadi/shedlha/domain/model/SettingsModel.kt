package xyz.hyderhadi.shedlha.domain.model

data class SettingsModel(
    val isDarkTheme: Boolean,
    val notificationEnabled: Boolean,
    val reminderTime: Long?,
    val hapticFeedBackEnabled: Boolean,
    val isDynamicTheme: Boolean
)