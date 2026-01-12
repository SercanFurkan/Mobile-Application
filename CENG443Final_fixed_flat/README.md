# CENG443 Final Assignment - Conference Check-in App (Compose + Room + MVVM)

Sercan Furkan Gümüşdoğrayan
230205022
https://github.com/SercanFurkan/Mobile-Application.git

This project implements:
- Module A: Participant Registration (User ID, Full Name, Title, Registration Type, Photo capture)
- Module B: Participant Verification (lookup by User ID, show photo + name + title, background colors)

## If Gradle sync complains about plugin versions
Android Studio versions vary. You can:
1) Create a new "Empty Activity (Compose)" project in your Android Studio
2) Copy these folders/files into it:
   - app/src/main/java
   - app/src/main/res/xml/file_paths.xml
   - app/src/main/AndroidManifest.xml
3) Add dependencies from app/build.gradle.kts (Room + Navigation + Coil) into your project

## Run
- Connect a device or use an emulator with camera support.
