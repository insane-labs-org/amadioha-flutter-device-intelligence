import 'package:flutter/material.dart';
import 'package:amadioha_device_intelligence/amadioha_device_intelligence.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  String _status = 'Collecting…';
  DeviceSignals? _signals;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      await AmadiohaDeviceIntelligence.start();
      final signals = await AmadiohaDeviceIntelligence.collect();
      if (!mounted) return;
      setState(() {
        _signals = signals;
        _status = 'OK';
      });
    } catch (e) {
      if (!mounted) return;
      setState(() => _status = 'Error: $e');
    }
  }

  @override
  Widget build(BuildContext context) {
    final signals = _signals;
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Amadioha Device Intelligence')),
        body: Padding(
          padding: const EdgeInsets.all(24),
          child: signals == null
              ? Text(_status)
              : SelectableText(
                  signals.asMap().entries
                      .map((e) => '${e.key}: ${e.value}')
                      .join('\n'),
                ),
        ),
      ),
    );
  }
}
