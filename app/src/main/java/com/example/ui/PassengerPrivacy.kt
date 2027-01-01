package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.AppViewModel

@Composable
internal fun PassengerPrivacy(viewModel: AppViewModel) {
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    var deleting by remember { mutableStateOf(false) }
    var destination by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri?.scheme == "content") destination = uri
    }
    Spacer(Modifier.height(16.dp))
    Text("Your account data", style = MaterialTheme.typography.titleMedium)
    Text("Exports include your profile, addresses, recent places and bookings in a plain JSON file. Choose a private location.")
    OutlinedButton({ picker.launch("murir-tin-account.json") }, enabled = !busy) { Text("Export my data") }
    TextButton({ deleting = true }, enabled = !busy) {
        Text("Delete my account", color = MaterialTheme.colorScheme.error)
    }
    if (!deleting && destination == null) return
    // Only keep the password while this dialog is visible. Never save it in instance state.
    var password by remember { mutableStateOf("") }
    var confirmed by remember { mutableStateOf(false) }
    fun close() {
        password = ""
        destination = null
        deleting = false
    }
    AlertDialog(
        onDismissRequest = { close() },
        title = { Text(if (deleting) "Delete my account?" else "Confirm export") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(if (deleting)
                    "This permanently removes your passenger profile, saved places and unconfirmed bookings. All sessions will end. Security records and backups may remain temporarily."
                else "Enter your password to write your personal data to the selected file.")
                OutlinedTextField(
                    value = password, onValueChange = { if (it.length <= 128) password = it },
                    label = { Text("Current password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                if (deleting) Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(confirmed, { confirmed = it })
                    Text("I understand this cannot be undone.")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && password.isNotEmpty() && (!deleting || confirmed),
                onClick = {
                    if (deleting) viewModel.deletePassenger(password)
                    else destination?.let { viewModel.exportPassenger(password, it) }
                    close()
                }
            ) { Text(if (deleting) "Delete permanently" else "Save export") }
        },
        dismissButton = { TextButton({ close() }) { Text("Cancel") } }
    )
}
