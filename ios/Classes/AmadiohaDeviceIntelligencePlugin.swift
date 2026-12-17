import Flutter
import UIKit

/// Flutter bridge over the Amadioha Swift device-intelligence core.
public class AmadiohaDeviceIntelligencePlugin: NSObject, FlutterPlugin {
  public static func register(with registrar: FlutterPluginRegistrar) {
    let channel = FlutterMethodChannel(
      name: "amadioha_device_intelligence",
      binaryMessenger: registrar.messenger()
    )
    let instance = AmadiohaDeviceIntelligencePlugin()
    registrar.addMethodCallDelegate(instance, channel: channel)
  }

  public func handle(_ call: FlutterMethodCall, result: @escaping FlutterResult) {
    switch call.method {
    case "start":
      AmadiohaDeviceIntelligence.start()
      result(nil)
    case "collect":
      let signals = AmadiohaDeviceIntelligence.collect()
      result(signals.asDictionary())
    default:
      result(FlutterMethodNotImplemented)
    }
  }
}
