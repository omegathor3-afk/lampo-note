import java.time.Duration
import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  // alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.spaceocean.rvmpxq"
    minSdk = 24
    targetSdk = 36
    // The device proof needs a build that looks older than the published release so the
    // update prompt actually appears; -PversionCodeOverride=23 does that without touching
    // the number that ships.
    versionCode = (project.findProperty("versionCodeOverride") as String?)?.toIntOrNull() ?: 25
    versionName = "1.0.23"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  flavorDimensions += "dist"
  productFlavors {
    create("play") { dimension = "dist" }
    create("foss") {
      dimension = "dist"
      versionNameSuffix = "-foss"
    }
  }

  defaultConfig {
    // A device proof needs the update prompt on a screen where the app cannot reach the network.
    // -PforceUpdatePrompt=true builds a copy whose check returns a fixed newer version instead of
    // asking GitHub, so the bar itself can be photographed. It is false in every shipped build.
    buildConfigField("boolean", "FORCE_UPDATE_PROMPT", ((project.findProperty("forceUpdatePrompt") as String?) ?: "false"))
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      // Google's sample units must not exist in a store build at all.
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      if (file(keystorePath).exists()) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  lint {
    abortOnError = false
    checkReleaseBuilds = false
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all { it.maxHeapSize = "700m" }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

// googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.fragment.ktx)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.lottie.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.retrofit)
  "playImplementation"(libs.play.services.ads)
  "playImplementation"(libs.billing.ktx)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

if (rootProject.file("ci/ENABLE_SHOTS").exists() && System.getenv("GITHUB_REF_NAME") != "main") {
  val emulatorShots = tasks.register<Exec>("emulatorShots") {
    workingDir = rootProject.projectDir
    commandLine("bash", "ci/shots.sh")
    isIgnoreExitValue = true
  }
  afterEvaluate {
    tasks.named("assembleDebug") { finalizedBy(emulatorShots) }
  }
}

// Flavours (play, foss) write to apk/<flavour>/debug. The CI pipeline expects the
// Play APK in apk/debug, so copy it there after assembleDebug.
val collectPlayApk = tasks.register<Copy>("collectPlayApk") {
  from(layout.buildDirectory.dir("outputs/apk/play/debug")) { include("*.apk") }
  into(layout.buildDirectory.dir("outputs/apk/debug"))
}
afterEvaluate {
  tasks.named("assembleDebug") { finalizedBy(collectPlayApk) }
  tasks.matching { it.name == "emulatorShots" }.configureEach { mustRunAfter(collectPlayApk) }
}

// Optional: publish the FOSS APK to the foss-out branch (used for IzzyOnDroid).
if (rootProject.file("ci/PUBLISH_FOSS").exists()) {
  val publishFoss = tasks.register<Exec>("publishFoss") {
    workingDir = rootProject.projectDir
    commandLine("bash", "ci/publish_foss.sh")
    isIgnoreExitValue = true
  }
  afterEvaluate {
    tasks.named("assembleDebug") { finalizedBy(publishFoss) }
  }
}

// What the unit tests did, printed as they do it. A group that hangs used to be
// a blank tail: the task sat in testPlayDebugUnitTest and nothing said which
// test it was inside. With "started" events the log names the test that began
// and never finished, and the task timeout turns a hang into a failure with a
// message instead of a shell ceiling that kills it silently.
tasks.withType<Test>().configureEach {
  testLogging {
    events("started", "failed")
    exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
  }
  timeout.set(Duration.ofMinutes(8))
}
