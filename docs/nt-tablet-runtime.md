# NT Tablet Runtime for Android

NT Tablet Runtime is a separately named Android fork based on the open-source PocketNT project. It uses its own application name, launcher icon, package ID (`com.pocketnt.app.redmi`), update/report links, and signing identity. It is not affiliated with or supported by the PocketNT authors.

## Build and artifact

`.github/workflows/nt-tablet-runtime-android.yml` builds the ARM64 APK on pushes that change Android, kernel, driver, setup, shell, or build-script files; it can also be started with `workflow_dispatch`. It uses the project build script and toolchain pins from the existing `Build` workflow, then verifies the manifest package, APK signature, ARM64 ABI, and ELF architecture. The APK and a run-specific Markdown report are uploaded as the `NT-Tablet-Runtime-Android-arm64` artifact.

The workflow requires these repository Actions secrets:

- `NT_TABLET_SIGNING_KEY_BASE64`: base64-encoded JKS keystore for this app.
- `NT_TABLET_SIGNING_PASSWORD`: the keystore and key password. The keystore must contain the `nt-tablet-runtime` alias.

The signing identity must remain stable for updates. Never commit the keystore or password. A build intentionally fails before compilation if either secret is absent or the alias cannot be opened.

## Device and graphics limits

The Android package includes ARM64 native code and requests landscape orientation, as the existing app does. Windows execution requires a host page size of exactly 4096 bytes; the app and native executable keep their existing checks and do not bypass the restriction. The target device's actual page size must be read on that physical device.

The Android system Vulkan driver remains the default. The project already probes graphics capability at runtime, lets a user import a custom driver such as Turnip, and returns to the system driver when a custom driver fails. This build does not bundle, force, or claim compatibility with a particular Turnip release or Vulkan extension. Memory and GPU capabilities are discovered at runtime; no fixed RAM amount or device-specific performance setting is assumed.

## What CI does not test

The hosted build verifies packaging and signing, but has no Android device. It does not measure Redmi Pad Pro 5G page size, Android/HyperOS behavior, Vulkan initialization on Adreno 710, sustained thermals, frame pacing, or Windows application compatibility. Run `scripts/test_app.sh` on every connected real device and manually check Start, File Explorer and folder navigation, and Notepad typing/saving in the signed APK before making a release. Do not treat the hosted artifact as a hardware-validated release.
