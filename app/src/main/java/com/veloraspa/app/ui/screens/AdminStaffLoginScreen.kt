package com.veloraspa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veloraspa.app.R
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.AuthUiState
import com.veloraspa.app.ui.viewmodel.AuthViewModel

@Composable
fun AdminStaffLoginRoute(
    onSwitchToCustomer: () -> Unit,
    onSignInAsStaff: () -> Unit,
    onContactHrClick: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel? = null
) {
    val uiState by authViewModel?.uiState?.collectAsState()
        ?: remember { mutableStateOf(AuthUiState()) }

    AdminStaffLoginScreen(
        uiState = uiState,
        onClearMessages = { authViewModel?.clearMessages() },
        onSwitchToCustomer = onSwitchToCustomer,
        onSignInAsStaff = { emailOrId, password ->
            if (authViewModel == null) {
                onSignInAsStaff()
            } else {
                authViewModel.loginAdminOrStaff(emailOrId, password) {
                    onSignInAsStaff()
                }
            }
        },
        onContactHrClick = onContactHrClick,
        modifier = modifier
    )
}

@Composable
fun AdminStaffLoginScreen(
    uiState: AuthUiState = AuthUiState(),
    onClearMessages: () -> Unit = {},
    onSwitchToCustomer: () -> Unit = {},
    onSignInAsStaff: (String, String) -> Unit = { _, _ -> },
    onContactHrClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var employeeEmailOrId by remember { mutableStateOf("") }
    var accessPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = colorScheme.primary,
        unfocusedBorderColor = colorScheme.primary,
        focusedTextColor = colorScheme.onBackground,
        unfocusedTextColor = colorScheme.onBackground,
        cursorColor = colorScheme.primary
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            onClearMessages()
                            onSwitchToCustomer()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.role_customer),
                        style = typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.role_admin_staff),
                        style = typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = stringResource(id = R.string.staff_login_title),
                style = typography.titleLarge.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 36.sp
                ),
                textAlign = TextAlign.Center,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(id = R.string.staff_login_subtitle),
                style = typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(44.dp))

            OutlinedTextField(
                value = employeeEmailOrId,
                onValueChange = {
                    employeeEmailOrId = it
                    onClearMessages()
                },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.staff_email_or_id_placeholder),
                        style = typography.bodyLarge,
                        color = colorScheme.secondary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(28.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(54.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = accessPassword,
                onValueChange = {
                    accessPassword = it
                    onClearMessages()
                },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.staff_password_placeholder),
                        style = typography.bodyLarge,
                        color = colorScheme.secondary
                    )
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    val description = if (passwordVisible) {
                        stringResource(id = R.string.hide_password)
                    } else {
                        stringResource(id = R.string.show_password)
                    }
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = icon,
                            contentDescription = description,
                            tint = colorScheme.onBackground
                        )
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(54.dp)
            )

            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    style = typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.88f)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Button(
                onClick = { onSignInAsStaff(employeeEmailOrId, accessPassword) },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.sign_in_as_staff),
                        style = typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val forgotPrefix = stringResource(id = R.string.forgot_staff_credentials_prefix)
            val contactHrLabel = stringResource(id = R.string.contact_hr)
            val hrText = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                ) {
                    append(forgotPrefix)
                }
                withStyle(
                    style = SpanStyle(
                        color = colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(contactHrLabel)
                }
            }

            Text(
                text = hrText,
                modifier = Modifier.clickable { onContactHrClick() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminStaffLoginScreenPreview() {
    VeloraspaTheme {
        AdminStaffLoginScreen()
    }
}