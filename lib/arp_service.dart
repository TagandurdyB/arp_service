import 'arp_service_platform_interface.dart';

class ArpService {
  Future<String?> getPlatformVersion() {
    return ArpServicePlatform.instance.getPlatformVersion();
  }

  Future<List<dynamic>> scan(
      {int timeout = 200, int maxConcurrency = 64}) async {
    return ArpServicePlatform.instance
        .scan(timeout: timeout, maxConcurrency: maxConcurrency);
  }
}
