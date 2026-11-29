package com.example.proof.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.proof.R

data class LanguageOption(val tag: String, val labelRes: Int)

val supportedLanguages = listOf(
    LanguageOption("en", R.string.language_english),
    LanguageOption("ru", R.string.language_russian),
    LanguageOption("zh", R.string.language_chinese)
)

@Composable
fun LanguagePickerScreen(
    onLanguageSelected: (String) -> Unit
) {
    var selected by remember { mutableStateOf("en") }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.language_picker_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.language_picker_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))

            supportedLanguages.forEach { option ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .selectable(
                            selected = selected == option.tag,
                            onClick = { selected = option.tag }
                        ),
                    shape = RoundedCornerShape(12.dp),
                    border = if (selected == option.tag)
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected == option.tag)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected == option.tag,
                            onClick = { selected = option.tag }
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(option.labelRes),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Button(
                onClick = { onLanguageSelected(selected) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.language_picker_continue))
            }
        }
    }
}