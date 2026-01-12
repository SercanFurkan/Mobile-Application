@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ceng443final.ui.registration

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.ceng443final.data.DatabaseProvider
import com.example.ceng443final.repo.ParticipantRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RegistrationScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val repo = remember { ParticipantRepository(DatabaseProvider.get(context).participantDao()) }
    val vm: RegistrationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = RegistrationViewModelFactory(repo)
    )
    val state by vm.state.collectAsState()

    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            vm.setPhotoPath(pendingPhotoFile?.absolutePath)
        } else {
            // Clean up failed capture
            pendingPhotoFile?.delete()
        }
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera(context, onPrepared = { file, uri ->
                pendingPhotoFile = file
                pendingPhotoUri = uri
                takePictureLauncher.launch(uri)
            })
        } else {
            vm.setPhotoPath(null)
        }
    }

    fun onPhotoClick() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCamera(context, onPrepared = { file, uri ->
                pendingPhotoFile = file
                pendingPhotoUri = uri
                takePictureLauncher.launch(uri)
            })
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Button(
            onClick = {
                val url = "https://www.conference.com" // replace with real conference site if needed
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Conference Website")
        }

        OutlinedTextField(
            value = state.userIdText,
            onValueChange = vm::setUserIdText,
            label = { Text("User ID (unique integer)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.fullName,
            onValueChange = vm::setFullName,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        TitleDropdown(
            value = state.title,
            onValueChange = vm::setTitle
        )

        RegistrationTypeRadio(
            selected = state.registrationType,
            onSelect = vm::setRegistrationType
        )

        Text("Profile Photo", style = MaterialTheme.typography.titleMedium)

        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .clickable { onPhotoClick() },
            contentAlignment = Alignment.Center
        ) {
            if (!state.photoPath.isNullOrBlank()) {
                AsyncImage(
                    model = File(state.photoPath!!),
                    contentDescription = "Profile Photo",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("Tap to capture")
            }
        }

        Button(
            onClick = vm::register,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }

        if (!state.message.isNullOrBlank()) {
            AssistChip(
                onClick = { },
                label = { Text(state.message!!) }
            )
        }
    }
}

@Composable
private fun TitleDropdown(value: String, onValueChange: (String) -> Unit) {
    val options = listOf("Prof.", "Dr.", "Student")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { },
            readOnly = true,
            label = { Text("Title") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onValueChange(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun RegistrationTypeRadio(selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Registration Type", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected == 1, onClick = { onSelect(1) })
            Text("1 - Full", modifier = Modifier.clickable { onSelect(1) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected == 2, onClick = { onSelect(2) })
            Text("2 - Student", modifier = Modifier.clickable { onSelect(2) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected == 3, onClick = { onSelect(3) })
            Text("3 - None", modifier = Modifier.clickable { onSelect(3) })
        }
    }
}

private fun launchCamera(
    context: android.content.Context,
    onPrepared: (file: File, uri: Uri) -> Unit
) {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    onPrepared(file, uri)
}
