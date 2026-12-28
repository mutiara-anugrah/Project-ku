package id.kasku.app.data.backup

import android.content.Context
import id.kasku.app.data.local.AppDatabase
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Cadangan lengkap: ZIP berisi berkas Room (`db/`) dan foto lampiran (`images/`).
 * Restore mengganti basis data lama lalu membukanya kembali; foto diekstrak
 * ke filesDir sehingga tetap melekat pada transaksi setelah dibuka ulang.
 */
class ZipBackup(private val context: Context, private val attachments: AttachmentStore) {

    data class Result(val entries: Int, val images: Int)

    fun create(dest: File) {
        AppDatabase.close()
        ZipOutputStream(dest.outputStream().buffered()).use { z ->
            val db = context.getDatabasePath(AppDatabase.DB_NAME)
            listOf(
                db,
                File(db.parentFile, db.name + "-wal"),
                File(db.parentFile, db.name + "-shm")
            ).filter { it.exists() }.forEach { f ->
                z.putNextEntry(ZipEntry("db/" + f.name))
                f.inputStream().copyTo(z)
                z.closeEntry()
            }
            attachments.all().forEach { f ->
                z.putNextEntry(ZipEntry("images/" + f.name))
                f.inputStream().copyTo(z)
                z.closeEntry()
            }
        }
    }

    fun restore(zip: File): Result {
        AppDatabase.close()
        val dbDir = context.getDatabasePath(AppDatabase.DB_NAME).parentFile!!.apply { mkdirs() }
        var entries = 0
        var images = 0
        ZipInputStream(zip.inputStream().buffered()).use { z ->
            while (true) {
                val entry = z.nextEntry ?: break
                entries++
                when {
                    entry.name.startsWith("db/") -> {
                        val out = File(dbDir, entry.name.removePrefix("db/"))
                        out.outputStream().use { z.copyTo(it) }
                    }
                    entry.name.startsWith("images/") -> {
                        val out = File(attachments.dir, entry.name.removePrefix("images/"))
                        out.parentFile?.mkdirs()
                        out.outputStream().use { z.copyTo(it) }
                        images++
                    }
                }
                z.closeEntry()
            }
        }
        AppDatabase.reset()
        return Result(entries, images)
    }
}
