
import 'package:flutter_test/flutter_test.dart';
import 'package:travelguide_mobile/main.dart';

void main() {
  testWidgets('TravelGuide app loads', (WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());

    expect(find.text('TravelGuide'), findsOneWidget);
  });
}
