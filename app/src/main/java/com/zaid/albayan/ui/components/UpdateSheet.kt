package com.zaid.albayan.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.update.UpdateInfo

/** Bottom sheet shown when a newer release exists. "تحديث" opens the GitHub release page. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(info: UpdateInfo, downloadPct: Int?, onUpdate: () -> Unit, onLater: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onLater) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp).testTag("update_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = Emerald600)
            Text("تحديث جديد متاح", style = MaterialTheme.typography.titleLarge)
            Text("الإصدار ${info.versionName}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            if (info.notes.isNotBlank()) {
                Text(info.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (downloadPct != null) {
                Spacer(Modifier.height(6.dp))
                if (downloadPct >= 0) {
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { downloadPct / 100f },
                        modifier = Modifier.fillMaxWidth().testTag("update_download_progress")
                    )
                    Text("جارِ تنزيل التحديث… $downloadPct%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth().testTag("update_download_progress"))
                    Text("جارِ تنزيل التحديث…", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onLater, enabled = downloadPct == null, modifier = Modifier.weight(1f).testTag("update_later")) { Text("لاحقاً") }
                Button(
                    onClick = onUpdate,
                    enabled = downloadPct == null,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    modifier = Modifier.weight(1f).testTag("update_now")
                ) { Text(if (downloadPct != null) "جارِ التنزيل" else "تحديث") }
            }
        }
    }
}
