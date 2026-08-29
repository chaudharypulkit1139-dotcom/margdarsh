package com.example.margdarsh.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.margdarsh.ui.theme.ForestGreen
import com.example.margdarsh.ui.theme.PaperSurface

enum class MargdarshTab(val title: String, val testTag: String) {
    HOME("Home", "tab_home"),
    STUDENT("Student", "tab_student"),
    PARENT("Parent", "tab_parent"),
    RESULTS("Report", "tab_results")
}

@Composable
fun MargdarshBottomBar(
    currentTab: MargdarshTab,
    onTabSelected: (MargdarshTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        containerColor = PaperSurface,
        tonalElevation = 4.dp
    ) {
        NavigationBarItem(
            selected = currentTab == MargdarshTab.HOME,
            onClick = { onTabSelected(MargdarshTab.HOME) },
            modifier = Modifier.testTag(MargdarshTab.HOME.testTag),
            icon = {
                Icon(
                    imageVector = if (currentTab == MargdarshTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )

        NavigationBarItem(
            selected = currentTab == MargdarshTab.STUDENT,
            onClick = { onTabSelected(MargdarshTab.STUDENT) },
            modifier = Modifier.testTag(MargdarshTab.STUDENT.testTag),
            icon = {
                Icon(
                    imageVector = if (currentTab == MargdarshTab.STUDENT) Icons.Filled.School else Icons.Outlined.School,
                    contentDescription = "Student Test"
                )
            },
            label = { Text("Student", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )

        NavigationBarItem(
            selected = currentTab == MargdarshTab.PARENT,
            onClick = { onTabSelected(MargdarshTab.PARENT) },
            modifier = Modifier.testTag(MargdarshTab.PARENT.testTag),
            icon = {
                Icon(
                    imageVector = if (currentTab == MargdarshTab.PARENT) Icons.Filled.FamilyRestroom else Icons.Outlined.FamilyRestroom,
                    contentDescription = "Parent Survey"
                )
            },
            label = { Text("Parent", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )

        NavigationBarItem(
            selected = currentTab == MargdarshTab.RESULTS,
            onClick = { onTabSelected(MargdarshTab.RESULTS) },
            modifier = Modifier.testTag(MargdarshTab.RESULTS.testTag),
            icon = {
                Icon(
                    imageVector = if (currentTab == MargdarshTab.RESULTS) Icons.Filled.Assessment else Icons.Outlined.Assessment,
                    contentDescription = "Report Dashboard"
                )
            },
            label = { Text("Report", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ForestGreen,
                selectedTextColor = ForestGreen,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )
    }
}
