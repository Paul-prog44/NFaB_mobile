package com.example.nfab.screens

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.nfab.RetrofitClient.friendsApi
import com.example.nfab.api.CreateFriendRequest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import com.example.nfab.ui.theme.TakeFriendPhotoButton
import com.example.nfab.utils.uriToPhotoPart
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.example.nfab.RetrofitClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendDetail(
    friendId: Int,
    modifier: Modifier = Modifier,
    onFriendUpdated: () -> Unit = {},
    onFriendDeleted: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var notificationActive by remember { mutableStateOf(true) }
    var autoSendEmail by remember { mutableStateOf(false) }

    var isInitialLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var photoUploading by remember { mutableStateOf(false) }
    var photoVersion by remember { mutableIntStateOf(0) }


    val coroutineScope = rememberCoroutineScope()
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(friendId) {
        isInitialLoading = true
        statusMessage = null
        try {
            val friend = friendsApi.getFriendById(friendId)
            firstname = friend.firstname
            lastname = friend.lastname
            email = friend.email
            dateOfBirth = friend.date_of_birth
            notificationActive = friend.notification_active
            autoSendEmail = friend.auto_send_email
        } catch (e: Exception) {
            statusMessage = "Impossible de charger cet ami : ${e.localizedMessage ?: "erreur réseau"}"
        } finally {
            isInitialLoading = false
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val localDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            dateOfBirth = localDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer cet ami ?") },
            text = {
                Text("Voulez-vous vraiment supprimer ${firstname.ifBlank { "cet ami" }} de votre liste d'anniversaires ?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        isSaving = true
                        statusMessage = null
                        coroutineScope.launch {
                            try {
                                friendsApi.deleteFriend(friendId)
                                onFriendDeleted()
                            } catch (e: Exception) {
                                statusMessage = "Erreur lors de la suppression : ${e.localizedMessage ?: "erreur réseau"}"
                                isSaving = false
                            }
                        }
                    }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Gérer l'ami",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isInitialLoading) {
            CircularProgressIndicator()
        } else {
            val photoImageLoader = remember(context) { RetrofitClient.imageLoader(context) }
            val photoUrl = "${RetrofitClient.BASE_URL.trimEnd('/')}/api/friends/$friendId/photo"

            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUrl)
                    .setParameter("v", photoVersion)
                    .crossfade(true)
                    .build(),
                imageLoader = photoImageLoader,
                contentDescription = "Photo de profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
            )

            TakeFriendPhotoButton(
                enabled = !isSaving && !photoUploading,
                onPhotoReady = { uri ->
                    coroutineScope.launch {
                        photoUploading = true
                        statusMessage = null
                        try {
                            val part = uriToPhotoPart(context, uri, friendId).getOrThrow()
                            friendsApi.uploadFriendPhoto(friendId, part)
                            photoVersion++
                            statusMessage = "Photo envoyée !"
                        } catch (e: Exception) {
                            statusMessage = "Erreur photo : ${e.localizedMessage ?: "échec"}"
                        } finally {
                            photoUploading = false
                        }
                    }
                }
            )
            OutlinedTextField(
                value = firstname,
                onValueChange = { firstname = it },
                label = { Text("Prénom") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = lastname,
                onValueChange = { lastname = it },
                label = { Text("Nom") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = {},
                    label = { Text("Date d'anniversaire (AAAA-MM-JJ)") },
                    readOnly = true,
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isSaving) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Activer les notifications")
                Switch(
                    checked = notificationActive,
                    onCheckedChange = { notificationActive = it },
                    enabled = !isSaving
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Envoi automatique d'un email")
                Switch(
                    checked = autoSendEmail,
                    onCheckedChange = { autoSendEmail = it },
                    enabled = !isSaving
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (
                        firstname.isBlank() ||
                        lastname.isBlank() ||
                        email.isBlank() ||
                        dateOfBirth.isBlank()
                    ) {
                        statusMessage = "Veuillez renseigner tous les champs."
                        return@Button
                    }

                    if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                        statusMessage = "Veuillez saisir une adresse email valide."
                        return@Button
                    }

                    isSaving = true
                    statusMessage = null

                    coroutineScope.launch {
                        try {
                            friendsApi.updateFriend(
                                friendId = friendId,
                                request = CreateFriendRequest(
                                    firstname = firstname.trim(),
                                    lastname = lastname.trim(),
                                    email = email.trim(),
                                    date_of_birth = dateOfBirth,
                                    notification_active = notificationActive,
                                    auto_send_email = autoSendEmail
                                )
                            )
                            onFriendUpdated()
                        } catch (e: Exception) {
                            statusMessage = "Erreur lors de la mise à jour : ${e.localizedMessage ?: "erreur réseau"}"
                        } finally {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Enregistrer les modifications")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showDeleteDialog = true },
                enabled = !isSaving,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Supprimer cet ami")
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onNavigateBack,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retour")
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}