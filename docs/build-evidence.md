# Dependency inventory and build evidence

Build on 2 December 2026 with Debian OpenJDK 21.0.13, Gradle 8.9, Android platform 35 revision 2, Build-Tools 35.0.0, and Platform-Tools 37.0.3. The JVM target is 17. Package dev.spen.diagnostic targets Android API 35 with minimum API 34.

| Scope | Pinned dependency |
|---|---|
| Build | Android Gradle Plugin 8.7.3 |
| Build | Kotlin Android and Compose compiler plugins 2.0.21 |
| Runtime | androidx.activity:activity-compose 1.10.1 |
| Runtime | androidx.compose.material3:material3 1.3.2 |
| Runtime | org.jetbrains.kotlinx:kotlinx-coroutines-android 1.9.0 |
| Runtime | dev.rikka.shizuku:api and provider 13.1.5 |
| Test | junit:junit 4.13.2 |
| Optional private build only | Samsung sdk-v1.0.0.jar and spenremote-v1.0.2.jar, user-supplied subject to vendor terms |

[Exact runtime coordinates and POM license metadata](runtime-dependencies.json), [resolved configuration lock](../app/gradle.lockfile) and [Gradle SHA-256 verification metadata](../gradle/verification-metadata.xml). Runtime POM metadata is incomplete for Guava listenablefuture 1.0. Guava's upstream project publishes Apache-2.0 terms. Review individual artifact notices and redistribution rights before a release. [Guava release license](https://github.com/google/guava/blob/v27.1/LICENSE)

The [OSV Maven scan](osv-maven.json) covered 386 resolved build, test and runtime coordinates. No OSV Maven match was returned for the 83 debug-runtime coordinates. OSV flagged 16 toolchain-side coordinates, including Netty, Protobuf, Commons IO and Kotlin Gradle plugin. Review and upgrade affected build dependencies before release. This scan provides a date-bounded advisory snapshot.

## Results

- Clean debug assemble, unit tests and lint succeeded in one dependency-verified Gradle invocation. Two tests passed with zero failures. Lint reported zero errors and three newer-version warnings.
- APK signature verification passed with APK Signature Scheme v2 and one Android Debug signer. APK ZIP alignment checks passed. APK inspection found no Samsung SDK/adapter classes and no INTERNET permission. The only requested permissions are the AndroidX signature receiver permission and Shizuku API permission. Accessibility service binding requires Android's BIND_ACCESSIBILITY_SERVICE permission.
- The optional raw adapter was not compiled against vendor JARs. Physical installation, interoperability, firmware identification and sensor tests are pending. ADB listed no devices. Hermes authentication and endpoint reachability remain unverified.

APK SHA-256: `467bdab176c0c4ffaadd246ce19a4c3241ef3d6ccbf98eafac4268465e948b37`

Debug signing certificate SHA-256: `0247601d8aeb5fe7c18b1f3ddc58118a0180c8b368f206687b74d569f2ce3cd0`
