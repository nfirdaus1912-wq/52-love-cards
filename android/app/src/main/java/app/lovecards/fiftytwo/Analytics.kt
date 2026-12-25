package app.lovecards.fiftytwo

import android.app.Application
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

object Analytics {
    private var firebase: FirebaseAnalytics? = null
    private var crashes: FirebaseCrashlytics? = null

    fun start(app: Application) {
        if (FirebaseApp.getApps(app).isEmpty()) return
        firebase = FirebaseAnalytics.getInstance(app)
        crashes = FirebaseCrashlytics.getInstance()
    }

    fun event(name: String, vararg params: Pair<String, String>) {
        crashes?.log(buildString {
            append(name)
            params.forEach { (key, value) -> append(' ').append(key).append('=').append(value) }
        }.take(200))
        val analytics = firebase ?: return
        val bundle = Bundle()
        params.forEach { (key, value) ->
            bundle.putString(key.take(40), value.take(100))
        }
        analytics.logEvent(name.take(40), bundle)
    }

    fun record(where: String, message: String) {
        failure(where, ReportedError(where, message))
    }

    fun failure(where: String, error: Throwable) {
        val crash = crashes ?: return
        crash.setCustomKey("where", where.take(100))
        crash.log("${where.take(40)}: ${(error.message ?: error.javaClass.simpleName).take(140)}")
        crash.recordException(error)
    }

    inline fun <T> catching(where: String, fallback: T, block: () -> T): T = try {
        block()
    } catch (error: Throwable) {
        failure(where, error)
        fallback
    }
}

private class ReportedError(where: String, message: String) : Exception("$where: $message")
