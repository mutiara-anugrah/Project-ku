package id.kasku.app.data.backup

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

/**
 * Menyimpan byte foto lampiran di filesDir/kasku-images. Kolom `bill` pada
 * transaksi menyimpan relatif path ("images/img-….jpg"); URI content:// dari
 * aplikasi lama dibiarkan apa adanya dan tidak dibuka.
 */
class AttachmentStore(context: Context) {
    val dir: File = File(context.filesDir, "kasku-images").apply { mkdirs() }

    fun copyIn(uri: Uri): String? {
        val name = "img-${UUID.randomUUID()}.jpg"
        context.contentResolver.openInputStream(uri)?.use { input ->
            File(dir, name).outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        return "images/$name"
    }

    fun all(): List<File> = dir.listFiles()?.toList().orEmpty()

    fun resolve(relative: String?): File? {
        if (relative == null || relative.startsWith("content://")) return null
        val f = File(dir, relative.removePrefix("images/"))
        return if (f.exists()) f else null
    }
}
