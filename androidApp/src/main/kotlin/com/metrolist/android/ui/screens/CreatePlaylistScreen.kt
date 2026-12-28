/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */
package com.metrolist.android.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.viewmodels.LibraryViewModel
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.create_playlist
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.local_playlist
import com.metrolist.shared.generated.resources.playlist_name
import com.metrolist.shared.state.GlobalYouTubeRepository
import org.jetbrains.compose.resources.stringResource
import org.koin.androidx.compose.koinViewModel

/** Create tab from the dual-player design: creates a real Metrolist playlist. */
@Composable
fun CreatePlaylistScreen(
    viewModel: LibraryViewModel = koinViewModel(),
    onCreated: () -> Unit = {},
) {
    val context = LocalContext.current
    val errorText = stringResource(Res.string.error_occurred)
    var name by remember { mutableStateOf("") }
    val remoteAvailable = remember { GlobalYouTubeRepository.instance.canManagePlaylists() }
    var local by remember { mutableStateOf(!remoteAvailable) }
    var busy by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.create_playlist),
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(Res.string.playlist_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        )
        if (remoteAvailable) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(Res.string.local_playlist), color = Color.White)
                Switch(checked = local, onCheckedChange = { local = it })
            }
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = {
                if (name.isBlank() || busy) return@Button
                busy = true
                viewModel.createPlaylist(name.trim(), local) { result ->
                    busy = false
                    if (result.isSuccess) {
                        name = ""
                        onCreated()
                    } else {
                        Toast.makeText(context, errorText, Toast.LENGTH_LONG).show()
                    }
                }
            },
            enabled = name.isNotBlank() && !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(999.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1ED760),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF2A2A2A),
                    disabledContentColor = Color(0xFFB3B3B3),
                ),
        ) {
            Text(stringResource(Res.string.create_playlist), fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Your Library",
            color = Color(0xFFB3B3B3),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
