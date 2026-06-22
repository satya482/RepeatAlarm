package com.satya.repeatalarm.ui.stats

data class AlarmStats(
    val todayFires: Int = 0,
    val todayDismisses: Int = 0,
    val todaySnoozes: Int = 0,
    val weekFires: Int = 0,
    val weekDismisses: Int = 0,
    val weekSnoozes: Int = 0,
    val allTimeFires: Int = 0,
    val allTimeDismisses: Int = 0,
    val dismissRatePct: Int = 0,
    val currentStreakDays: Int = 0,
)
