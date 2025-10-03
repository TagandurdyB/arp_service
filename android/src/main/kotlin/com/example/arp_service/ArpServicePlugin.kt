package com.example.arp_service

import androidx.annotation.NonNull

import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

import android.content.Context
import kotlinx.coroutines.*

/** ArpServicePlugin */
class ArpServicePlugin: FlutterPlugin, MethodCallHandler {
  /// The MethodChannel that will the communication between Flutter and native Android
  ///
  /// This local reference serves to register the plugin with the Flutter Engine and unregister it
  /// when the Flutter Engine is detached from the Activity
  private lateinit var channel : MethodChannel
  private lateinit var appContext: Context
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
    appContext = flutterPluginBinding.applicationContext
    channel = MethodChannel(flutterPluginBinding.binaryMessenger, "arp_service")
    channel.setMethodCallHandler(this)
  }

  override fun onMethodCall(call: MethodCall, result: Result) {
    if (call.method == "getPlatformVersion") {
      result.success("Android ${android.os.Build.VERSION.RELEASE}")
    } else if (call.method == "scan") {
      val args = call.arguments as? Map<*, *>
      val timeout = (args?.get("timeout") as? Int) ?: 200
      val concurrency = (args?.get("maxConcurrency") as? Int) ?: 64

      scope.launch {
        try {
          val scanner = NetworkScanner(appContext)
          val list = scanner.scan(timeoutMs = timeout, maxConcurrency = concurrency)
          withContext(Dispatchers.Main) {
            result.success(list)
          }
        } catch (e: Exception) {
          withContext(Dispatchers.Main) {
            result.error("SCAN_ERROR", e.message, null)
          }
        }
      }
    } else {
      result.notImplemented()
    }
  }

  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    channel.setMethodCallHandler(null)
  }
}
