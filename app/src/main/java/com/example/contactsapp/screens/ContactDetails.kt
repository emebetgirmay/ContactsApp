package com.example.contactsapp.screens

import android.Manifest // <-- Corrected import
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image // <-- Import for Image composable
import androidx.compose.foundation.clickable // <-- Import for clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape // <-- For circular image
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip // <-- For clipping image shape
import androidx.compose.ui.layout.ContentScale // <-- For image scaling
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource // <-- For placeholder
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter // <-- Coil for image loading
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date // <-- Use java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ContactDetailsScreen(
    contactId: Int,
    navController: NavController,
    viewModel: ContactsViewModel = viewModel()
) {
    val ctx = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) } // To store URI before permission grant
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    var showImageDialog by remember { mutableStateOf(false) } // State for showing the dialog

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            photoUri = tempPhotoUri
            // Optionally, save the photoUri to your contact's data here
            // viewModel.updateContactImage(contactId, photoUri.toString())
        }
        tempPhotoUri = null // Reset temp URI
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            photoUri = it
            // Optionally, save the photoUri to your contact's data here
            // viewModel.updateContactImage(contactId, photoUri.toString())
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, create URI and launch camera
            tempPhotoUri = createImageUri(ctx)
            tempPhotoUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        } else {
            // Handle permission denial (e.g., show a snackbar)
            tempPhotoUri = null // Reset if permission denied
        }
    }

    LaunchedEffect(Unit) {
        viewModel.getContactById(contactId)
    }

    val contact by viewModel.contactLiveData.observeAsState()

    // Load initial image if available from contact data
    LaunchedEffect(contact) {
        contact?.imageUrl?.let {
            if (it.isNotBlank()) {
                photoUri = Uri.parse(it)
            }
        }
    }


    if (showImageDialog) {
        ImageDialog(
            onDismiss = { showImageDialog = false },
            onClickCamera = {
                showImageDialog = false // Dismiss dialog
                if (cameraPermissionState.status.isGranted) {
                    tempPhotoUri = createImageUri(ctx)
                    tempPhotoUri?.let { uri ->
                        cameraLauncher.launch(uri)
                    }
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onClickGallery = {
                showImageDialog = false // Dismiss dialog
                galleryLauncher.launch("image/*") // Launch gallery picker
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(34.dp))

            // Display the image or a placeholder
            if (photoUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(model = photoUri),
                    contentDescription = "Contact Photo",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape) // Make it circular
                        .clickable { showImageDialog = true }, // Show dialog on click
                    contentScale = ContentScale.Crop // Crop to fit the circle
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Default Contact Photo",
                    modifier = Modifier
                        .size(150.dp)
                        .align(Alignment.CenterHorizontally)
                        .clickable { showImageDialog = true }, // Show dialog on click
                    tint = MaterialTheme.colorScheme.primary
                )
            }


            Spacer(Modifier.height(16.dp))

            contact?.let {
                Text(text = it.name, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(text = "📞 ${it.phoneNumber}")
                if (it.email.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = "✉️ ${it.email}") // Added email icon
                }
                // imageUrl is now handled by the photoUri state,
                // but you might want to display the raw URL for debugging or other purposes
                // if (!it.imageUrl.isNullOrBlank() && photoUri == null) {
                //     Spacer(Modifier.height(4.dp))
                //     Text(text = "Stored Image URL: ${it.imageUrl}")
                // }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly // Changed for better spacing
                ) {
                    IconButton(onClick = { /* TODO: Implement call action */ }) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Call")
                    }
                    IconButton(onClick = { /* TODO: Implement message action */ }) {
                        Icon(imageVector = Icons.Outlined.Send, contentDescription = "Message")
                    }
                }
            }
        }
    }
}

fun createImageUri(context: Context): Uri? {
    return try {
        // Use java.util.Date for SimpleDateFormat
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "JPEG_${timestamp}_" // Added underscore for createTempFile
        val storageDir = context.getExternalFilesDir("Pictures") // No need for File() wrapper

        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs()
        }

        // Ensure storageDir is not null before creating the file
        val imageFile = File.createTempFile(fileName, ".jpg", storageDir)

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider", // Make sure this matches your FileProvider authority
            imageFile
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
    // Removed unnecessary 'as Uri?' cast, as the function already returns Uri?
}

@Composable
fun ImageDialog(
    onDismiss: () -> Unit,
    onClickCamera: () -> Unit,
    onClickGallery: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .padding(16.dp) // Add some padding to the dialog content
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp) // Space between items
        ) {
            Text(text = "Select photo from:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onClickCamera, // Corrected: Pass the lambda directly
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Camera")
            }
            Button(
                onClick = onClickGallery,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Gallery")
            }
        }
    }
}