package com.pixel.callreminderprototype.feature.account

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.policy.ValidationPolicy
import kotlinx.coroutines.launch

@Composable
fun AccountCreationScreen(
    isSubmitting: Boolean = false,
    hasLocationPermission: () -> Boolean = { false },
    onDetectCity: suspend () -> Result<String> = { Result.failure(IllegalStateException("Location unavailable")) },
    onComplete: (UserAccount) -> Unit,
) {
    var firstName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var detectingCity by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    fun runCityDetection() {
        scope.launch {
            detectingCity = true
            onDetectCity()
                .onSuccess { detected ->
                    city = detected
                    errorMessage = null
                }
                .onFailure { err ->
                    errorMessage = err.message ?: "Unable to detect city."
                }
            detectingCity = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            runCityDetection()
        } else {
            errorMessage = "Location permission denied. Enter your city manually."
        }
    }

    fun submit() {
        val trimmedName = firstName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim().lowercase()
        val trimmedCity = city.trim()

        when {
            trimmedName.isEmpty() -> {
                errorMessage = "Please enter your first name."
                return
            }
            !ValidationPolicy.isValidPhone(trimmedPhone) -> {
                errorMessage = "Please enter a valid 10-digit phone number."
                return
            }
            !ValidationPolicy.isValidEmail(trimmedEmail) -> {
                errorMessage = "Please enter a valid email address."
                return
            }
            trimmedCity.isEmpty() -> {
                errorMessage = "Please enter your city."
                return
            }
        }

        errorMessage = null
        onComplete(
            UserAccount(
                firstName = trimmedName,
                phoneNumber = trimmedPhone,
                email = trimmedEmail,
                city = trimmedCity,
            )
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = RemindoColors.TanAccent,
        unfocusedBorderColor = RemindoColors.UniverseDivider,
        focusedLabelColor = RemindoColors.TanAccent,
        unfocusedLabelColor = Color.White.copy(alpha = 0.55f),
        focusedLeadingIconColor = RemindoColors.TanAccent,
        unfocusedLeadingIconColor = Color.White.copy(alpha = 0.6f),
        cursorColor = RemindoColors.TanAccent,
        focusedContainerColor = Color(0xFF0E0E11),
        unfocusedContainerColor = Color(0xFF0E0E11),
    )

    UniverseDustBackground {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Remin",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif,
                            color = Color.White,
                            letterSpacing = (-0.5).sp,
                        )
                        Text(
                            text = "DO",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            color = RemindoColors.TanAccent,
                        )
                    }

                    Text(
                        text = "Create your account",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Step 1 of 2 · Personalize your reminder calls, weather briefings, and Dropbuy alerts.",
                        fontSize = 13.5.sp,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("First Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { raw ->
                            phoneNumber = raw.filter { it.isDigit() }.take(10)
                        },
                        label = { Text("Phone Number") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Your City") },
                        leadingIcon = { Icon(Icons.Rounded.LocationCity, contentDescription = null) },
                        trailingIcon = {
                            if (detectingCity) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = RemindoColors.TanAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                IconButton(
                                    onClick = {
                                        if (hasLocationPermission()) {
                                            runCityDetection()
                                        } else {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = "Detect city",
                                        tint = RemindoColors.TanAccent,
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                submit()
                            }
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage!!,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFCA5A5),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { submit() },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RemindoColors.TanAccent,
                            contentColor = RemindoColors.TanInk,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(
                            text = if (isSubmitting) "Creating Account..." else "Create Account",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
