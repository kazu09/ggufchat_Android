package com.kazu.ggufchat.ui.chat.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.kazu.ggufchat.R

@Composable
fun ChatInputBar(
    isGenerating: Boolean,
    isModelLoaded: Boolean = true,
    onSendMessage: (String) -> Unit,
    onStopGeneration: () -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = {
                if (!isModelLoaded) {
                    Text(
                        text = stringResource(id = R.string.chat_input_select_model_hint),
                        fontSize = 10.sp,
                    )

                } else {
                    Text(
                        text = stringResource(id = R.string.chat_input_placeholder),
                        fontSize = 13.sp
                    )
                }
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(24.dp),
            enabled = !isGenerating && isModelLoaded
        )

        if (isGenerating) {
            Button(
                onClick = onStopGeneration,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(stringResource(id = R.string.chat_btn_stop))
            }
        } else {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onSendMessage(text)
                        text = ""
                    }
                },
                enabled = text.isNotBlank() && isModelLoaded,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(stringResource(id = R.string.chat_btn_send))
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ChatInputBarPreview() {
    com.kazu.ggufchat.ui.theme.GgufchatTheme {
        androidx.compose.foundation.layout.Column {
            ChatInputBar(
                isGenerating = false,
                isModelLoaded = false,
                onSendMessage = {},
                onStopGeneration = {}
            )
            ChatInputBar(
                isGenerating = true,
                onSendMessage = {},
                onStopGeneration = {}
            )
        }
    }
}
