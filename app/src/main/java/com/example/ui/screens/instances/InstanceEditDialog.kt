package com.example.ui.screens.instances

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InstanceType
import com.example.data.model.ServerInstance
import com.example.security.KeystoreManager
import com.example.ui.components.ServerBadge
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.utils.UrlUtils
import kotlinx.coroutines.launch

@Composable
fun InstanceEditDialog(
    instanceToEdit: ServerInstance? = null,
    onDismiss: () -> Unit,
    onTestConnection: suspend (ServerInstance) -> Pair<Boolean, String>,
    onSave: (
        id: String?,
        name: String,
        type: InstanceType,
        baseUrl: String,
        apiKey: String,
        basicAuthUser: String?,
        basicAuthPass: String?,
        allowSelfSigned: Boolean,
        isDefault: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(instanceToEdit?.name ?: "") }
    var type by remember { mutableStateOf(instanceToEdit?.type ?: InstanceType.RADARR) }
    var baseUrl by remember { mutableStateOf(instanceToEdit?.baseUrl ?: "") }
    var apiKey by remember {
        mutableStateOf(instanceToEdit?.let { KeystoreManager.decrypt(it.encryptedApiKey) } ?: "")
    }
    var basicAuthUser by remember { mutableStateOf(instanceToEdit?.basicAuthUsername ?: "") }
    var basicAuthPass by remember {
        mutableStateOf(instanceToEdit?.encryptedBasicAuthPassword?.let { KeystoreManager.decrypt(it) } ?: "")
    }
    var allowSelfSigned by remember { mutableStateOf(instanceToEdit?.allowSelfSignedCerts ?: false) }
    var isDefault by remember { mutableStateOf(instanceToEdit?.isDefault ?: false) }

    var showPassword by remember { mutableStateOf(false) }
    var showAuthPass by remember { mutableStateOf(false) }

    var testLoading by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.95f),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (instanceToEdit == null) "Add Server" else "Edit Server",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        // Demo prefill
                        name = if (type == InstanceType.RADARR) "Home Radarr" else "Home Sonarr"
                        baseUrl = if (type == InstanceType.RADARR) "http://192.168.1.100:7878" else "http://192.168.1.100:8989"
                        apiKey = "abc123demo987xyz456"
                    }
                ) {
                    Text("Pre-fill Sample", fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                // Instance Type Selector
                Text(
                    text = "Service Type",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InstanceType.values().forEach { instType ->
                        Surface(
                            onClick = {
                                type = instType
                                if (baseUrl.isBlank()) {
                                    baseUrl = "http://192.168.1.100:${instType.defaultPort}"
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (type == instType) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = type == instType,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                ServerBadge(type = instType)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Server Name") },
                    placeholder = { Text("e.g. Living Room ${type.displayName}") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("instance_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Base URL
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("http://192.168.1.100:${type.defaultPort}") },
                    supportingText = {
                        Text("Supports IP, domain, and subpaths (e.g. /sonarr)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("instance_url_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // API Key
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key") },
                    placeholder = { Text("Found in Settings > General") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle API key visibility"
                            )
                        }
                    },
                    supportingText = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Secured via AndroidKeyStore AES-256 GCM", fontSize = 11.sp)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("instance_apikey_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Optional Basic Auth
                Text(
                    text = "Optional Basic Authentication",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = basicAuthUser,
                        onValueChange = { basicAuthUser = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("instance_basic_user_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = basicAuthPass,
                        onValueChange = { basicAuthPass = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showAuthPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showAuthPass = !showAuthPass }) {
                                Icon(
                                    imageVector = if (showAuthPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("instance_basic_pass_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Allow Self-Signed Certificates toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Allow Self-Signed Certs", fontWeight = FontWeight.Medium)
                        Text(
                            "Trust untrusted HTTPS SSL certificates",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = allowSelfSigned,
                        onCheckedChange = { allowSelfSigned = it },
                        modifier = Modifier.testTag("self_signed_cert_switch")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Test Connection Section
                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            testLoading = true
                            testResult = null
                            val tempInstance = ServerInstance(
                                id = instanceToEdit?.id ?: "temp",
                                name = name.ifBlank { type.displayName },
                                type = type,
                                baseUrl = UrlUtils.normalizeUrl(baseUrl),
                                encryptedApiKey = KeystoreManager.encrypt(apiKey),
                                basicAuthUsername = basicAuthUser.ifBlank { null },
                                encryptedBasicAuthPassword = if (basicAuthPass.isNotBlank()) KeystoreManager.encrypt(basicAuthPass) else null,
                                allowSelfSignedCerts = allowSelfSigned
                            )
                            val res = onTestConnection(tempInstance)
                            testResult = res
                            testLoading = false
                        }
                    },
                    enabled = !testLoading && baseUrl.isNotBlank() && apiKey.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_connection_button")
                ) {
                    if (testLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Testing GET /api/v3/system/status...")
                    } else {
                        Text("Test Connection")
                    }
                }

                // Test feedback banner
                testResult?.let { (success, message) ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (success) StatusSuccess.copy(alpha = 0.15f) else StatusDanger.copy(alpha = 0.15f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (success) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (success) StatusSuccess else StatusDanger,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (success) StatusSuccess else StatusDanger
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        instanceToEdit?.id,
                        name.ifBlank { "${type.displayName} Server" },
                        type,
                        UrlUtils.normalizeUrl(baseUrl),
                        apiKey,
                        basicAuthUser.ifBlank { null },
                        basicAuthPass.ifBlank { null },
                        allowSelfSigned,
                        isDefault
                    )
                    onDismiss()
                },
                enabled = baseUrl.isNotBlank() && apiKey.isNotBlank(),
                modifier = Modifier.testTag("save_instance_button")
            ) {
                Text("Save Server")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_instance_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
