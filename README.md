# MYRA AI Android Starter

This is an Android Studio Java starter project for the MYRA AI dark neon dashboard concept.

## Open and build
1. Install Android Studio.
2. Open the `MyraAI` folder (the one containing `settings.gradle`).
3. Let Gradle sync finish.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Install the generated APK on your Android device.

## Included
- Dark neon home dashboard, Myra AI branding
- Custom animated orb (Canvas-based rotation/pulsing nodes)
- Memory, Chat, Soul, Settings buttons
- YouTube, Coding, GitHub, Cybersecurity labels listed through More
- Bottom navigation and microphone demo toggle

## Important
This is a UI starter project, not a connected AI backend yet. Chat, YouTube, GitHub and cybersecurity actions are demo navigation placeholders. Real features need backend/API integrations, account authorization and permissions.

## Build an APK using GitHub Actions (phone-friendly)
1. Create a GitHub repository and upload the contents of this project folder.
2. Open the repository's **Actions** tab.
3. If prompted, enable Actions for the repository.
4. Choose **Build MYRA AI APK** in the workflow list, tap **Run workflow**, and run it on `main`.
5. Wait for the run to finish successfully, open the run page, and download the **MYRA-AI-debug-APK** artifact.
6. Extract the artifact ZIP and install `app-debug.apk` on your Android device. Android may ask you to allow installing from that source.

This workflow builds the starter UI only; AI features and service integrations are not connected yet.
