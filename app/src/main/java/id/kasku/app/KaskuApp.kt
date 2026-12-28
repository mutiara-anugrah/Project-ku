package id.kasku.app

import android.app.Application
import id.kasku.app.data.local.AppDatabase

class KaskuApp : Application() {
    lateinit var db: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.get(this)
    }

    /** Dipanggil setelah Restore ZIP mengganti berkas basis data. */
    fun reopen() {
        db = AppDatabase.get(this)
    }
}
