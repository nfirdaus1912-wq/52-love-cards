package app.lovecards.fiftytwo

import android.app.Application

class FiftyTwoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        Analytics.start(this)
    }

    companion object {
        lateinit var instance: FiftyTwoApp
            private set
    }
}
