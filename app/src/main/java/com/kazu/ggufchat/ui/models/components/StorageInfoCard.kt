package com.kazu.ggufchat.ui.models.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.ui.res.stringResource
import com.kazu.ggufchat.R

@Composable
fun StorageInfoCard(
    availableStorageGb: Float,
    totalStorageGb: Float,
    availableRamGb: Float,
    totalRamGb: Float,
    modifier: Modifier = Modifier
) {
    val usedStorageGb = totalStorageGb - availableStorageGb
    val storageProgress = if (totalStorageGb > 0) usedStorageGb / totalStorageGb else 0f

    val usedRamGb = totalRamGb - availableRamGb
    val ramProgress = if (totalRamGb > 0) usedRamGb / totalRamGb else 0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(id = R.string.models_storage_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ストレージ
            Row {
                Text(stringResource(id = R.string.models_storage_label), style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    stringResource(id = R.string.models_storage_format, availableStorageGb, totalStorageGb),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { storageProgress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // RAM
            Row {
                Text(stringResource(id = R.string.models_ram_label), style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    stringResource(id = R.string.models_ram_format, availableRamGb, totalRamGb),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { ramProgress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun StorageInfoCardPreview() {
    com.kazu.ggufchat.ui.theme.GgufchatTheme {
        StorageInfoCard(
            availableStorageGb = 42.5f,
            totalStorageGb = 128.0f,
            availableRamGb = 3.8f,
            totalRamGb = 8.0f,
            modifier = Modifier.padding(16.dp)
        )
    }
}
