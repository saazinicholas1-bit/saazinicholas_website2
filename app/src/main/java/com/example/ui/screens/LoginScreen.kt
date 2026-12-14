package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.theme.UgandaGold
import com.example.ui.theme.UgandaGreenDark
import com.example.ui.theme.UgandaGreenPrimary

@Composable
fun LoginScreen(
  onLogin: (String, String, (Boolean, String?) -> Unit) -> Unit,
  onQuickLogin: (UserRole) -> Unit,
  onForgotPassword: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var identifier by remember { mutableStateOf("admin") }
  var password by remember { mutableStateOf("password123") }
  var passwordVisible by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isLoading by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    item {
      Spacer(modifier = Modifier.height(32.dp))
      // School Crest Header
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .border(3.dp, UgandaGold, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Image(
          painter = painterResource(id = R.drawable.ic_school_crest),
          contentDescription = "EduTrack Uganda Crest",
          modifier = Modifier.fillMaxSize()
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "EDUTRACK UGANDA",
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = UgandaGreenDark,
        letterSpacing = 1.sp
      )
      Text(
        text = "Ministry of Education & Sports • School Portal",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = UgandaGold
      )

      Spacer(modifier = Modifier.height(24.dp))
    }

    // Login Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = androidx.compose.ui.graphics.SolidColor(UgandaGreenPrimary.copy(alpha = 0.25f))
        )
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "Sign In to Your Account",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = UgandaGreenDark
          )
          Text(
            text = "Enter your username, email, or LIN/Staff ID",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Identifier input
          OutlinedTextField(
            value = identifier,
            onValueChange = {
              identifier = it
              errorMessage = null
            },
            label = { Text("Username / Email / Staff ID / LIN") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = UgandaGreenPrimary) },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_identifier_input")
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Password input
          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              errorMessage = null
            },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = UgandaGreenPrimary) },
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = "Toggle password visibility"
                )
              }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("login_password_input")
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = errorMessage ?: "",
              color = MaterialTheme.colorScheme.error,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          // Forgot Password Link
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            TextButton(
              onClick = onForgotPassword,
              modifier = Modifier.testTag("button_forgot_password")
            ) {
              Text(
                text = "Forgot Password?",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = UgandaGreenPrimary
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Sign In Button
          Button(
            onClick = {
              if (identifier.isBlank() || password.isBlank()) {
                errorMessage = "Please enter both identifier and password"
                return@Button
              }
              isLoading = true
              onLogin(identifier, password) { success, err ->
                isLoading = false
                if (!success) {
                  errorMessage = err ?: "Sign in failed"
                } else {
                  Toast.makeText(context, "Sign in successful!", Toast.LENGTH_SHORT).show()
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("button_sign_in"),
            colors = ButtonDefaults.buttonColors(containerColor = UgandaGreenPrimary),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Sign In", fontSize = 15.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Quick Role Demo Switcher
    item {
      Spacer(modifier = Modifier.height(20.dp))
      HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Quick Demo Access (Select Role to Test):",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        DemoRoleChip(
          title = "Admin",
          subtitle = "Headteacher",
          icon = Icons.Default.AdminPanelSettings,
          color = UgandaGreenPrimary,
          onClick = { onQuickLogin(UserRole.ADMIN) },
          testTag = "demo_login_admin",
          modifier = Modifier.weight(1f)
        )
        DemoRoleChip(
          title = "Teacher",
          subtitle = "Tr. Musoke",
          icon = Icons.Default.School,
          color = UgandaGold,
          onClick = { onQuickLogin(UserRole.TEACHER) },
          testTag = "demo_login_teacher",
          modifier = Modifier.weight(1f)
        )
        DemoRoleChip(
          title = "Learner",
          subtitle = "Kato Ivan",
          icon = Icons.Default.Person,
          color = Color(0xFF2B6CB0),
          onClick = { onQuickLogin(UserRole.LEARNER) },
          testTag = "demo_login_learner",
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(32.dp))
    }
  }
}

@Composable
fun DemoRoleChip(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  color: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(color.copy(alpha = 0.12f))
      .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
      .padding(vertical = 10.dp, horizontal = 6.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.height(4.dp))
      Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
      Text(subtitle, fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center)
    }
  }
}
