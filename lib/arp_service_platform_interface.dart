import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'arp_service_method_channel.dart';

abstract class ArpServicePlatform extends PlatformInterface {
  /// Constructs a ArpServicePlatform.
  ArpServicePlatform() : super(token: _token);

  static final Object _token = Object();

  static ArpServicePlatform _instance = MethodChannelArpService();

  /// The default instance of [ArpServicePlatform] to use.
  ///
  /// Defaults to [MethodChannelArpService].
  static ArpServicePlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [ArpServicePlatform] when
  /// they register themselves.
  static set instance(ArpServicePlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }

  Future<List<dynamic>> scan(
      {int timeout = 200, int maxConcurrency = 64}) async {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}
