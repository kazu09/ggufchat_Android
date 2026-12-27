package com.kazu.ggufchat.ui.models.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazu.ggufchat.domain.model.ModelInfo
import com.kazu.ggufchat.ui.theme.custom

import androidx.compose.ui.res.stringResource
import com.kazu.ggufchat.R

@Composable
fun ModelCardItem(
    model: ModelInfo,
    isSelected: Boolean,
    isLoaded: Boolean,
    isLoading: Boolean = false,
    onSelectAndLoad: () -> Unit,
    onUnload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = MaterialTheme.colorScheme.custom

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(enabled = !isLoaded && !isLoading, onClick = onSelectAndLoad),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isLoaded -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = when {
            isLoaded -> androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else -> androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        },
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${model.vendor.displayName} • ${model.sizeDisplay}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (model.isInAssets) {
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = stringResource(id = R.string.models_status_assets_synced),
                                fontSize = 10.sp,
                                color = customColors.assetTagColor,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .background(
                                        customColors.assetTagColor.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (isLoaded) {
                    Text(
                        text = stringResource(id = R.string.models_status_in_use),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLoaded) {
                    OutlinedButton(
                        onClick = onUnload,
                        enabled = !isLoading
                    ) {
                        Text(stringResource(id = R.string.models_btn_unload))
                    }
                } else {
                    Button(
                        onClick = onSelectAndLoad,
                        enabled = !isLoading,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.custom.modelButtonContainer,
                            contentColor = MaterialTheme.colorScheme.custom.onModelButtonContainer
                        )
                    ) {
                        if (isLoading) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 6.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Text(stringResource(id = R.string.models_status_loading))
                        } else {
                            Text(stringResource(id = R.string.models_btn_use_this))
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ModelCardItemPreview() {
    com.kazu.ggufchat.ui.theme.GgufchatTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ModelCardItem(
                model = com.kazu.ggufchat.domain.model.ModelInfo.DEFAULT_CATALOG[0].copy(isInAssets = true),
                isSelected = true,
                isLoaded = false,
                onSelectAndLoad = {},
                onUnload = {}
            )
            ModelCardItem(
                model = com.kazu.ggufchat.domain.model.ModelInfo.DEFAULT_CATALOG[1],
                isSelected = false,
                isLoaded = true,
                onSelectAndLoad = {},
                onUnload = {}
            )
        }
    }
}
