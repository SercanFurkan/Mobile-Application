package com.example.ceng443final.ui.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ceng443final.data.DatabaseProvider
import com.example.ceng443final.repo.ParticipantRepository
import java.io.File

@Composable
fun VerificationScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val repo = remember { ParticipantRepository(DatabaseProvider.get(context).participantDao()) }
    val vm: VerificationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = VerificationViewModelFactory(repo)
    )
    val state by vm.state.collectAsState()

    val bg = when {
        state.notFound -> Color(0xFFFF5252) // Red
        state.foundParticipant == null -> MaterialTheme.colorScheme.background
        else -> when (state.foundParticipant!!.registrationType) {
            1 -> Color(0xFF00C853) // Green
            2 -> Color(0xFF448AFF) // Blue
            else -> Color(0xFFFFAB40) // Orange
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = state.userIdText,
            onValueChange = vm::setUserIdText,
            label = { Text("User ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = vm::verify,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify")
        }

        if (!state.message.isNullOrBlank()) {
            AssistChip(onClick = { }, label = { Text(state.message!!) })
        }

        state.foundParticipant?.let { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!p.photoPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(p.photoPath!!),
                                contentDescription = "Profile photo",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("No photo")
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(p.fullName, style = MaterialTheme.typography.titleLarge)
                        Text("Title: ${p.title}")
                        Text("Type: ${p.registrationType}")
                    }
                }
            }
        }
    }
}
