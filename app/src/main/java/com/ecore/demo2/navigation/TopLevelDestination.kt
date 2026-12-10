package com.ecore.demo2.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.ecore.demo2.R
import kotlin.reflect.KClass

/** Pestañas de la barra inferior. Para cambiar textos/iconos basta con tocar este archivo. */
enum class TopLevelDestination(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
    val graph: Any,
    val graphClass: KClass<*>,
) {
    HOME(R.string.home, R.drawable.ic_nav_home, Routes.HomeGraph, Routes.HomeGraph::class),
    DATA(R.string.data, R.drawable.ic_nav_data, Routes.DataGraph, Routes.DataGraph::class),
    ALERTS(R.string.alerts, R.drawable.ic_nav_alerts, Routes.AlertsGraph, Routes.AlertsGraph::class),
    MORE(R.string.more, R.drawable.ic_nav_more, Routes.MoreGraph, Routes.MoreGraph::class),
}
