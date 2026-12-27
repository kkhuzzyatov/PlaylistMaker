package com.example.playlistmaker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(dark: Boolean, changeTheme: (Boolean) -> Unit) {
    val context = LocalContext.current
    val shareTitle = stringResource(R.string.settings_share)
    val emailTitle = stringResource(R.string.settings_email)
    val agreementTitle = stringResource(R.string.settings_agreement)
    val themeTitle = stringResource(R.string.settings_dark_theme)
    val shareMessage = stringResource(R.string.share_message)
    val recipient = stringResource(R.string.email_recipient)
    val emailSubject = stringResource(R.string.email_subject)
    val emailBody = stringResource(R.string.email_body)
    val offerUrl = stringResource(R.string.offer_url)

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Text(
            text = stringResource(R.string.settings_title),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 22.sp,
        )
        SettingsActionRow(shareTitle, Icons.Default.Share) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareMessage)
            }
            context.startActivity(Intent.createChooser(sendIntent, null))
        }
        SettingsActionRow(emailTitle, Icons.Default.Email) {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.fromParts("mailto", recipient, null)
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
                putExtra(Intent.EXTRA_SUBJECT, emailSubject)
                putExtra(Intent.EXTRA_TEXT, emailBody)
            }
            context.startActivity(emailIntent)
        }
        SettingsActionRow(agreementTitle, Icons.Default.Description) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(offerUrl)))
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            Text(themeTitle, modifier = Modifier.weight(1f).padding(start = 16.dp), color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
            Switch(checked = dark, onCheckedChange = changeTheme)
        }
    }
}

@Composable
private fun SettingsActionRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp).clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        Text(title, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}
