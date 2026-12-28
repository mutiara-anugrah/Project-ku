package id.kasku.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import id.kasku.app.ui.backup.BackupScreen
import id.kasku.app.ui.backup.BackupViewModel
import id.kasku.app.ui.ledger.LedgerScreen
import id.kasku.app.ui.ledger.LedgerViewModel

@Composable
fun MainScreen() {
    var tab by remember { mutableIntStateOf(0) }
    val ledgerVm: LedgerViewModel = viewModel()
    val backupVm: BackupViewModel = viewModel()

    Scaffold(bottomBar = {
        NavigationBar {
            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Buku Kas") }, icon = { Text("📒") })
            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Ringkasan") }, icon = { Text("📊") })
            NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, label = { Text("Cadangan") }, icon = { Text("☁️") })
        }
    }) { padding ->
        when (tab) {
            0 -> LedgerScreen(ledgerVm)
            1 -> androidx.compose.foundation.layout.Column(Modifier.padding(padding)) {
                androidx.compose.material3.Card(Modifier.padding(12.dp).then(androidx.compose.foundation.layout.fillMaxWidth())) {
                    androidx.compose.material3.Text(Modifier.padding(12.dp), "Ringkasan: total masuk/keluar dan saldo per akun mengikuti alur data yang sama dengan layar Buku Kas; layar ini dilengkapi setelah scaffold dikompilasi.")
                }
            }
            2 -> BackupScreen(backupVm)
        }
    }
}
