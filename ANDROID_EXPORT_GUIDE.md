# Monk Mode - Android Export & Native Integration Guide

This guide explains how to export this Expo app to a native Android project and implement the system-level features required for real app blocking and usage monitoring.

## Part 1: Export to Android

### Step 1: Install EAS CLI and Configure

```bash
npm install -g eas-cli
eas login
```

### Step 2: Create EAS Build Configuration

```bash
eas build:configure
```

Select "Android" when prompted. This creates an `eas.json` file.

### Step 3: Build Android APK

```bash
eas build --platform android --local
```

Or for production:

```bash
eas build --platform android
```

This will generate an APK file that you can install on Android devices.

### Step 4: Install on Device/Emulator

```bash
adb install path/to/build.apk
```

---

## Part 2: Native Module Integration

After exporting, you'll need to add native Android code for real app blocking and monitoring. The app currently has the UI and data persistence layer.

### Required Native Modules

#### 1. **Usage Stats Monitor** (Monitor app usage)

Create file: `android/app/src/main/java/com/monkmode/UsageStatsModule.kt`

```kotlin
package com.monkmode

import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.WritableMap
import com.facebook.react.bridge.WritableNativeMap
import java.util.Calendar

class UsageStatsModule(reactContext: ReactApplicationContext) :
  ReactContextBaseJavaModule(reactContext) {

  override fun getName(): String = "UsageStats"

  @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
  @ReactMethod
  fun getUsageStats(promise: Promise) {
    try {
      val usageStatsManager =
        reactApplicationContext.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

      val calendar = Calendar.getInstance()
      val endTime = System.currentTimeMillis()
      val startTime = endTime - (24 * 60 * 60 * 1000) // Last 24 hours

      val usageStatsList = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        startTime,
        endTime
      )

      val result = WritableNativeMap()
      for (stats in usageStatsList) {
        result.putDouble(stats.packageName, stats.totalTimeInForeground.toDouble())
      }

      promise.resolve(result)
    } catch (e: Exception) {
      promise.reject("ERROR", e)
    }
  }
}
```

Register in: `android/app/src/main/java/com/monkmode/MainApplication.kt`

#### 2. **App Blocker Service** (Block apps instantly)

Create file: `android/app/src/main/java/com/monkmode/AppBlockerService.kt`

```kotlin
package com.monkmode

import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.os.IBinder
import android.app.ActivityManager
import android.content.Context

class AppBlockerService : Service() {

  private lateinit var prefs: SharedPreferences
  private lateinit var activityManager: ActivityManager

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    prefs = getSharedPreferences("monkmode_prefs", Context.MODE_PRIVATE)
    activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    startForegroundService()
    monitorBlockedApps()

    return START_STICKY
  }

  private fun startForegroundService() {
    // Create notification for foreground service
    val notification = // Create notification
    startForeground(1, notification)
  }

  private fun monitorBlockedApps() {
    Thread {
      while (true) {
        val blockedApps = prefs.getStringSet("blocked_apps", mutableSetOf()) ?: mutableSetOf()

        blockedApps.forEach { packageName ->
          try {
            activityManager.forceStopPackage(packageName)
          } catch (e: Exception) {
            e.printStackTrace()
          }
        }

        Thread.sleep(1000) // Check every second
      }
    }.start()
  }

  override fun onBind(intent: Intent?): IBinder? = null
}
```

Add to `AndroidManifest.xml`:

```xml
<service
  android:name=".AppBlockerService"
  android:enabled="true"
  android:exported="false" />

<uses-permission android:name="android.permission.PACKAGE_USAGE_STATS" />
<uses-permission android:name="android.permission.KILL_BACKGROUND_PROCESSES" />
<uses-permission android:name="android.permission.FORCE_STOP_PACKAGES" />
```

#### 3. **Accessibility Service** (For real-time monitoring)

Create file: `android/app/src/main/java/com/monkmode/MonkAccessibilityService.kt`

```kotlin
package com.monkmode

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.content.SharedPreferences
import android.content.Context
import android.app.ActivityManager
import com.facebook.react.bridge.ReactContext

class MonkAccessibilityService : AccessibilityService() {

  private lateinit var prefs: SharedPreferences
  private lateinit var activityManager: ActivityManager

  override fun onServiceConnected() {
    prefs = getSharedPreferences("monkmode_prefs", Context.MODE_PRIVATE)
    activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      val packageName = event.packageName.toString()
      val blockedApps = prefs.getStringSet("blocked_apps", mutableSetOf()) ?: mutableSetOf()

      if (blockedApps.contains(packageName)) {
        // Close the app
        performGlobalAction(GLOBAL_ACTION_HOME)

        // Log the override attempt
        logBlockedAppAccess(packageName)
      }
    }
  }

  override fun onInterrupt() {
    // Interruption handling
  }

  private fun logBlockedAppAccess(packageName: String) {
    val timestamp = System.currentTimeMillis()
    val blockedAttempts = prefs.getStringSet("blocked_attempts", mutableSetOf()) ?: mutableSetOf()
    blockedAttempts.add("$packageName:$timestamp")
    prefs.edit().putStringSet("blocked_attempts", blockedAttempts).apply()
  }
}
```

Add to `AndroidManifest.xml`:

