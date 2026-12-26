import 'package:flutter/material.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('JPush vendor channels example')),
        body: const Center(
          child: Text(
            'Configure vendor-channel credentials under jpush_android in example/pubspec.yaml.',
          ),
        ),
      ),
    );
  }
}
