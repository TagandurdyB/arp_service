import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'arp_service_platform_interface.dart';

/// An implementation of [ArpServicePlatform] that uses method channels.
class MethodChannelArpService extends ArpServicePlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('arp_service');

  @override
  Future<String?> getPlatformVersion() async {
    final version =
        await methodChannel.invokeMethod<String>('getPlatformVersion');
    return version;
  }

  @override
  Future<List<dynamic>> scan(
      {int timeout = 200, int maxConcurrency = 64}) async {
    final result = await methodChannel.invokeMethod('scan', {
      'timeout': timeout,
      'maxConcurrency': maxConcurrency,
    });
    return (result as List<dynamic>?) ?? <dynamic>[];
  }
}
