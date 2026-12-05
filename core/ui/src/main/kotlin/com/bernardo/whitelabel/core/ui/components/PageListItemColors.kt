package com.bernardo.whitelabel.core.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Colors for list rows that lie directly on [PageBackground]: no fill unless selected. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun pageListItemColors(): ListItemColors = ListItemDefaults.colors(containerColor = Color.Transparent)
