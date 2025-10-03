import 'package:flutter_test/flutter_test.dart';
import 'package:arp_service/arp_service.dart';
import 'package:arp_service/arp_service_platform_interface.dart';
import 'package:arp_service/arp_service_method_channel.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockArpServicePlatform
    with MockPlatformInterfaceMixin
    implements ArpServicePlatform {
  @override
  Future<String?> getPlatformVersion() => Future.value('42');
  @override
  Future<List<dynamic>> scan(
          {int timeout = 200, int maxConcurrency = 64}) async =>
      Future.value([123]);
}

void main() {
  final ArpServicePlatform initialPlatform = ArpServicePlatform.instance;

  test('$MethodChannelArpService is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelArpService>());
  });

  test('getPlatformVersion', () async {
    ArpService arpServicePlugin = ArpService();
    MockArpServicePlatform fakePlatform = MockArpServicePlatform();
    ArpServicePlatform.instance = fakePlatform;

    expect(await arpServicePlugin.getPlatformVersion(), '42');
  });
}
