import org.gradle.process.ExecOperations
import javax.inject.Inject

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "top.thunt.realrandom"
    compileSdk = 36

    defaultConfig {
        applicationId = "top.thunt.realrandom"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation("com.google.android.flexbox:flexbox:3.0.0")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(variantOf(libs.jna) { artifactType("aar") })
}





abstract class BuildRustLibTask @Inject constructor(
    private val execOps: ExecOperations
) : DefaultTask() {

    @TaskAction
    fun run() {
        execOps.exec {
            workingDir((project.projectDir.parentFile))
            commandLine( "./build_library.sh")
            isIgnoreExitValue = false
            standardOutput = System.out
            errorOutput = System.err
        }
    }
}

tasks.register<BuildRustLibTask>("buildRustLib")

tasks.named("preBuild") {
    dependsOn("buildRustLib")
}