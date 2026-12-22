package com.tuaatlas.travel.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppTab(
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector
) {
    GEZI("Gezi", Icons.Outlined.Explore, Icons.Rounded.Explore),
    TAKVIM("Takvim", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    HARITA("Harita", Icons.Outlined.Map, Icons.Rounded.Map),
    BELGELER("Belgeler", Icons.Outlined.Description, Icons.Rounded.Description),
    BEN("Ben", Icons.Outlined.Person, Icons.Rounded.Person)
}
