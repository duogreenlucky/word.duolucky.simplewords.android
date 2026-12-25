package work.duolucky.simplewords.android

import android.app.Application
import com.google.android.material.color.DynamicColors

class SimpleWordApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        //apply Dynamic Color Setting
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}