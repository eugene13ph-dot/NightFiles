# Build NightFiles using Termux on Android

## Important
This project uses Android Gradle Plugin. A fully native Android build inside Termux can be difficult because Android's official SDK build tools are not packaged for every phone CPU architecture. This project therefore uses Termux to upload/manage the source and GitHub Actions to compile the APK in the cloud. You can do the whole workflow from your phone.

## 1. Install Termux
Install Termux from its official F-Droid or GitHub release. Avoid outdated Play Store builds.

## 2. Install command-line tools
Open Termux and run:

```sh
pkg update && pkg upgrade -y
pkg install git gh unzip
```

## 3. Extract the project
Download `NightFiles-Termux-Project.zip` to your phone's Download folder, then run:

```sh
termux-setup-storage
cd ~/storage/downloads
unzip NightFiles-Termux-Project.zip -d NightFiles
cd NightFiles
```

If the ZIP was saved elsewhere, change the path accordingly.

## 4. Create a GitHub repository
Create an empty repository on GitHub named `NightFiles`. Do not initialize it with a README or license.

Then in Termux, from inside the extracted project:

```sh
git init
git branch -M main
git add .
git commit -m "Initial NightFiles Android project"
gh auth login
git remote add origin https://github.com/YOUR_USERNAME/NightFiles.git
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username.

## 5. Build the APK
The included GitHub Actions workflow starts automatically after the push.

On your phone, open the repository in Chrome:
- Select **Actions**.
- Open the latest **Build NightFiles APK** run.
- Wait for the build to finish successfully.
- Under **Artifacts**, download `NightFiles-debug-apk`.
- Extract the downloaded artifact ZIP to get `app-debug.apk`.

## 6. Install
Tap `app-debug.apk` in your Downloads folder and follow Android's installation prompt. Android may ask you to allow your browser or file manager to install unknown apps. Only install APKs you built or trust.

## Build configuration
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- JDK: 17
- Compile SDK: 35
