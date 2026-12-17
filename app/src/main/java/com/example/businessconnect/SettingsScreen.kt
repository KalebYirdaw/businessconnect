package com.example.businessconnect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

const val THEME_DARK = "dark"
const val THEME_LIGHT = "light"
const val THEME_SYSTEM = "system"

@Composable
private fun SettingsCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userId: Int,
    username: String,
    userDao: UserDao,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var confirmLogout by remember { mutableStateOf(false) }

    // Change password
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNew by remember { mutableStateOf("") }
    var passwordMessage by remember { mutableStateOf<String?>(null) }
    var passwordOk by remember { mutableStateOf(false) }

    // Recovery question
    var recQuestion by remember { mutableStateOf(SECURITY_QUESTIONS.first()) }
    var recAnswer by remember { mutableStateOf("") }
    var recPassword by remember { mutableStateOf("") }
    var recMenu by remember { mutableStateOf(false) }
    var recMessage by remember { mutableStateOf<String?>(null) }
    var recOk by remember { mutableStateOf(false) }
    var hasRecovery by remember { mutableStateOf<Boolean?>(null) }

    androidx.compose.runtime.LaunchedEffect(userId) {
        val user = userDao.getUserById(userId)
        hasRecovery = user != null && user.securityQuestion.isNotBlank()
        if (user != null && user.securityQuestion.isNotBlank() && user.securityQuestion in SECURITY_QUESTIONS) {
            recQuestion = user.securityQuestion
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ---------------- ACCOUNT ----------------
            SettingsCard(Icons.Default.Person, "Account") {
                Text(
                    text = "Signed in as",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = username.ifBlank { "User" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // ---------------- THEME ----------------
            SettingsCard(Icons.Default.Palette, "App theme") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        THEME_DARK to "Dark",
                        THEME_LIGHT to "Light",
                        THEME_SYSTEM to "System"
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Applies to the whole app. \"System\" follows your phone's setting.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ---------------- CHANGE PASSWORD ----------------
            SettingsCard(Icons.Default.Lock, "Change password") {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Current password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmNew,
                    onValueChange = { confirmNew = it },
                    label = { Text("Confirm new password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                passwordMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = if (passwordOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val user = userDao.getUserById(userId)
                            val problem = when {
                                user == null -> "Account not found"
                                !PasswordUtils.verify(currentPassword, user.passwordHash) ->
                                    "Current password is incorrect"
                                Validators.password(newPassword) != null ->
                                    Validators.password(newPassword)
                                newPassword != confirmNew -> "New passwords do not match"
                                else -> null
                            }
                            if (problem != null) {
                                passwordOk = false
                                passwordMessage = problem
                            } else {
                                userDao.updatePassword(userId, PasswordUtils.hash(newPassword))
                                passwordOk = true
                                passwordMessage = "Password updated"
                                currentPassword = ""
                                newPassword = ""
                                confirmNew = ""
                            }
                        }
                    },
                    enabled = currentPassword.isNotBlank() && newPassword.isNotBlank() && confirmNew.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("UPDATE PASSWORD", fontWeight = FontWeight.Bold) }
            }

            // ---------------- RECOVERY QUESTION ----------------
            SettingsCard(Icons.Default.Lock, "Password recovery") {
                Text(
                    text = when (hasRecovery) {
                        true -> "A recovery question is set. You can change it below."
                        false -> "No recovery question set yet. Add one so you can reset a forgotten password."
                        null -> ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { recMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(recQuestion, maxLines = 1) }
                    DropdownMenu(expanded = recMenu, onDismissRequest = { recMenu = false }) {
                        SECURITY_QUESTIONS.forEach { q ->
                            DropdownMenuItem(
                                text = { Text(q) },
                                onClick = { recQuestion = q; recMenu = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = recAnswer,
                    onValueChange = { recAnswer = it },
                    label = { Text("Answer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = recPassword,
                    onValueChange = { recPassword = it },
                    label = { Text("Current password (to confirm)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                recMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = if (recOk) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val user = userDao.getUserById(userId)
                            val problem = when {
                                user == null -> "Account not found"
                                !PasswordUtils.verify(recPassword, user.passwordHash) ->
                                    "Current password is incorrect"
                                recAnswer.trim().length < 2 -> "Enter an answer you will remember"
                                else -> null
                            }
                            if (problem != null) {
                                recOk = false
                                recMessage = problem
                            } else {
                                userDao.updateRecovery(
                                    userId,
                                    recQuestion,
                                    PasswordUtils.hash(PasswordUtils.normalizeAnswer(recAnswer))
                                )
                                hasRecovery = true
                                recOk = true
                                recMessage = "Recovery question saved"
                                recAnswer = ""
                                recPassword = ""
                            }
                        }
                    },
                    enabled = recAnswer.isNotBlank() && recPassword.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("SAVE RECOVERY QUESTION", fontWeight = FontWeight.Bold) }
            }

            // ---------------- ABOUT ----------------
            SettingsCard(Icons.Default.Info, "About Eyes and Ears") {
                Text(
                    text = "Version 1.0 (Build 1)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Capture prospects, audit store shelves and track competitors. Everything is saved on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ---------------- LOG OUT ----------------
            Button(
                onClick = { confirmLogout = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("LOG OUT", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?") },
            text = { Text("You'll need to sign in again to see your saved businesses and audits.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onSignOut() }) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("Cancel") }
            }
        )
    }
}
