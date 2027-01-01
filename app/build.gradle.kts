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
        versionCode = 3
        versionName = "0.3.0"
        testInstrumentationRunner = "android.test.InstrumentationTestRunner"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}
