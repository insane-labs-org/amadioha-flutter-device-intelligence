# Amadioha Flutter Device Intelligence

Flutter plugin that wraps the **native iOS (Swift)** and **Android (Kotlin)** Amadioha device-intelligence cores for fraud risk scoring.

IP geo / ASN / VPN enrichment is **server-side** (integrated engine). This SDK only collects on-device signals.

## Contract (`DeviceSignals`)

| Field | JSON key | Source |
|-------|----------|--------|
| Stable device id (hashed) | `device_id` | Native Keychain / EncryptedSharedPreferences → SHA-256 |
| Device type | `device_type` | `mobile` / `tablet` / … |
| OS | `os` | Platform |
| OS version | `os_version` | Platform |
| Model | `model` | Platform |
| App version | `app_version` | Host app |
| App build | `app_build` | Host app |
| SDK version | `sdk_version` | `0.1.0` |
| Collected at | `collected_at` | ISO-8601 UTC |
| Connection | `connection_type` | Native network APIs |
| Carrier | `carrier` | Native telephony APIs |

## Install

```yaml
dependencies:
  amadioha_device_intelligence:
    git:
      url: https://github.com/insane-labs-org/amadioha-flutter-device-intelligence.git
      ref: 0.1.0
```

## Usage

```dart
import 'package:amadioha_device_intelligence/amadioha_device_intelligence.dart';

// App launch (optional — warms connection_type)
await AmadiohaDeviceIntelligence.start();

// Right before POST /api/v1/get-risk (same request — no separate store API)
final signals = await AmadiohaDeviceIntelligence.collect();
final body = <String, dynamic>{/* transaction fields */};
body['device'] = signals.asMap();
body['device_id'] = signals.deviceId;
body['device_type'] = signals.deviceType;
```

Integrated Amadioha accepts the nested `device` object, upserts `customer_devices`, and returns `device` + `network` on the risk response.

## Native cores

This package embeds and bridges:

- [amadioha-swift-device-intelligence](https://github.com/insane-labs-org/amadioha-swift-device-intelligence)
- [amadioha-kotlin-device-intelligence](https://github.com/insane-labs-org/amadioha-kotlin-device-intelligence)

Same snake_case JSON keys on every platform.

## License

Proprietary — Insane Labs / Amadioha.
