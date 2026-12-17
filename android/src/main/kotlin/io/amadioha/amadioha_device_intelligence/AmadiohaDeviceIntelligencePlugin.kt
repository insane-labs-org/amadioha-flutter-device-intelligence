package io.amadioha.amadioha_device_intelligence

import android.content.Context
import io.amadioha.deviceintelligence.AmadiohaDeviceIntelligence
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

/** Flutter bridge over the Amadioha Kotlin device-intelligence core. */
class AmadiohaDeviceIntelligencePlugin : FlutterPlugin, MethodCallHandler {
  private lateinit var channel: MethodChannel
  private var appContext: Context? = null

  override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    appContext = binding.applicationContext
    channel = MethodChannel(binding.binaryMessenger, "amadioha_device_intelligence")
    channel.setMethodCallHandler(this)
  }

  override fun onMethodCall(call: MethodCall, result: Result) {
    val context = appContext
    if (context == null) {
      result.error("no_context", "Application context unavailable", null)
      return
    }

    when (call.method) {
      "start" -> {
        AmadiohaDeviceIntelligence.start(context)
        result.success(null)
      }
      "collect" -> {
        val signals = AmadiohaDeviceIntelligence.collect(context)
        result.success(signals.asMap())
      }
      else -> result.notImplemented()
    }
  }

  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    channel.setMethodCallHandler(null)
    appContext = null
  }
}
