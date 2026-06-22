package com.satya.repeatalarm.ui.ring

data class StretchTip(val name: String, val cue: String, val duration: String)

object StretchTips {
    val all = listOf(
        StretchTip("Cat-Cow", "On all fours — arch your back up, then dip it down slowly", "10 reps"),
        StretchTip("Knee-to-Chest", "Lie on your back, pull one knee toward chest, hold, switch", "30 sec each side"),
        StretchTip("Seated Spinal Twist", "Sit upright, rotate torso left, then right — keep hips square", "20 sec each side"),
        StretchTip("Hip Flexor Lunge", "One knee on floor, other foot forward — lean hips gently forward", "30 sec each side"),
        StretchTip("Child's Pose", "Kneel, sit back on heels, stretch arms forward on the floor", "45 sec"),
        StretchTip("Pelvic Tilt", "Lie flat, press lower back into floor, hold 2 sec, release", "10 reps"),
        StretchTip("Standing Back Extension", "Stand, place hands on lower back — gently lean backward from hips", "10 reps"),
        StretchTip("Figure-4 Stretch", "Seated: cross right ankle over left knee, lean forward slightly", "30 sec each side"),
    )

    fun random(): StretchTip = all.random()
}
