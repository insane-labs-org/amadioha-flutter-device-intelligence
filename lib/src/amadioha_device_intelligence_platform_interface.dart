import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'amadioha_device_intelligence_method_channel.dart';
import 'device_signals.dart';

abstract class AmadiohaDeviceIntelligencePlatform extends PlatformInterface {
  AmadiohaDeviceIntelligencePlatform() : super(token: _token);

  static final Object _token = Object();

  static AmadiohaDeviceIntelligencePlatform _instance =
      MethodChannelAmadiohaDeviceIntelligence();

  static AmadiohaDeviceIntelligencePlatform get instance => _instance;

  static set instance(AmadiohaDeviceIntelligencePlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<void> start() {
    throw UnimplementedError('start() has not been implemented.');
  }

  Future<DeviceSignals> collect() {
    throw UnimplementedError('collect() has not been implemented.');
  }
}
