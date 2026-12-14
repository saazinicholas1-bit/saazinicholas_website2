package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun PasswordRecoveryScreen(
  targetUser: UserAccount?,
  onFindUser: (String, (Boolean, String?) -> Unit) -> Unit,
  onResetPassword: (String, String, (Boolean, String) -> Unit) -> Unit,
  onBackToLogin: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(onBack = onBackToLogin)
  val context = LocalContext.current

  var identifier by remember { mutableStateOf("admin") }
  var securityAnswer by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }

  var statusMessage by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }
  var isSuccess by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    item {
      Spacer(modifier = Modifier.height(24.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        IconButton(onClick = onBackToLogin) {
          Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Text(
          text = "School Password Recovery",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = UgandaGreenDark
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.25f))
        )
      ) {
        Column(modifier = Modifier.padding(20.dp)) {

          if (targetUser == null) {
            // STEP 1: Find Account
            Text(
              text = "Step 1: Identify Your Account",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGreenDark
            )
            Text(
              text = "Enter your username, registered email, Staff ID, or LIN",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
              value = identifier,
              onValueChange = {
                identifier = it
                statusMessage = null
              },
              label = { Text("Account Identifier") },
              leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = UgandaGreenPrimary) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("recovery_identifier_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = {
                if (identifier.isBlank()) {
                  statusMessage = "Please enter your username or email"
                  isError = true
                  return@Button
                }
                onFindUser(identifier) { success, err ->
                  if (!success) {
                    statusMessage = err
                    isError = true
                  } else {
                    statusMessage = null
                    isError = false
                  }
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("button_find_account"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Verify Account", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
          } else {
            // STEP 2: Security Verification & Reset
            Text(
              text = "Step 2: Security Question & Reset",
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = UgandaGreenDark
            )
            Text(
              text = "Account: ${targetUser.displayName} (${targetUser.role})",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = UgandaGold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Security question prompt
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(UgandaGreenPrimary.copy(alpha = 0.08f))
                .padding(12.dp)
            ) {
              Column {
                Text(
                  text = "Security Verification Question:",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = UgandaGreenDark
                )
                Text(
                  text = targetUser.securityQuestion,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = securityAnswer,
              onValueChange = {
                securityAnswer = it
                statusMessage = null
              },
              label = { Text("Your Security Answer") },
              leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = UgandaGreenPrimary) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("recovery_answer_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = newPassword,
              onValueChange = {
                newPassword = it
                statusMessage = null
              },
              label = { Text("New Password") },
              leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = UgandaGreenPrimary) },
              visualTransformation = PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("recovery_new_password_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = confirmPassword,
              onValueChange = {
                confirmPassword = it
                statusMessage = null
              },
              label = { Text("Confirm New Password") },
              leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = UgandaGreenPrimary) },
              visualTransformation = PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("recovery_confirm_password_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
              onClick = {
                if (securityAnswer.isBlank()) {
                  statusMessage = "Please enter your security answer"
                  isError = true
                  return@Button
                }
                if (newPassword.length < 6) {
                  statusMessage = "Password must be at least 6 characters"
                  isError = true
                  return@Button
                }
                if (newPassword != confirmPassword) {
                  statusMessage = "Passwords do not match"
                  isError = true
                  return@Button
                }

                onResetPassword(securityAnswer, newPassword) { success, msg ->
                  statusMessage = msg
                  isError = !success
                  isSuccess = success
                  if (success) {
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                  }
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("button_complete_reset"),
              colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text("Reset Password", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
          }

          if (statusMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (isError) Icons.Default.Lock else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.error else Color(0xFF137333),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = statusMessage ?: "",
                color = if (isError) MaterialTheme.colorScheme.error else Color(0xFF137333),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Back to Sign In", color = UgandaGreenPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
      Spacer(modifier = Modifier.height(32.dp))
    }
  }
}
