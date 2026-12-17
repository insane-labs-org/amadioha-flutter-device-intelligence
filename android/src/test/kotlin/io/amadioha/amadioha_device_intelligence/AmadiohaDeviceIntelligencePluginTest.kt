package io.amadioha.amadioha_device_intelligence

import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import org.mockito.Mockito
import kotlin.test.Test

internal class AmadiohaDeviceIntelligencePluginTest {
  @Test
  fun onMethodCall_unknownMethod_callsNotImplemented() {
    val plugin = AmadiohaDeviceIntelligencePlugin()
    val call = MethodCall("unknown", null)
    val mockResult: MethodChannel.Result = Mockito.mock(MethodChannel.Result::class.java)
    plugin.onMethodCall(call, mockResult)
    Mockito.verify(mockResult).notImplemented()
  }
}
