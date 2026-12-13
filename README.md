<img src="res/drawable-nodpi/icon.png" alt="" width="72" align="right">

# KeyPort

Give unused buttons on your Android TV remote a new job. Open a favorite app with one press, switch to HDMI with a double press, or block a button you keep hitting by accident.

**[Download KeyPort 3.2 for Android TV](https://raw.githubusercontent.com/Z4Tech/keyport/main/KeyPort.apk)** · [Setup](#install-keyport) · [Troubleshooting](#troubleshooting) · [Report a problem](https://github.com/Z4Tech/keyport/issues/new)

Free and [open source](LICENSE). No ads, internet access, or root required.

## Install KeyPort

You’ll need an Android TV or Google TV device running Android 6 or later that allows third-party accessibility services. Button support varies by TV and remote.

1. **Download** the APK above on your TV, or copy it from a computer to a USB drive.
2. **Install** `KeyPort.apk` using a file manager on the TV. If prompted, allow that file manager to install unknown apps. You can turn this permission off after installation.
3. **Enable KeyPort** under **Settings → System → Accessibility → KeyPort**. On some TVs, **Accessibility** is directly under **Settings**.
4. Return to KeyPort and look for **CONNECTED** at the top of the screen.

**Updating?** Install the new APK over your existing copy to keep your shortcuts. Uninstalling clears your settings and local backup.

## Set up your first shortcut

1. Select **Add a shortcut** and press the button you want to change within 15 seconds.
2. When KeyPort shows the button name or code, choose **Single press → Open an app** and pick an app.
3. Select **Done**, return to the TV home screen, and press the button to test it.

You can assign three actions to the same button. For example, you could set up the **123** button like this if your TV recognizes it.

| Gesture | Example action | How to trigger it |
| --- | --- | --- |
| Single press | Open YouTube | Tap once |
| Double press | Switch to HDMI 1 | Press again within 320 ms of releasing the button |
| Hold | Open TV settings | Hold for 600 ms |

A single press fires immediately when it’s the only gesture assigned. Adding a double press introduces a short wait. Once you assign any gesture, **unassigned gestures on that button do nothing**.

## Change, block, or remove a shortcut

Select a saved button on the main screen, then choose what you want to do.

| Goal | What to select |
| --- | --- |
| Change an action | Choose the gesture, then pick a new action. |
| Disable the whole button | **Block button**. KeyPort keeps your saved gestures. |
| Restore a blocked button | **Unblock button**. |
| Disable just one gesture | Choose the gesture → **Block this gesture**. This replaces its previous action. |
| Delete a shortcut | Choose each assigned gesture → **Clear this gesture**. The row disappears when the last assignment is cleared. |

To block a new button, select **Add a shortcut**, press it, then choose **Block button**. Rules apply to every remote or keyboard that sends the same button code.

To temporarily restore normal behavior, select **Pause all shortcuts** on the main screen. This also pauses blocks and app redirects. Select **Resume all shortcuts** to turn them back on.

## If a branded button opens the original app

Try **Add a shortcut** first. If your TV opens the original app before KeyPort can detect the button, try **Add an app redirect**. Choose the app that opens, choose its replacement, then select **Save redirect**.

> **Redirects also apply when you open the original app from the home screen.** The original app may appear briefly. To undo a redirect, select its saved row → **Remove redirect**.

Redirects cannot distinguish single presses, double presses, or holds.

## Troubleshooting

KeyPort checks Accessibility each time you open the app or return to it.

| What you see | What to try |
| --- | --- |
| **ACCESSIBILITY OFF** or **CHECK ACCESSIBILITY** | Select **Open accessibility settings**. If the shortcut fails, use the Settings button on your remote and follow step 3 above. Return to KeyPort and select **Check again** if needed. |
| **CONNECTING** | Wait up to three seconds for Android to connect the service. |
| **SERVICE DISCONNECTED** | Switch KeyPort off and back on in Accessibility, then return to the app. |
| **SHORTCUTS PAUSED** | Select **Resume all shortcuts**. |
| **CONNECTED**, but a button isn’t detected | Disable other button remappers and try a spare button. KeyPort reserves navigation, power, and volume controls. Some TVs handle branded buttons themselves. |
| Holding a button acts like a tap | Some remotes send only a short press. Try **Double press** instead. |
| An HDMI port is missing or won’t switch | Check **HDMI and TV inputs**. Your TV decides which inputs apps can see and switch to. |

For an optional reminder after a reboot or update, open **Service recovery → Turn on startup alert**. If Android disables KeyPort, you’ll need to re-enable it in Accessibility.

## Back up your settings

Open **Backup and restore**. Choose **Save a local backup** to keep one copy on the TV, or **Export to file** to keep a separate copy before uninstalling. File export requires a compatible file picker.

**Restore local backup** and **Restore from file** replace your current shortcuts, blocks, and redirects after confirmation. Only restore files you trust.

## Privacy

KeyPort uses Android Accessibility to detect remote presses across apps. If you set up an app redirect, it also checks when the selected app’s window changes. KeyPort does not read screen contents, store a key history, or request internet access. Settings stay on your TV unless you export them.

## Feedback

[Open an issue](https://github.com/Z4Tech/keyport/issues/new) with your TV model, Android version, remote button, and what happened. Include the button code if KeyPort showed one.

<details>
<summary>Advanced setup and building from source</summary>

With ADB already connected, you can install or update from a computer with `adb install -r KeyPort.apk`.

### Build on Linux

Use Java 21, zip, Android SDK Build Tools 34.0.0, Android platform 34 and Eclipse ECJ 3.37.0. From the KeyPort folder run

    export BT="$ANDROID_HOME/build-tools/34.0.0"
    export JAR="$ANDROID_HOME/platforms/android-34/android.jar"
    export ECJ="/absolute/path/to/ecj-3.37.0.jar"
    read -rs KS_PASS
    export KS_PASS
    bash build.sh

Enter a new password of at least 6 characters at the read prompt. Keep signing.p12 and the password private for your own updates. Output is ../KeyPort-v3.2.apk. The distributed APK uses a different private signing key. Uninstall the original before installing a self-built copy, which clears shortcuts.

Run `bash test.sh` with ECJ configured as above to test gestures, accessibility status, and backups.

</details>
