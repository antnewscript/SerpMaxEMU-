plugins {
    id("com.android.application")
}

android {
    namespace = "dev.serpmaxemu"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.serpmaxemu"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "android.test.InstrumentationTestRunner"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}
