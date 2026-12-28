package id.kasku.app.ui.ledger

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.kasku.app.data.backup.AttachmentStore
import id.kasku.app.data.local.entity.CashTransactionEntity
import id.kasku.app.data.model.Period
import id.kasku.app.data.model.TxType
import id.kasku.app.util.Dates
import id.kasku.app.util.Money

@Composable
fun LedgerScreen(vm: LedgerViewModel) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    val totals by vm.totals.collectAsStateWithLifecycle()
    val accounts by vm.accounts.collectAsStateWithLifecycle()
    var entryType by remember { mutableStateOf(TxType.OUT) }
    var showSheet by remember { mutableStateOf(false) }

    Column(Modifier.padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Period.entries.forEach { p ->
                FilterChip(
                    selected = vm.period == p,
                    onClick = { vm.setPeriod(p) },
                    label = { Text(p.label) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(rows, key = { it.id }) { t -> RowTx(t, onDelete = { vm.delete(t.id) }) }
        }
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("Total Menerima", color = Color(0xFF2E7D32)); Text(Money.format(totals.cashIn)) }
                Column { Text("Total Membayar", color = Color(0xFFC62828)); Text(Money.format(totals.cashOut)) }
                Column { Text("Saldo"); Text(Money.format(totals.balance)) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { entryType = TxType.IN; showSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.weight(1f)
            ) { Text("Kamu Menerima") }
            Button(
                onClick = { entryType = TxType.OUT; showSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                modifier = Modifier.weight(1f)
            ) { Text("Kamu Membayar") }
        }
    }

    if (showSheet) {
        EntrySheet(
            defaultType = entryType,
            accountNames = accounts.map { it.name },
            onDismiss = { showSheet = false },
            onSave = { type, amount, note, category, account, attachment ->
                vm.add(type, amount, note, category, account, attachment)
                showSheet = false
            }
        )
    }
}

@Composable
private fun RowTx(t: CashTransactionEntity, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(t.notes.ifBlank { "(tanpa catatan)" } + (if (!t.bill.isNullOrBlank()) "  📎" else ""))
                Text(Dates.dayLabel(t.dateMs) + " · " + Dates.timeLabel(t.dateMs) + " · " + t.accountName,
                    color = Color.Gray, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
            val amount = if (t.transactionType == TxType.IN.code) t.cashIn else t.cashOut
            Text(
                Money.format(amount),
                color = if (t.transactionType == TxType.IN.code) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
            TextButton(onClick = onDelete) { Text("Hapus") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntrySheet(
    defaultType: TxType,
    accountNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (TxType, Double, String, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    val store = remember { AttachmentStore(context) }
    var type by remember { mutableStateOf(defaultType) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var account by remember { mutableStateOf(accountNames.firstOrNull() ?: "Dompet") }
    var attachment by remember { mutableStateOf<String?>(null) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { attachment = store.copyIn(it) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { type = TxType.IN }) { Text("Menerima") }
                Button(onClick = { type = TxType.OUT }) { Text("Membayar") }
            }
            OutlinedTextField(amount, { amount = it }, label = { Text("Jumlah") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(note, { note = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(category, { category = it }, label = { Text("Deskripsi / Kategori") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(account, { account = it }, label = { Text("Akun") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(attachment?.let { "📎 " + it.substringAfterLast('/') } ?: "📎 Lampirkan foto struk")
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = {
                onSave(type, Money.parse(amount), note.trim(), category.trim(), account, attachment)
            }, modifier = Modifier.fillMaxWidth()) { Text("Simpan") }
        }
    }
}
