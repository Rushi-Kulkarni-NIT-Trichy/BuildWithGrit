package com.example.rk_buildwithgrit.ui.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme // Assuming your theme is here

@Composable
fun InsightsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp), // Use padding from parent Scaffold if provided, plus its own
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Insights", // Title within the content area
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            "Curated wisdom, tips, and articles on building grit and consistency will appear here soon!",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        // You can add more placeholder text or simple UI elements if you like
    }
}

@Preview(showBackground = true, name = "Insights Screen Preview")
@Composable
fun InsightsScreenPreview() {
    RkBuildWithGritTheme {
        // In a real app, the modifier would be passed down by NavHost in MainAppScaffold
        InsightsScreen(modifier = Modifier.padding(16.dp))
    }
}