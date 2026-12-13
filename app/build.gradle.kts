import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// COUI 2.1.0 的 AAR 元数据要求：minCompileSdk=37（全部 6 个产物），
// coui-blur-android 的 minSdk=33（其余产物 minSdk=23）。原版的
// compileSdk=36 / minSdk=26 装 COUI 会在 AGP 元数据检查时失败，
// 所以这里上调到 37 / 33；phase9 APK 本身的 minSdk 也已经是 33。
// 见 PORTING_NOTES.md「COUI 版本」一节。
android {
    namespace = "com.hongguo.android"
    compileSdk {
        version = release(37) { minorApiLevel = 0 }
    }
    defaultConfig {
        applicationId = "com.hongguo.android"
        minSdk = 33
        targetSdk = 36
        // 上游同步至 da69d7b（v0.9.3-beta.4 + #94）后的 COUI 版本。versionCode 必须高于此前装过的任何版本
        // （0.8.8-COUI = 61），本版定为 68。
        versionCode = providers.gradleProperty("appVersionCode").orElse("68").get().toInt()
        versionName = providers.gradleProperty("appVersionName").orElse("0.9.3-beta.4-COUI").get()
        buildConfigField("String", "UPDATE_REPOSITORY", "\"NHXXHNWAN/hongguo-android-COUI\"")
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"https://github.com/NHXXHNWAN/hongguo-android-COUI/releases/latest/download/update.json\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // 正式签名：keystore 文件只由环境变量 HONGGUO_KEYSTORE_FILE 指定（GitHub Actions 从唯一的 secret
    // HONGGUO_KEYSTORE_BASE64 解码到临时目录，见 .github/workflows/release.yml），keystore 本身不进仓库。
    // 钥匙库 / 钥匙密码按维护者的选择设为固定公开值，不是机密；保护靠的是 keystore 文件不公开。
    // 没设这个变量时 release 回落到本机 debug 签名，PR、fork 和本地构建也能编过——但这种包不能发布
    // （工作流会校验证书指纹）。
    val releaseKeystoreFile = providers.environmentVariable("HONGGUO_KEYSTORE_FILE").orNull
    val hasReleaseSigning = !releaseKeystoreFile.isNullOrEmpty()
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystoreFile!!)
                storePassword = "hongguo-release"
                keyAlias = "hongguo"
                keyPassword = "hongguo-release"
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.getByName(if (hasReleaseSigning) "release" else "debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures { compose = true; buildConfig = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    testOptions { unitTests.isReturnDefaultValues = true }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.media3:media3-exoplayer:1.8.0")
    implementation("androidx.media3:media3-ui:1.8.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // 上游 v0.9.x 已不再使用 BouncyCastle（bcprov），随上游移除。
    // COUI 2.1.0（ColorOS 17 设计组件，Maven Central，group 为
    // io.github.suqi8.coui.kmp——注意是点不是横杠，coui-kmp 这个 group 不存在）。
    // 2.1.0 是唯一覆盖 phase9 反编译里全部 104 个 COUI import 的版本：
    // 1.1.0 缺 31 个（含整个 effect 包和 COUIThemeColors），2.0.0 缺
    // COUIFlingBehaviorKt。见 PORTING_NOTES.md。
    implementation("io.github.suqi8.coui.kmp:coui-ui-android:2.1.0")
    implementation("io.github.suqi8.coui.kmp:coui-preference-android:2.1.0")
    implementation("io.github.suqi8.coui.kmp:coui-icons-android:2.1.0")
    implementation("io.github.suqi8.coui.kmp:coui-blur-android:2.1.0")
    implementation("io.github.suqi8.coui.kmp:coui-squircle-android:2.1.0")
    // COUI 第二十四轮：页面栈改用 COUI 官方示例 app 同款的 coui-navigation3-ui NavDisplay
    // （example/shared/build.gradle.kts:71–74，版本同 gradle/libs.versions.toml:10–11）。
    implementation("io.github.suqi8.coui.kmp:coui-navigation3-ui-android:2.1.0")
    implementation("androidx.navigation3:navigation3-runtime-android:1.1.4")
    implementation("androidx.navigationevent:navigationevent-compose-android:1.1.2")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.08.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}
