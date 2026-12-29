package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.security.AdminCredentialManager
import com.example.data.security.AdminCredentialRecord
import com.example.ui.components.relayTextFieldColors
import com.example.ui.theme.BrightVermilion
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.DeepRuby
import com.example.ui.theme.EmberBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.ImperialCrimson
import com.example.ui.theme.JadeActive
import com.example.ui.theme.LacquerElevated
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverWhite
import com.example.ui.theme.WarmMist

private enum class AdminAuthStep {
    FIRST_RUN_SETUP,
    CREDENTIALS,
    SECURITY_QUESTION,
}

@Composable
fun AdminLoginDialog(
    localAdminRecord: AdminCredentialRecord,
    onSaveInitialCredentials: (
        adminUserId: String,
        rawPassword: String,
        securityQuestion: String,
        rawSecurityAnswer: String,
    ) -> Unit,
    onAdminSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isConfigured = AdminCredentialManager.isAdminConfigured(localAdminRecord)
    var step by remember(isConfigured) {
        mutableStateOf(
            if (isConfigured) AdminAuthStep.CREDENTIALS else AdminAuthStep.FIRST_RUN_SETUP
        )
    }

    var setupId by remember { mutableStateOf("") }
    var setupPassword by remember { mutableStateOf("") }
    var setupQuestion by remember {
        mutableStateOf(AdminCredentialManager.defaultSecurityQuestions.first())
    }
    var setupAnswer by remember { mutableStateOf("") }
    var setupMessage by remember { mutableStateOf<String?>(null) }

    var enteredId by remember { mutableStateOf("") }
    var enteredPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var enteredAnswer by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var lockedUntilMillis by remember { mutableLongStateOf(0L) }

    val clipboard = LocalClipboardManager.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = LacquerSurface,
            border = BorderStroke(
                1.2.dp,
                Brush.linearGradient(listOf(MoltenGold, ImperialCrimson, GoldBorder)),
            ),
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(listOf(LacquerElevated, EmberBlack)),
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = MoltenGold,
                        )
                        Text(
                            text = when (step) {
                                AdminAuthStep.FIRST_RUN_SETUP -> "SETUP ADMIN VAULT"
                                AdminAuthStep.CREDENTIALS -> "ADMIN LOGIN"
                                AdminAuthStep.SECURITY_QUESTION -> "SECURITY CHECK"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_admin_login_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close admin login",
                            tint = WarmMist,
                        )
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrightVermilion.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, BrightVermilion.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrightVermilion,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                if (setupMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = JadeActive.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, JadeActive.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = setupMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = JadeActive,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally { it / 6 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally { -it / 6 })
                    },
                    label = "admin_auth_step",
                ) { activeStep ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (activeStep) {
                            AdminAuthStep.FIRST_RUN_SETUP -> {
                                Text(
                                    text = "Create high-strength Admin credentials. Salted & PBKDF2-hashed locally on-device.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmMist,
                                )

                                OutlinedButton(
                                    onClick = {
                                        val generated = AdminCredentialManager.generateHighSecurityCredentials(
                                            securityQuestion = setupQuestion,
                                        )
                                        setupId = generated.adminUserId
                                        setupPassword = generated.password
                                        setupQuestion = generated.securityQuestion
                                        setupAnswer = generated.securityAnswer
                                        errorMessage = null
                                        setupMessage = "Generated credentials ready. Copy & save them first."
                                    },
                                    border = BorderStroke(1.dp, GoldBorder),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_admin_credentials_button"),
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MoltenGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generate Credentials", color = ChampagneGold)
                                }

                                OutlinedTextField(
                                    value = setupId,
                                    onValueChange = { setupId = it },
                                    label = { Text("Admin User ID") },
                                    placeholder = { Text("e.g. DPY-ADM-K9P4M7Q2") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("setup_admin_id_input"),
                                )

                                OutlinedTextField(
                                    value = setupPassword,
                                    onValueChange = { setupPassword = it },
                                    label = { Text("Password (min 10 chars)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("setup_admin_password_input"),
                                )

                                OutlinedTextField(
                                    value = setupQuestion,
                                    onValueChange = { setupQuestion = it },
                                    label = { Text("Security Question") },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("setup_security_question_input"),
                                )

                                OutlinedTextField(
                                    value = setupAnswer,
                                    onValueChange = { setupAnswer = it },
                                    label = { Text("Security Answer") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("setup_security_answer_input"),
                                )

                                if (setupId.isNotBlank() && setupPassword.isNotBlank() && setupAnswer.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            val summary = buildString {
                                                appendLine("Dragon Pay Admin Credentials")
                                                appendLine("User ID: $setupId")
                                                appendLine("Password: $setupPassword")
                                                appendLine("Security Question: $setupQuestion")
                                                appendLine("Security Answer: $setupAnswer")
                                            }
                                            clipboard.setText(AnnotatedString(summary))
                                            setupMessage = "Copied credentials to clipboard."
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MoltenGold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Credentials", color = ChampagneGold)
                                    }
                                }

                                Button(
                                    onClick = {
                                        errorMessage = null
                                        when {
                                            setupId.trim().length < 6 ->
                                                errorMessage = "Admin User ID must be at least 6 characters."
                                            setupPassword.length < 10 ->
                                                errorMessage = "Password must be at least 10 characters."
                                            setupQuestion.trim().length < 6 ->
                                                errorMessage = "Enter a valid security question."
                                            setupAnswer.trim().length < 4 ->
                                                errorMessage = "Security answer must be at least 4 characters."
                                            else -> {
                                                onSaveInitialCredentials(
                                                    setupId,
                                                    setupPassword,
                                                    setupQuestion,
                                                    setupAnswer,
                                                )
                                                setupMessage = "Vault locked. Sign in with your Admin ID & Password."
                                                step = AdminAuthStep.CREDENTIALS
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = JadeActive,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_admin_setup_button"),
                                ) {
                                    Text("SAVE & LOCK VAULT", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            AdminAuthStep.CREDENTIALS -> {
                                Text(
                                    text = "Step 1 of 2 — Enter your Admin ID and Password.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmMist,
                                )

                                OutlinedTextField(
                                    value = enteredId,
                                    onValueChange = { enteredId = it },
                                    label = { Text("Admin User ID") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_login_id_input"),
                                )

                                OutlinedTextField(
                                    value = enteredPassword,
                                    onValueChange = { enteredPassword = it },
                                    label = { Text("Admin Password") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    visualTransformation = if (showPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                                tint = WarmMist,
                                            )
                                        }
                                    },
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_login_password_input"),
                                )

                                Button(
                                    onClick = {
                                        val now = System.currentTimeMillis()
                                        if (now < lockedUntilMillis) {
                                            val waitSec = ((lockedUntilMillis - now) / 1000L).coerceAtLeast(1L)
                                            errorMessage = "Locked. Wait ${waitSec}s before retrying."
                                            return@Button
                                        }
                                        val ok = AdminCredentialManager.verifyIdAndPassword(
                                            enteredId = enteredId,
                                            enteredPassword = enteredPassword,
                                            localRecord = localAdminRecord,
                                        )
                                        if (ok) {
                                            errorMessage = null
                                            setupMessage = null
                                            failedAttempts = 0
                                            enteredPassword = ""
                                            step = AdminAuthStep.SECURITY_QUESTION
                                        } else {
                                            failedAttempts += 1
                                            if (failedAttempts >= 5) {
                                                lockedUntilMillis = System.currentTimeMillis() + 30_000L
                                                failedAttempts = 0
                                                errorMessage = "Too many attempts. Locked for 30s."
                                            } else {
                                                errorMessage = "Invalid Admin ID or Password."
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ImperialCrimson,
                                        contentColor = SilverWhite,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("admin_login_verify_button"),
                                ) {
                                    Icon(Icons.Default.Key, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("CONTINUE", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            AdminAuthStep.SECURITY_QUESTION -> {
                                val question = AdminCredentialManager.activeSecurityQuestion(localAdminRecord)
                                Text(
                                    text = "Step 2 of 2 — Answer your security question.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmMist,
                                )

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = DeepRuby.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, GoldBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.HelpOutline,
                                            contentDescription = null,
                                            tint = MoltenGold,
                                        )
                                        Text(
                                            text = question,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = enteredAnswer,
                                    onValueChange = { enteredAnswer = it },
                                    label = { Text("Security Answer") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = relayTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_security_answer_input"),
                                )

                                Button(
                                    onClick = {
                                        val now = System.currentTimeMillis()
                                        if (now < lockedUntilMillis) {
                                            val waitSec = ((lockedUntilMillis - now) / 1000L).coerceAtLeast(1L)
                                            errorMessage = "Locked. Wait ${waitSec}s before retrying."
                                            return@Button
                                        }
                                        val ok = AdminCredentialManager.verifySecurityAnswer(
                                            enteredAnswer = enteredAnswer,
                                            localRecord = localAdminRecord,
                                        )
                                        if (ok) {
                                            errorMessage = null
                                            enteredAnswer = ""
                                            onAdminSuccess()
                                        } else {
                                            failedAttempts += 1
                                            if (failedAttempts >= 5) {
                                                lockedUntilMillis = System.currentTimeMillis() + 30_000L
                                                failedAttempts = 0
                                                errorMessage = "Locked for 30s."
                                            } else {
                                                errorMessage = "Incorrect security answer."
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = JadeActive,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("admin_verify_question_button"),
                                ) {
                                    Text("UNLOCK ADMIN PANEL", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
