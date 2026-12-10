package com.dream.template.shared.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.dream.template.shared.designsystem.AppTheme

@Composable
fun AppShell() {
    AppTheme {
        // Test tags become resource ids, so `uiautomator dump` and Maestro `id:` selectors can find them.
        Surface(modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .safeDrawingPadding(),
            ) {
                AppNavigation()
            }
        }
    }
}
