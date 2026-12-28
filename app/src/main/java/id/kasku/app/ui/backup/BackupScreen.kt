package id.kasku.app.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BackupScreen(vm: BackupViewModel) {
    val message by vm.message.collectAsState()

    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::importZip)
    }
    val dbPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::importOriginalDb)
    }

    Column(Modifier.padding(12.dp)) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Cadangkan & pulihkan", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                Button(onClick = { vm.exportZip() }, modifier = Modifier.fillMaxWidth()) {
                    Text("⬇️ Cadang ZIP (.db + foto)")
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = { zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                    modifier = Modifier.fillMaxWidth()) {
                    Text("⬆️ Pulihkan ZIP")
                }

                Spacer(Modifier.height(10.dp))
                Text("Cadangan lain", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Button(onClick = { vm.exportDatabase() }, modifier = Modifier.fillMaxWidth()) {
                    Text("⬇️ Backup Data (.db saja)")
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = { vm.exportCsv() }, modifier = Modifier.fillMaxWidth()) {
                    Text("⬇️ Ekspor CSV untuk Excel")
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = { dbPicker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                    Text("⬆️ Restore .db dari aplikasi lama")
                }

                Spacer(Modifier.height(10.dp))
                Text(message)
            }
        }
    }
}
