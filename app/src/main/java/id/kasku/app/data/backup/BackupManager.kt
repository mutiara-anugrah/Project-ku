package id.kasku.app.data.backup

import android.content.Context
import id.kasku.app.data.local.AppDatabase
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.channels.FileChannel

/** Cadangan lokal: salin berkas Room persis (setara Backup Data lama). */
class BackupManager(private val context: Context) {

    fun databaseFile(): File = context.getDatabasePath(AppDatabase.DB_NAME)

    fun exportCopy(destination: File): File {
        databaseFile().inputStream().use { input ->
            FileOutputStream(destination).use { out ->
                val src = (input as FileInputStream).channel
                val dst = (out as FileOutputStream).channel
                dst.transferFrom(src, 0, src.size())
            }
        }
        return destination
    }

    fun exportsDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }
}
