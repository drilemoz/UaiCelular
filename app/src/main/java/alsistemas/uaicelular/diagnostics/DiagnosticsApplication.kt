package alsistemas.uaicelular.diagnostics

import android.app.Application

class DiagnosticsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashJournal.install(this)
    }
}
