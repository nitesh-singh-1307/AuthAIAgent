// app/src/main/java/com/bugfixagent/BugFixApp.kt
package com.bugfixagent

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt requires @HiltAndroidApp on the Application class.
 * Registered in AndroidManifest.xml as android:name=".BugFixApp"
 */
@HiltAndroidApp
class BugFixApp : Application()
