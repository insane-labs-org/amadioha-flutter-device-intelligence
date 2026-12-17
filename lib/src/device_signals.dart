/// Native device-intelligence contract shared across Amadioha SDKs.
/// Partners attach this payload (or its map form) to `/get-risk`.
/// IP geo / ASN / VPN enrichment is performed server-side — not by this SDK.
class DeviceSignals {
  /// Stable install-backed ID (hashed). Persists across sessions.
  final String deviceId;

  /// `mobile` | `tablet` | `web` | `pos`
  final String deviceType;

  /// e.g. `iOS` / `Android`
  final String os;

  /// e.g. `17.2` / `14`
  final String osVersion;

  /// Marketing or raw model
  final String model;

  /// Host app version name
  final String appVersion;

  /// Host app build number
  final String appBuild;

  /// SDK release constant
  final String sdkVersion;

  /// ISO-8601 UTC collect time
  final String collectedAt;

  /// `wifi` | `cellular` | `wired` | `unknown`
  final String? connectionType;

  /// Carrier name when available
  final String? carrier;

  const DeviceSignals({
    required this.deviceId,
    required this.deviceType,
    required this.os,
    required this.osVersion,
    required this.model,
    required this.appVersion,
    required this.appBuild,
    required this.sdkVersion,
    required this.collectedAt,
    this.connectionType,
    this.carrier,
  });

  factory DeviceSignals.fromMap(Map<Object?, Object?> map) {
    String req(String key) {
      final v = map[key];
      if (v == null) return '';
      return v.toString();
    }

    String? opt(String key) {
      final v = map[key];
      if (v == null) return null;
      final s = v.toString();
      return s.isEmpty ? null : s;
    }

    return DeviceSignals(
      deviceId: req('device_id'),
      deviceType: req('device_type'),
      os: req('os'),
      osVersion: req('os_version'),
      model: req('model'),
      appVersion: req('app_version'),
      appBuild: req('app_build'),
      sdkVersion: req('sdk_version'),
      collectedAt: req('collected_at'),
      connectionType: opt('connection_type'),
      carrier: opt('carrier'),
    );
  }

  /// Snake_case map for easy merge into risk request bodies.
  Map<String, dynamic> asMap() {
    final map = <String, dynamic>{
      'device_id': deviceId,
      'device_type': deviceType,
      'os': os,
      'os_version': osVersion,
      'model': model,
      'app_version': appVersion,
      'app_build': appBuild,
      'sdk_version': sdkVersion,
      'collected_at': collectedAt,
    };
    if (connectionType != null) map['connection_type'] = connectionType;
    if (carrier != null) map['carrier'] = carrier;
    return map;
  }
}
