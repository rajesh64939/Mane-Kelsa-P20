package com.manekelsa.app.utils

import com.manekelsa.app.R

object ProfessionMapper {
    fun getProfessionDrawable(skill: String): Int {
        val skillLower = skill.lowercase().trim()
        return when {
            skillLower.contains("plumb") -> R.drawable.img_plumber
            skillLower.contains("electr") -> R.drawable.img_electrician
            skillLower.contains("carpent") -> R.drawable.img_carpenter
            skillLower.contains("clean") -> R.drawable.img_cleaner
            skillLower.contains("garden") -> R.drawable.img_gardener
            skillLower.contains("paint") -> R.drawable.img_painter
            skillLower.contains("mason") || skillLower.contains("build") -> R.drawable.img_mason
            skillLower.contains("repair") || skillLower.contains("applianc") -> R.drawable.img_appliance_repair
            else -> R.drawable.ic_logo_placeholder // Default placeholder
        }
    }
}
