# Tap Shake Torch

A small native Android app:
- Tap the on-screen button to switch the flashlight on/off.
- Shake the phone to toggle the flashlight.
- GitHub Actions builds a debug APK on every push to `main` or `master`.

## Important behaviour
- Shake detection runs only while the app screen is open (not in the background).
- Android asks for Camera permission because Android's torch API requires it.
- The torch is turned off when the activity is destroyed.
- Some devices may restrict torch use while another camera app is active.

## Build with GitHub Actions
1. Create an empty GitHub repository.
2. Upload/push this project to the repository's `main` branch.
3. Open the repository's **Actions** tab.
4. Open the latest **Android APK** workflow run.
5. Download **TapShakeTorch-debug-apk** under Artifacts.

To create a GitHub Release APK, push a version tag:
```bash
git tag v1.0.0
git push origin v1.0.0
```
The workflow attaches `app-debug.apk` to the GitHub Release.

## Termux: push this project to GitHub
Install tools:
```bash
pkg update -y
pkg install git gh -y
```

After copying/extracting this project into your Termux home folder:
```bash
cd ~/TapShakeTorch
git init
git add .
git commit -m "Initial Tap Shake Torch app"
gh auth login
gh repo create TapShakeTorch --public --source=. --remote=origin --push
```

If you already created the GitHub repository manually instead:
```bash
cd ~/TapShakeTorch
git init
git add .
git commit -m "Initial Tap Shake Torch app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/TapShakeTorch.git
git push -u origin main
```
Replace `YOUR_USERNAME` with your GitHub username.

## Build locally
This project uses Android Gradle Plugin 8.7.3, Gradle 8.9, and Java 17.
A standard Android SDK installation is required. In Termux, building Android apps locally
can require extra SDK setup; GitHub Actions is the simplest supported build route.
