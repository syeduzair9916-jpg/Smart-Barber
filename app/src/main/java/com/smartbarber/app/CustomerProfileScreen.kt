package com.smartbarber.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomerProfileScreen() {

    var customerName by remember { mutableStateOf("Syed Uzair") }
    var phone by remember { mutableStateOf("9876543210") }
    var saved by remember {mutableStateOf(false)}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "👤 My Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        var saved by remember { mutableStateOf(false) }

        Button(
            onClick = {
                saved = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Profile")
        }

        if (saved) {
            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "✅ Profile Saved Successfully!",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

