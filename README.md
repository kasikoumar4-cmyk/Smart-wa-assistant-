# Smart WA Assistant — Android starter project

This is a starter Android Studio project for a personal WhatsApp notification assistant.

## Included
- Native Android dashboard.
- Notification-listener service restricted to the WhatsApp package (`com.whatsapp`).
- Local storage of notification title/text (up to 200 items).
- Link to Android's notification-access settings.
- Basic message inbox and open-WhatsApp action.

## Important limitations
- This starter does not access WhatsApp's private database or full chat history.
- It only receives content exposed in Android notifications. Muted chats, hidden previews, grouped notifications, media and some notification formats may not expose complete text.
- The current starter does not send replies or enable automatic replies. WhatsApp notification reply actions vary by device/version and require careful testing before enabling.
- AI summaries and AI-generated replies are not connected yet. They require a securely hosted backend and an API credential; do not put a secret API key inside an APK.
- Notification access is powerful. Enable it only if you trust this app and understand that message previews may be stored locally.

## Build
Open this folder in Android Studio on a computer, allow Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s).
Use a current Android Studio release with JDK 17. The project uses Android Gradle Plugin 8.7.3 and compile SDK 35.

## Phone-only note
The source project can be downloaded to a phone, but compiling it generally requires an Android build environment. Sketchware Pro does not directly import this Android Studio project as a complete project.

## Build in the cloud using GitHub Actions (phone-friendly)
1. Create a GitHub repository and upload the extracted project files, including the hidden `.github/workflows/android.yml` file.
2. Open the repository's **Actions** tab and enable workflows if asked.
3. Select **Build Smart WA Assistant APK** and choose **Run workflow** (or push a commit to `main`).
4. When the run finishes successfully, open it and download the `Smart-WA-Assistant-debug-apk` artifact.
5. Extract the downloaded artifact ZIP on your phone and install `app-debug.apk`.

The debug APK is suitable for personal testing. Android may ask you to allow installation from the browser or file manager.
