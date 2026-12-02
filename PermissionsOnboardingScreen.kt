package com.example.zoyaassistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PermissionsOnboardingScreen(
    permissionMap: Map<String, Boolean>,
    onRequestPermissions: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06070B))
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.padding(top = 36.dp)) {
            Text(
                text = "ZOYA",
                color = Color(0xFF38BDF8),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Give me the keys to your phone.",
                color = Color(0xFFF8FAFC),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 34.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "I run hands-free in the background. Grant these so I can hear you, call your contacts, and keep you posted.",
                color = Color(0xFF94A3B8),
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            PermissionRow("Microphone (RECORD_AUDIO)", "Real-time voice & wake-word 'Zoya'", permissionMap["android.permission.RECORD_AUDIO"] == true)
            PermissionRow("Contacts (READ_CONTACTS)", "Look up friends for calls & WhatsApp", permissionMap["android.permission.READ_CONTACTS"] == true)
            PermissionRow("Phone (CALL_PHONE)", "Place instant hands-free calls", permissionMap["android.permission.CALL_PHONE"] == true)
            PermissionRow("Notifications (POST_NOTIFICATIONS)", "Keep background voice service alive", permissionMap["POST_NOTIFICATIONS"] == true)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRequestPermissions,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8))
            ) {
                Text(
                    text = "Grant Permissions & Wake Zoya",
                    color = Color(0xFF06070B),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
            TextButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue Anyway", color = Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun PermissionRow(title: String, subtitle: String, granted: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
            .background(Color(0xFF0D1018), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color(0xFFF1F5F9), fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = Color(0xFF64748B), fontSize = 12.sp)
        }
        Text(
            text = if (granted) "Granted" else "Required",
            color = if (granted) Color(0xFF38BDF8) else Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
