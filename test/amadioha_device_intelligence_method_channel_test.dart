import 'package:amadioha_device_intelligence/src/amadioha_device_intelligence_method_channel.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  final platform = MethodChannelAmadiohaDeviceIntelligence();
  const channel = MethodChannel('amadioha_device_intelligence');

  setUp(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (MethodCall call) async {
      if (call.method == 'start') return null;
      if (call.method == 'collect') {
        return <String, Object?>{
          'device_id': 'b' * 64,
          'device_type': 'mobile',
          'os': 'iOS',
          'os_version': '17.2',
          'model': 'iPhone 15',
          'app_version': '1.0.0',
          'app_build': '1',
          'sdk_version': '0.1.0',
          'collected_at': '2026-01-01T00:00:00Z',
          'connection_type': 'cellular',
        };
      }
      return null;
    });
  });

  tearDown(() {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, null);
  });

  test('method channel start and collect', () async {
    await platform.start();
    final signals = await platform.collect();
    expect(signals.deviceId.length, 64);
    expect(signals.os, 'iOS');
    expect(signals.connectionType, 'cellular');
  });
}
