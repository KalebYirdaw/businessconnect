package com.example.businessconnect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

val SECURITY_QUESTIONS = listOf(
    "What was the name of your first pet?",
    "In what city were you born?",
    "What was the name of your first school?",
    "What is your mother's maiden name?",
    "What was your childhood nickname?"
)

private enum class AuthMode { SIGN_IN, REGISTER, FORGOT }

@Composable
fun SignInScreen(
    onSignIn: (String, String) -> Unit,
    onRegister: (username: String, password: String, question: String, answer: String) -> Unit,
    onLookupQuestion: suspend (String) -> String?,
    onResetPassword: suspend (username: String, answer: String, newPassword: String) -> String?,
    errorMessage: String?
) {
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // Registration: recovery question
    var question by remember { mutableStateOf(SECURITY_QUESTIONS.first()) }
    var answer by remember { mutableStateOf("") }
    var questionMenu by remember { mutableStateOf(false) }

    // Forgot password
    var recoveryQuestion by remember { mutableStateOf<String?>(null) }
    var forgotMessage by remember { mutableStateOf<String?>(null) }
    var forgotSuccess by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }

    fun switchTo(newMode: AuthMode) {
        mode = newMode
        password = ""
        confirmPassword = ""
        answer = ""
        recoveryQuestion = null
        forgotMessage = null
        attempted = false
    }

    val visual: VisualTransformation =
        if (showPassword) VisualTransformation.None else PasswordVisualTransformation()

    val usernameError = if (attempted || username.isNotBlank()) Validators.username(username) else null
    val passwordError =
        if (mode != AuthMode.SIGN_IN && (attempted || password.isNotBlank())) Validators.password(password) else null
    val confirmError =
        if (mode != AuthMode.SIGN_IN && (attempted || confirmPassword.isNotBlank()) && confirmPassword != password)
            "Passwords do not match" else null
    val answerError =
        if (mode == AuthMode.REGISTER && (attempted || answer.isNotBlank()) && answer.trim().length < 2)
            "Enter an answer you will remember" else null

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppLogo(size = 76.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Eyes and Ears",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when (mode) {
                    AuthMode.SIGN_IN -> "Sign in to your workspace"
                    AuthMode.REGISTER -> "Create an account"
                    AuthMode.FORGOT -> "Reset your password"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        isError = usernameError != null && mode == AuthMode.REGISTER,
                        supportingText = if (usernameError != null && mode == AuthMode.REGISTER) {
                            { Text(usernameError) }
                        } else null,
                        enabled = !(mode == AuthMode.FORGOT && recoveryQuestion != null),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // -------- FORGOT PASSWORD --------
                    if (mode == AuthMode.FORGOT) {

                        if (recoveryQuestion == null) {

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Enter your username and answer the recovery question you chose when you registered.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                        } else {

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = recoveryQuestion ?: "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = answer,
                                onValueChange = { answer = it },
                                label = { Text("Your answer") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("New password") },
                                singleLine = true,
                                visualTransformation = visual,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = passwordError != null,
                                supportingText = if (passwordError != null) { { Text(passwordError) } } else null,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Confirm new password") },
                                singleLine = true,
                                visualTransformation = visual,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = confirmError != null,
                                supportingText = if (confirmError != null) { { Text(confirmError) } } else null,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                    } else {

                        // -------- SIGN IN / REGISTER PASSWORD --------
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = visual,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            isError = passwordError != null,
                            supportingText = if (passwordError != null) { { Text(passwordError) } } else null,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (mode == AuthMode.REGISTER) {

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Confirm password") },
                                singleLine = true,
                                visualTransformation = visual,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = confirmError != null,
                                supportingText = if (confirmError != null) { { Text(confirmError) } } else null,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Recovery question (used if you forget your password)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { questionMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(question, maxLines = 1)
                                }
                                DropdownMenu(
                                    expanded = questionMenu,
                                    onDismissRequest = { questionMenu = false }
                                ) {
                                    SECURITY_QUESTIONS.forEach { q ->
                                        DropdownMenuItem(
                                            text = { Text(q) },
                                            onClick = { question = q; questionMenu = false }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = answer,
                                onValueChange = { answer = it },
                                label = { Text("Answer") },
                                singleLine = true,
                                isError = answerError != null,
                                supportingText = if (answerError != null) { { Text(answerError) } } else null,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // -------- MESSAGES --------
                    val message = forgotMessage ?: errorMessage
                    if (!message.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = message,
                            color = if (forgotSuccess) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // -------- MAIN BUTTON --------
                    Button(
                        onClick = {
                            attempted = true
                            when (mode) {

                                AuthMode.SIGN_IN ->
                                    onSignIn(username.trim(), password)

                                AuthMode.REGISTER -> {
                                    val ok = Validators.username(username) == null &&
                                            Validators.password(password) == null &&
                                            confirmPassword == password &&
                                            answer.trim().length >= 2
                                    if (ok) onRegister(username.trim(), password, question, answer)
                                }

                                AuthMode.FORGOT -> {
                                    if (recoveryQuestion == null) {
                                        scope.launch {
                                            val q = onLookupQuestion(username.trim())
                                            if (q.isNullOrBlank()) {
                                                forgotSuccess = false
                                                forgotMessage =
                                                    "No recovery question found for that username. " +
                                                            "If you never set one, you'll need to create a new account."
                                            } else {
                                                forgotMessage = null
                                                recoveryQuestion = q
                                                attempted = false
                                            }
                                        }
                                    } else {
                                        val ok = answer.isNotBlank() &&
                                                Validators.password(password) == null &&
                                                confirmPassword == password
                                        if (ok) {
                                            scope.launch {
                                                val err = onResetPassword(username.trim(), answer, password)
                                                if (err == null) {
                                                    switchTo(AuthMode.SIGN_IN)
                                                    forgotSuccess = true
                                                    forgotMessage = "Password updated. You can sign in now."
                                                } else {
                                                    forgotSuccess = false
                                                    forgotMessage = err
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = when (mode) {
                            AuthMode.SIGN_IN -> username.isNotBlank() && password.isNotBlank()
                            AuthMode.REGISTER -> username.isNotBlank() && password.isNotBlank()
                            AuthMode.FORGOT -> username.isNotBlank()
                        }
                    ) {
                        Text(
                            text = when (mode) {
                                AuthMode.SIGN_IN -> "Sign In"
                                AuthMode.REGISTER -> "Register"
                                AuthMode.FORGOT ->
                                    if (recoveryQuestion == null) "Continue" else "Reset Password"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (mode == AuthMode.SIGN_IN) {
                        TextButton(onClick = { switchTo(AuthMode.FORGOT) }) {
                            Text("Forgot password?")
                        }
                    }

                    TextButton(
                        onClick = {
                            switchTo(if (mode == AuthMode.SIGN_IN) AuthMode.REGISTER else AuthMode.SIGN_IN)
                        }
                    ) {
                        Text(
                            text = if (mode == AuthMode.SIGN_IN)
                                "Don't have an account? Register"
                            else
                                "Back to sign in"
                        )
                    }
                }
            }
        }
    }
}
