package id.kasku.app.ui.backup

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.kasku.app.data.backup.AttachmentStore
import id.kasku.app.data.backup.BackupManager
import id.kasku.app.data.backup.CsvExporter
import id.kasku.app.data.backup.OriginalDbImporter
import id.kasku.app.data.backup.ZipBackup
import id.kasku.app.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class BackupViewModel(app: Application) : AndroidViewModel(app) {
    private val app = getApplication<Application>()
    private var db = AppDatabase.get(app)
    private val backup = BackupManager(app)
    private val attachments = AttachmentStore(app)
    private val zip = ZipBackup(app, attachments)
    private var importer = OriginalDbImporter(db.accountDao(), db.transactionDao())
    private val csv = CsvExporter()

    private val _message = MutableStateFlow("Belum ada aksi cadangan.")
    val message: StateFlow<String> = _message

    /** Cadangan lengkap: .db Room + seluruh foto lampiran, satu berkas ZIP. */
    fun exportZip() = viewModelScope.launch {
        runCatching {
            val dest = File(backup.exportsDir(), "kasku-backup-${System.currentTimeMillis()}.zip")
            zip.create(dest)
            dest
        }.onSuccess { _message.value = "ZIP cadangan dibuat: ${it.name} (basis data + foto)" }
         .onFailure { _message.value = "Gagal membuat ZIP: ${it.message}" }
    }

    /** Pulihkan ZIP: ganti basis data dan ekstrak foto, lalu buka ulang DB. */
    fun importZip(uri: Uri) = viewModelScope.launch {
        runCatching {
            val tmp = File(app.cacheDir, "restore-${System.currentTimeMillis()}.zip")
            withContext(Dispatchers.IO) {
                app.contentResolver.openInputStream(uri)?.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
            }
            val result = zip.restore(tmp)
            app.reopen()
            db = AppDatabase.get(app)
            importer = OriginalDbImporter(db.accountDao(), db.transactionDao())
            result
        }.onSuccess { _message.value = "Restore ZIP: ${it.entries} entri arsip, ${it.images} foto dipulihkan." }
         .onFailure { _message.value = "Gagal restore ZIP: ${it.message}" }
    }

    fun exportDatabase() = viewModelScope.launch {
        runCatching {
            val dest = File(backup.exportsDir(), "kasku-backup-${System.currentTimeMillis()}.db")
            backup.exportCopy(dest)
            dest
        }.onSuccess { _message.value = "Basis data tersalin: ${it.name} (tanpa foto)" }
         .onFailure { _message.value = "Gagal salin basis data: ${it.message}" }
    }

    fun exportCsv() = viewModelScope.launch {
        runCatching {
            val rows = withContext(Dispatchers.IO) { db.transactionDao().active().first() }
            val dest = File(backup.exportsDir(), "laporan-${System.currentTimeMillis()}.csv")
            csv.write(dest, rows)
            dest
        }.onSuccess { _message.value = "CSV diekspor: ${it.name}" }
         .onFailure { _message.value = "Gagal CSV: ${it.message}" }
    }

    fun importOriginalDb(uri: Uri) = viewModelScope.launch {
        runCatching {
            val tmp = File(app.cacheDir, "imported-${System.currentTimeMillis()}.db")
            withContext(Dispatchers.IO) {
                app.contentResolver.openInputStream(uri)?.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
            }
            importer.import(tmp.absolutePath)
        }.onSuccess {
            _message.value = "Impor .db lama: ${it.accounts} akun, ${it.transactions} transaksi, ${it.trashed} di sampah. URI foto lama hanya berupa teks."
        }.onFailure { _message.value = "Gagal impor .db: ${it.message}" }
    }
}
