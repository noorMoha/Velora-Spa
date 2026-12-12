package com.veloraspa.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veloraspa.app.R
import com.veloraspa.app.ui.theme.CardBackground
import com.veloraspa.app.ui.theme.DarkBrown
import com.veloraspa.app.ui.theme.PinkBackground
import com.veloraspa.app.ui.theme.SoftBrown
import com.veloraspa.app.ui.theme.VeloraspaTheme
import com.veloraspa.app.ui.viewmodel.AuthUiState
import com.veloraspa.app.ui.viewmodel.AuthViewModel

enum class LoginRole {
    CUSTOMER,
    ADMIN_STAFF
}

@Composable
fun LoginRoute(
    onLoginSuccess: (LoginRole) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onAdminPortalClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialRole: LoginRole = LoginRole.CUSTOMER,
    authViewModel: AuthViewModel? = null
) {
    val uiState by authViewModel?.uiState?.collectAsState()
        ?: remember { mutableStateOf(AuthUiState()) }

    LoginScreen(
        uiState = uiState,
        initialRole = initialRole,
        onClearMessages = { authViewModel?.clearMessages() },
        onLoginSubmit = { role, email, password ->
            if (authViewModel == null) {
                onLoginSuccess(role)
            } else {
                when (role) {
                    LoginRole.CUSTOMER -> {
                        authViewModel.loginCustomer(email, password) {
                            onLoginSuccess(LoginRole.CUSTOMER)
                        }
                    }

                    LoginRole.ADMIN_STAFF -> {
                        authViewModel.loginAdminOrStaff(email, password) {
                            onLoginSuccess(LoginRole.ADMIN_STAFF)
                        }
                    }
                }
            }
        },
        onForgotPasswordClick = onForgotPasswordClick,
        onSignUpClick = onSignUpClick,
        onAdminPortalClick = onAdminPortalClick,
        modifier = modifier
    )
}

@Composable
fun LoginScreen(
    uiState: AuthUiState = AuthUiState(),
    initialRole: LoginRole = LoginRole.CUSTOMER,
    onClearMessages: () -> Unit = {},
    onLoginSubmit: (LoginRole, String, String) -> Unit = { _, _, _ -> },
    onForgotPasswordClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onAdminPortalClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedRole by remember(initialRole) { mutableStateOf(initialRole) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val typography = MaterialTheme.typography
    val colorScheme = MaterialTheme.colorScheme

    val isCustomerSelected = selectedRole == LoginRole.CUSTOMER
    val isStaffSelected = selectedRole == LoginRole.ADMIN_STAFF

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.login_welcome_title),
                style = typography.titleLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = DarkBrown
            )

            Spacer(modifier = Modifier.height(18.dp))

            // شريط تبديل الدور: التبويب المختار DarkBrown والآخر CardBackground
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardBackground)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isCustomerSelected) DarkBrown else CardBackground)
                        .clickable {
                            selectedRole = LoginRole.CUSTOMER
                            onClearMessages()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.login_role_customer),
                        style = typography.bodyLarge.copy(
                            fontWeight = if (isCustomerSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = if (isCustomerSelected) Color.White else DarkBrown
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isStaffSelected) DarkBrown else CardBackground)
                        .clickable {
                            selectedRole = LoginRole.ADMIN_STAFF
                            onClearMessages()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.login_role_admin_staff),
                        style = typography.bodyLarge.copy(
                            fontWeight = if (isStaffSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = if (isStaffSelected) Color.White else DarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    onClearMessages()
                },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.login_email_placeholder),
                        style = typography.bodyLarge,
                        color = SoftBrown
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DarkBrown,
                    unfocusedBorderColor = DarkBrown,
                    focusedTextColor = DarkBrown,
                    unfocusedTextColor = DarkBrown,
                    cursorColor = DarkBrown
                ),
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(54.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onClearMessages()
                },
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.login_password_placeholder),
                        style = typography.bodyLarge,
                        color = SoftBrown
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
                            tint = DarkBrown
                        )
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DarkBrown,
                    unfocusedBorderColor = DarkBrown,
                    focusedTextColor = DarkBrown,
                    unfocusedTextColor = DarkBrown,
                    cursorColor = DarkBrown
                ),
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
                    modifier = Modifier.fillMaxWidth(0.88f)
                )
            }

            uiState.infoMessage?.let { info ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = info,
                    style = typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = DarkBrown,
                    modifier = Modifier.fillMaxWidth(0.88f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.fillMaxWidth(0.88f),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = stringResource(id = R.string.login_forget_password),
                    style = typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = DarkBrown,
                    modifier = Modifier
                        .clickable { onForgotPasswordClick() }
                        .padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { onLoginSubmit(selectedRole, email.trim(), password) },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBrown,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.login_button_text),
                        style = typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.login_no_account_prefix),
                    style = typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = DarkBrown
                )
                Text(
                    text = stringResource(id = R.string.login_sign_up),
                    style = typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = DarkBrown,
                    modifier = Modifier.clickable { onSignUpClick() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.login_admin_portal_access),
                style = typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textDecoration = TextDecoration.Underline
                ),
                color = DarkBrown,
                modifier = Modifier.clickable { onAdminPortalClick() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    VeloraspaTheme {
        LoginScreen()
    }
}