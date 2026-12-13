# KeyPort 3.2
 
[Download the signed APK](https://raw.githubusercontent.com/Z4Tech/keyport/main/KeyPort.apk)

Personal Android TV shortcut mapper for Android 6 and newer. Requires a TV that allows third-party accessibility services. No network permission, screen content retrieval, or key history. A system accessibility service receives key events across apps. Rules, options and an optional local backup are stored on this TV.

## Accessibility status

KeyPort checks its Android Accessibility setting and service connection whenever you open the app or return to it. If off, select **Open accessibility settings** and enable KeyPort under System → Accessibility. If enabled but still disconnected after three seconds, toggle the service off and back on. **Check again** retries the check. **Shortcuts paused** means the service is connected but mappings are paused. No extra permissions are needed.

## Block a remote button

Select **Add a shortcut**, press the button, then choose **Block button**. For an existing shortcut, select its row and choose **Block button**. All devices sending the same code are affected. Select the blocked row and choose **Unblock button** to restore saved gestures. **Pause all shortcuts** temporarily suspends all blocks. Backups include blocks.

For a single gesture, select **Single press**, **Double press** or **Hold**, then **Block this gesture**. This replaces that gesture’s assignment. Assign any other gestures you want to use because unassigned gestures on a mapped button are consumed. KeyPort can only block events Android delivers to it. System-reserved buttons and independent firmware actions may still work.

## Setup and test
Install KeyPort.apk from a trusted file manager on the TV, or use adb install -r KeyPort.apk on an already connected computer. Open KeyPort and enable it in Accessibility settings. If the TV blocks sideloaded accessibility services, check the app info menu for an Allow restricted settings option. Return to KeyPort and check for CONNECTED.
Select Add a shortcut. Press a spare button within 15 seconds. A recognized key shows its name and numeric code. Choose Single press, then Open an app and pick an app, return to the TV home screen, and press the button. Select the saved row to edit or remove it. Pause all shortcuts temporarily restores default behavior. Disable KeyPort in Accessibility to stop filtering altogether.

## Limits
All input devices sharing a key code use the same shortcut. Navigation, volume and power keys are reserved. A manufacturer may intercept branded buttons, send a shared code, or launch an app independently. If the original app opens, try an app redirect. Only one accessibility service can filter keys at a time. Disable competing key mappers before testing. Launchable phone apps may require touch input. No root, ADB service or firmware modifications are used by KeyPort.

## Build on Linux
Use Java 21, zip, Android SDK Build Tools 34.0.0, Android platform 34 and Eclipse ECJ 3.37.0. From the KeyPort folder run

    export BT="$ANDROID_HOME/build-tools/34.0.0"
    export JAR="$ANDROID_HOME/platforms/android-34/android.jar"
    export ECJ="/absolute/path/to/ecj-3.37.0.jar"
    read -rs KS_PASS
    export KS_PASS
    bash build.sh

Enter a new password of at least 6 characters at the read prompt. Keep signing.p12 and the password private for your own updates. Output is ../KeyPort-v3.2.apk. The distributed APK uses a different private signing key. Uninstall the original before installing a self-built copy, which clears shortcuts.

## Branded buttons
Install over v1, v2, v3.0 or v3.1 without uninstalling. Re-enable KeyPort under Settings → System → Accessibility if needed. Test Add a shortcut first. Unknown Android keys with distinct positive scan codes can now be recognized if delivered. If the branded button still opens its app, use Add an app redirect. Choose the app that opens, then the preferred destination, then Save redirect. Test from Home. Select the saved rule to remove it. Pause all shortcuts to temporarily restore normal access.

Redirects are optional and rely on window state events from the selected packages. They cannot distinguish button presses from other ways of opening those apps. The original app may appear briefly, remain in recents or reopen on Back. There is a 3.5 second cooldown after a redirect and a short suppression period after Back. App redirects cannot be chained. Apps without a launcher entry, system overlays and apps that do not send a matching event may not work. No ADB connection is required.

## Version 3
Select a saved button or Add a shortcut. Choose Single press, Double press or Hold, then an app, Home, Back, TV settings or an external input. Use Clear this gesture to remove one action. If any gesture is assigned, the whole key is consumed. With only a single action it fires immediately. Double press waits up to 320 ms after release. Hold fires after 600 ms and requires the remote to report a sustained press. Some remotes send a quick pulse even when held. HDMI availability and switching depend on the TCL firmware. App redirects cannot detect gestures.

Backup and restore supports one local snapshot and separate text files via the Android document picker where available. Restore replaces rules after confirmation and preserves pause and startup preferences. Local backups are lost on uninstall or app data reset. Export a file to keep an independent copy. Use backups only from trusted sources.

Android manages reconnection. Rules automatically reload on service connection. Service recovery offers an optional startup alert after a full boot or update if Accessibility is disabled. This is a brief message, not continuous monitoring. The TV may suppress it. To re-enable, open TV Settings → System → Accessibility → KeyPort. If enabled but disconnected, toggle it off and back on.

Run bash test.sh with ECJ configured as above to exercise the gesture state machine and backup format on the host JVM.
