import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:arp_service/arp_service.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Arp Service Example',
      theme: ThemeData(primarySwatch: Colors.blue),
      home: const ScanPage(),
    );
  }
}

class ScanPage extends StatefulWidget {
  const ScanPage({super.key});

  @override
  State<ScanPage> createState() => _ScanPageState();
}

class _ScanPageState extends State<ScanPage> {
  List<dynamic> _devices = [];
  bool _isScanning = false;

  Future<void> _startScan() async {
    setState(() => _isScanning = true);
    try {
      final result = await ArpService().scan(timeout: 200, maxConcurrency: 64);
      setState(() {
        _devices = result;
      });
    } catch (e) {
      setState(() {
        _devices = [
          {"error": e.toString()}
        ];
      });
    } finally {
      setState(() => _isScanning = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("ARP Scanner Example")),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(12.0),
            child: ElevatedButton(
              onPressed: _isScanning ? null : _startScan,
              child: Text(_isScanning ? "Scanning..." : "Start Scan"),
            ),
          ),
          Expanded(
            child: ListView.builder(
              itemCount: _devices.length,
              itemBuilder: (context, index) {
                final dev = _devices[index];
                return Card(
                  margin: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                  child: Padding(
                    padding: const EdgeInsets.all(12.0),
                    child: Text(
                      const JsonEncoder.withIndent('  ').convert(dev),
                      style: const TextStyle(fontFamily: 'monospace'),
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
