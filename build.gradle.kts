plugins {
    id("com.android.application") version "9.5.3" apply false
}

// Keep build output on the local disk, outside OneDrive: OneDrive syncing
// locks files in build/ and breaks the build ("Unable to delete directory")
allprojects {
    layout.buildDirectory.set(
        File(System.getProperty("user.home"), "AndroidBuilds/ScreenSwitch/${project.name}")
    )
}
