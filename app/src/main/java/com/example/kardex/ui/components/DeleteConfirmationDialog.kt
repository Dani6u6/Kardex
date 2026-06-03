package com.example.kardex.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun DeleteConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    itemName: String
) {
    val randomNumber = remember { Random.nextInt(1000, 9999) }
    var userInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Confirmar eliminación") },
        text = {
            Column {
                Text("¿Estás seguro de que deseas eliminar '$itemName'?")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Para confirmar, escribe el siguiente número: $randomNumber", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    label = { Text("Número de confirmación") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (userInput == randomNumber.toString()) {
                        onConfirm()
                    }
                },
                enabled = userInput == randomNumber.toString(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar")
            }
        }
    )
}
