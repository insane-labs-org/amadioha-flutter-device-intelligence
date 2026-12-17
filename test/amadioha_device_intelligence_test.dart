import 'package:amadioha_device_intelligence/amadioha_device_intelligence.dart';
import 'package:amadioha_device_intelligence/src/amadioha_device_intelligence_platform_interface.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class _FakePlatform extends AmadiohaDeviceIntelligencePlatform
    with MockPlatformInterfaceMixin {
  var startCalled = false;

  @override
  Future<void> start() async {
    startCalled = true;
  }

  @override
  Future<DeviceSignals> collect() async {
    return DeviceSignals(
      deviceId: 'a' * 64,
      deviceType: 'mobile',
      os: 'Android',
      osVersion: '14',
      model: 'Pixel 8',
      appVersion: '1.0.0',
      appBuild: '1',
      sdkVersion: '0.1.0',
      collectedAt: '2026-01-01T00:00:00Z',
      connectionType: 'wifi',
    );
  }
}

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  test('version constant', () {
    expect(AmadiohaDeviceIntelligence.version, '0.1.0');
  });

  test('start and collect return contract fields', () async {
    final fake = _FakePlatform();
    AmadiohaDeviceIntelligencePlatform.instance = fake;

    await AmadiohaDeviceIntelligence.start();
    expect(fake.startCalled, isTrue);

    final signals = await AmadiohaDeviceIntelligence.collect();
    expect(signals.deviceId.length, 64);
    expect(signals.deviceType, 'mobile');
    expect(signals.sdkVersion, '0.1.0');

    final map = signals.asMap();
    expect(map['device_id'], signals.deviceId);
    expect(map.containsKey('deviceId'), isFalse);
    expect(map['connection_type'], 'wifi');
  });

  test('DeviceSignals.fromMap reads snake_case', () {
    final signals = DeviceSignals.fromMap({
      'device_id': 'abc',
      'device_type': 'tablet',
      'os': 'iOS',
      'os_version': '17.2',
      'model': 'iPhone',
      'app_version': '2.0',
      'app_build': '10',
      'sdk_version': '0.1.0',
      'collected_at': '2026-01-01T00:00:00Z',
    });
    expect(signals.deviceType, 'tablet');
    expect(signals.osVersion, '17.2');
  });
}
