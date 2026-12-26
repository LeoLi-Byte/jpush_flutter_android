import 'package:flutter_test/flutter_test.dart';

import 'package:jpush_flutter_android_example/main.dart';

void main() {
  testWidgets('example app starts successfully', (WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());

    expect(find.text('JPush vendor channels example'), findsOneWidget);
    expect(find.textContaining('jpush_android'), findsOneWidget);
  });
}
