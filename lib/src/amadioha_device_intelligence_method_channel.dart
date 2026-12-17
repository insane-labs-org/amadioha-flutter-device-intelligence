import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'amadioha_device_intelligence_platform_interface.dart';
import 'device_signals.dart';

/// Method-channel implementation that talks to the native iOS/Android cores.
class MethodChannelAmadiohaDeviceIntelligence
    extends AmadiohaDeviceIntelligencePlatform {
  @visibleForTesting
  final methodChannel = const MethodChannel('amadioha_device_intelligence');

  @override
  Future<void> start() async {
    await methodChannel.invokeMethod<void>('start');
  }

  @override
  Future<DeviceSignals> collect() async {
    final result = await methodChannel.invokeMethod<Map<Object?, Object?>>(
      'collect',
    );
    if (result == null) {
      throw StateError('Native collect() returned null');
    }
    return DeviceSignals.fromMap(result);
  }
}