```xml
<service
  android:name=".MonkAccessibilityService"
  android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
  android:exported="true">
  <intent-filter>
    <action android:name="android.accessibilityservice.AccessibilityService" />
  </intent-filter>
  <meta-data
    android:name="android.accessibilityservice"
    android:resource="@xml/accessibility_service_config" />
</service>
```

Create `android/app/src/main/res/xml/accessibility_service_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
  android:accessibilityEventTypes="typeWindowStateChanged|typeViewScrolled"
  android:accessibilityFeedbackType="feedbackGeneric"
  android:accessibilityFlags="flagDefault"
  android:notificationTimeout="100"
  android:canRetrieveWindowContent="true"
  android:description="@string/accessibility_description" />
```

---

## Part 3: Required Android Permissions

Add to `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.PACKAGE_USAGE_STATS" />
<uses-permission android:name="android.permission.KILL_BACKGROUND_PROCESSES" />
<uses-permission android:name="android.permission.GET_TASKS" />
<uses-permission android:name="android.permission.GET_APP_OPS_STATS" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.VIBRATE" />
```

---

## Part 4: Boot Receiver (Auto-start)

Create file: `android/app/src/main/java/com/monkmode/BootReceiver.kt`

```kotlin
package com.monkmode

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context?, intent: Intent?) {
    if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
      val serviceIntent = Intent(context, AppBlockerService::class.java)
      context?.startForegroundService(serviceIntent)
    }
  }
}
```

Add to `AndroidManifest.xml`:

```xml
<receiver
  android:name=".BootReceiver"
  android:exported="true">
  <intent-filter>
    <action android:name="android.intent.action.BOOT_COMPLETED" />
  </intent-filter>
</receiver>
```

---

## Part 5: Bridge React Native to Native Modules

Create `android/app/src/main/java/com/monkmode/RNBridge.kt` to expose native functions to React:

```kotlin
package com.monkmode

import android.content.SharedPreferences
import android.content.Context
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.Promise

class RNBridge(reactContext: ReactApplicationContext) :
  ReactContextBaseJavaModule(reactContext) {

  private val prefs: SharedPreferences =
    reactContext.getSharedPreferences("monkmode_prefs", Context.MODE_PRIVATE)

  override fun getName() = "MonkBridge"

  @ReactMethod
  fun setBlockedApps(apps: List<String>, promise: Promise) {
    try {
      prefs.edit()
        .putStringSet("blocked_apps", apps.toMutableSet())
        .apply()
      promise.resolve(true)
    } catch (e: Exception) {
      promise.reject("ERROR", e)
    }
  }

  @ReactMethod
  fun startBlockingService(promise: Promise) {
    try {
      val intent = Intent(reactApplicationContext, AppBlockerService::class.java)
      reactApplicationContext.startForegroundService(intent)
      promise.resolve(true)
    } catch (e: Exception) {
      promise.reject("ERROR", e)
    }
  }

  @ReactMethod
  fun enableAccessibilityService(promise: Promise) {
    promise.resolve("User must enable from Settings > Accessibility > Monk Mode")
  }
}
```

---

## Part 6: Data Sync

The app stores all data in Supabase. After blocking apps with native code, sync attempts back to Supabase:

```kotlin
// In AppBlockerService or MonkAccessibilityService
private fun syncToSupabase(packageName: String) {
  // Make HTTP request to Supabase
  val url = "https://[YOUR_SUPABASE_URL]/rest/v1/overrides"
  val client = OkHttpClient()
  val json = JSONObject()
  json.put("app_name", packageName)
  json.put("override_type", "strict_bypass_attempt")
  json.put("date", System.currentTimeMillis())

  val request = Request.Builder()
    .url(url)
    .addHeader("Authorization", "Bearer [ANON_KEY]")
    .post(RequestBody.create(..., json.toString().toByteArray()))
    .build()

  client.newCall(request).enqueue(/* callback */)
}
```

---

## Part 7: Building the APK

After integrating native modules:

```bash
# Clean build
./gradlew clean

# Build APK
./gradlew assembleRelease

# Build APK for testing
./gradlew assembleDebug

# Output: android/app/build/outputs/apk/release/app-release.apk
```

---

## Important Notes

1. **Permissions**: Users must manually enable:
   - Usage Stats permission (Settings > Apps & notifications > App permissions > App usage)
   - Accessibility Service (Settings > Accessibility > Monk Mode)
   - Device Administrator (if implementing that feature)

2. **Background Service**: The AppBlockerService requires `startForegroundService()` which needs a persistent notification.

3. **Battery Optimization**: Add app to battery optimization whitelist or use JobScheduler for periodic sync.

4. **Strict Mode Protection**: Uninstall protection requires device admin or more advanced techniques.

5. **Testing**: Test thoroughly on both emulator and real devices, especially battery drain and background service stability.

---

## Current Expo Features (Already Implemented)

✅ Pure black UI with white/grey text
✅ App tracking and time limits
✅ Intentional delay with reason selection
✅ Strict Mode with non-bypassable logic
✅ Daily reflections
✅ Weekly reports and analytics
✅ Supabase data persistence
✅ Override logging

---

## Features Requiring Native Code

❌ Real app blocking (Accessibility Service)
❌ Real usage monitoring (Usage Stats API)
❌ Background service persistence
❌ Auto-start on boot
❌ Uninstall prevention
❌ Launcher replacement

---

Once you complete the native integration, you'll have a fully functional Monk Mode app with real system-level app blocking and monitoring.
