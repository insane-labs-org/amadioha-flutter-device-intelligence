import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';

import 'package:amadioha_device_intelligence/amadioha_device_intelligence.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('collect returns device contract', (WidgetTester tester) async {
    await AmadiohaDeviceIntelligence.start();
    final signals = await AmadiohaDeviceIntelligence.collect();
    expect(signals.deviceId.length, 64);
    expect(signals.sdkVersion, AmadiohaDeviceIntelligence.version);
    expect(signals.asMap().containsKey('device_id'), isTrue);
  });
}
