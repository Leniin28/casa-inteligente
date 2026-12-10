package com.ecore.demo2.core.ui.format

import com.ecore.demo2.R
import com.ecore.demo2.core.model.AlertSeverity
import com.ecore.demo2.core.model.AlertType
import com.ecore.demo2.core.model.DataSourceType
import com.ecore.demo2.core.model.DeviceStatus
import com.ecore.demo2.core.model.DeviceType
import com.ecore.demo2.core.model.HistoryPeriod
import com.ecore.demo2.core.model.ResourceType
import com.ecore.demo2.core.model.ThemeMode

// Textos visibles de los enums del dominio.

val DeviceStatus.labelRes: Int
    get() = when (this) {
        DeviceStatus.ACTIVE -> R.string.device_active
        DeviceStatus.PROBABLY_ACTIVE -> R.string.device_probably_active
        DeviceStatus.INACTIVE -> R.string.device_inactive
        DeviceStatus.UNKNOWN -> R.string.device_unknown
    }

val DeviceType.labelRes: Int
    get() = when (this) {
        DeviceType.LIGHTING -> R.string.device_lighting
        DeviceType.FAN -> R.string.device_fan
        DeviceType.PUMP -> R.string.device_pump
        DeviceType.ELECTRONICS -> R.string.device_electronics
        DeviceType.APPLIANCE -> R.string.device_appliance
        DeviceType.OTHER -> R.string.device_other
    }

val AlertSeverity.labelRes: Int
    get() = when (this) {
        AlertSeverity.INFO -> R.string.severity_info
        AlertSeverity.WARNING -> R.string.severity_warning
        AlertSeverity.CRITICAL -> R.string.severity_critical
    }

val AlertType.labelRes: Int
    get() = when (this) {
        AlertType.HIGH_CONSUMPTION -> R.string.alert_high_usage
        AlertType.WATER_LEAK -> R.string.alert_possible_leak
        AlertType.BUDGET -> R.string.budget
        AlertType.DEVICE -> R.string.device
        AlertType.SYSTEM -> R.string.system
        AlertType.OTHER -> R.string.alert_other
    }

val ResourceType.labelRes: Int
    get() = when (this) {
        ResourceType.ELECTRICITY -> R.string.electricity
        ResourceType.WATER -> R.string.water
    }

val HistoryPeriod.labelRes: Int
    get() = when (this) {
        HistoryPeriod.DAY -> R.string.period_day
        HistoryPeriod.WEEK -> R.string.period_week
        HistoryPeriod.MONTH -> R.string.period_month
    }

val DataSourceType.labelRes: Int
    get() = when (this) {
        DataSourceType.DEMO -> R.string.source_demo
        DataSourceType.API -> R.string.source_api
    }

val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
