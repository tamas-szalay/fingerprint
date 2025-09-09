package com.example.fingerprint

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fingerprint.ui.theme.FingerprintTheme
import com.ts.fingerprint.DeviceIdentifier
import com.ts.fingerprint.DeviceIdentifierCallback

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            FingerprintTheme {
                var deviceIdValue by remember { mutableStateOf<String?>(null) }
                var errorMessage by remember { mutableStateOf<String?>(null) }
                val context = LocalContext.current

                LaunchedEffect(Unit) {
                    val callback = object : DeviceIdentifierCallback {
                        override fun onSuccess(deviceId: String) {
                            deviceIdValue = deviceId
                            errorMessage = null
                        }

                        override fun onError(error: Error) {
                            errorMessage = error.message
                        }
                    }

                    DeviceIdentifier.getDeviceId(context, callback)
                }

                DeviceIdScreen(value = deviceIdValue, error = errorMessage)
            }
        }
    }
}

@Composable
fun DeviceIdScreen(value: String?, error: String?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Device ID:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)

        when {
            error != null -> {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            value == null -> {
                CircularProgressIndicator(
                    modifier = Modifier
                        .width(48.dp)
                        .padding(top = 16.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
            else -> {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true, name = "Device ID Loading")
@Composable
fun DeviceIdLoadingPreview() {
    FingerprintTheme {
        DeviceIdScreen(null, null)
    }
}

@Preview(showBackground = true, name = "Device ID Loaded")
@Composable
fun DeviceIdLoadedPreview() {
    FingerprintTheme {
        DeviceIdScreen("abcdef1234567890", null)
    }
}

@Preview(showBackground = true, name = "Device ID Error")
@Composable
fun DeviceIdErrorPreview() {
    FingerprintTheme {
        DeviceIdScreen(null, "Failed to fetch ID.")
    }
}