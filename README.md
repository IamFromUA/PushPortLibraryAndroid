# PushPort Android SDK

[PushPort · Setup and first notification](https://pushport.dev/integrations/android/) · [SDK](https://pushport.dev/docs/android/)

**Version 0.2.0** adds [named profile parameters](#profile-parameters-020).

Android push notifications with a small Kotlin API, automatic installation registration, and application locale synchronization.

```kotlin
PushPort.initWithContext(this, "PUSHPORT_APP_ID")
```

**Android SDK 0.2.0** uses Maven coordinates `dev.pushport:android-sdk:0.2.0`. The SDK is licensed under [Apache License 2.0](LICENSE).

SDK 0.0.5 supports static GIF images and retains big pictures up to 2000 pixels per side. The default download limit remains 5 MiB (optionally 1–20 MiB).

SDK 0.0.4 added separate Android thumbnails and custom status icons. See [Android icons](docs/rich-notifications.md#android-icons-sdk-004). Published SDK 0.0.3 and older ignore these optional fields and retain their existing notification behavior.

## Integration

1. Create an application in the PushPort dashboard and configure its Firebase credentials there.
2. Add the SDK dependency to your Android application:

   ```kotlin
   dependencies {
       implementation("dev.pushport:android-sdk:0.2.0")
   }
   ```

3. Initialize PushPort from your `Application.onCreate` and request notification permission from an activity when appropriate.

The dependency resolves through `mavenCentral()`. Add `google()` for Android and Firebase dependencies. No private repository, credentials or manual AAR download is needed.

Firebase Messaging, WorkManager, manifest components, and consumer R8 rules are included through the dependency. The host application does not need a PushPort service-account key, `google-services.json`, or Google Services Gradle plugin for this integration. Its own Firebase integration can remain independent.

**Requirements:** Android 6.0 / API 23+, a device with Google Play services for FCM delivery, and a reachable PushPort backend. This project builds with compile SDK 36, AGP 9.2.1 and Java 17 bytecode. See the [compatibility policy](docs/compatibility.md) before integrating into an older toolchain.

## Application profiles

Available in Android SDK 0.1.1.

All accounts have access to app profiles by default. An operator can change access under **Users**. Profiles start off for each project. The owner or a manager can enable **App profiles** at project creation or in Settings. Each project has up to three named profiles including `default`. IDs survive renames. The optional `value` is public and can identify a screen or a content variant.

```kotlin
val profile = PushPort.resolveAppProfile(context) // after initialization, in a coroutine
if (profile.value == "catalog") openCatalog() else openHome()
```

Use `PushPort.appProfile(context)` for an immediate local read.

The startup check shares the normal configuration request. When the network is slow, the resolver waits up to about one second and uses the last confirmed profile, or `default` on the first offline launch. Turning either switch off selects the default on the next successful check. The app chooses its own screen and can ignore unknown values. Reading the profile needs no notification permission.

## Documentation

| Guide | Covers |
| --- | --- |
| [Quick start](docs/quick-start.md) | Kotlin and Java integration, permissions, local testing |
| [API reference](docs/api.md) | Public contracts and generated Dokka reference |
| [Architecture](docs/architecture.md) | Responsibilities, dependency rules, extension points |
| [Notification images and links](docs/rich-notifications.md) | Image limits, click behavior, network access |
| [Delivery diagnostics](docs/notification-reports.md) | Device receipt, image outcomes, click timestamps and estimated returns |
| [Data and lifecycle](docs/data-and-lifecycle.md) | Collected data, synchronization, retries, storage |
| [Compatibility](docs/compatibility.md) | API baseline, persistent components, versioning |
| [Data and users](docs/data-and-users.md) | Collected fields, sessions, consent and verified External ID (available since 0.0.2) |
| [Testing](docs/testing.md) | Local checks, consumer verification, emulator scenarios |
| [Release process](docs/releasing.md) | Maven artifacts, publishing and maintaining releases |
| [Licensing](docs/licensing.md) | SDK license, attribution and distribution scope |
| [Roadmap](docs/roadmap.md) | Current limits and directions for growth |
| [Contributing](CONTRIBUTING.md) | Development and review conventions |
| [Changelog](CHANGELOG.md) | Changes and migration notes |

## Working on the SDK

Source code and contribution instructions are available in [PushPortLibraryAndroid](https://github.com/IamFromUA/PushPortLibraryAndroid) and the [contributing guide](CONTRIBUTING.md). The [verification workflow](.github/workflows/verify.yml) uses Gradle to test the SDK, verify the local Maven package and compile a Kotlin/Java consumer with R8. See [release process](docs/releasing.md) for publisher setup.

## Design

The public surface is `PushPort`, `PushPortConfig`, `PushPortStatus`, and `PushPortUser`. Internal services receive their dependencies through constructors. Core synchronization rules depend on models and narrow interfaces; Android, storage, JSON and Firebase stay in adapters. Architecture tests enforce these boundaries.

SDK initialization remains explicit. No activity is retained, no permission dialog is shown automatically, and no network call runs in the public initialization or status method.

The default service address is `https://pushport.dev`. For local testing, use an explicit development endpoint as shown in the quick start.

## License and publisher

Copyright 2026 Oleh Yurkov. Licensed under the [Apache License, Version 2.0](LICENSE). See [NOTICE](NOTICE) for attribution and [licensing](docs/licensing.md) for scope and redistribution guidance.

PushPort is the project's public name. The SDK publisher and copyright holder is Oleh Yurkov; the public contact is [support@pushport.dev](mailto:support@pushport.dev).

This license covers this SDK module, including its source code, tests, build scripts and documentation. Other PushPort services and sibling projects have separate terms. Third-party dependencies retain their own licenses. The [release process](docs/releasing.md) documents publisher setup and future releases.

See [partner tracking links](docs/partner-integration.md) for application-side URL construction using the confirmed user ID.

### Profile parameters (0.2.0)

Each profile can carry up to five optional public strings. Names are case-sensitive and use ASCII letters, digits, hyphens and underscores. Names and values support up to 1000 characters. Values may contain Unicode, whitespace or an empty string. Read a value with `profile.parameters["Theme_ID"]`. Parameters follow the selected profile, including the cached offline result.
