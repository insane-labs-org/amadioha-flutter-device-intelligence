import 'amadioha_device_intelligence_platform_interface.dart';
import 'device_signals.dart';

/// Public entry point for the Amadioha Flutter device-intelligence SDK.
///
/// Wraps the native iOS (Swift) and Android (Kotlin) collectors over a method channel.
///
/// ```dart
/// await AmadiohaDeviceIntelligence.start();
/// final signals = await AmadiohaDeviceIntelligence.collect();
/// body['device'] = signals.asMap();
/// ```
class AmadiohaDeviceIntelligence {
  AmadiohaDeviceIntelligence._();

  /// SDK semver — also embedded on every [DeviceSignals] payload.
  static const String version = '0.1.0';

  /// Begin path / network monitoring so `connection_type` is available on collect.
  static Future<void> start() {
    return AmadiohaDeviceIntelligencePlatform.instance.start();
  }

  /// Collect the native device-intelligence contract.
  static Future<DeviceSignals> collect() {
    return AmadiohaDeviceIntelligencePlatform.instance.collect();
  }
}
