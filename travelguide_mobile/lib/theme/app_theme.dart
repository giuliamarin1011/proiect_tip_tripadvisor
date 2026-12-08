
import 'package:flutter/material.dart';

class AppTheme {
  static const Color green = Color(0xFF315C48);
  static const Color darkGreen = Color(0xFF263B30);
  static const Color lightGreen = Color(0xFFE5EEE8);
  static const Color background = Color(0xFFF7F8F5);

  static ThemeData get light {
    return ThemeData(
      useMaterial3: true,
      scaffoldBackgroundColor: background,
      colorScheme: ColorScheme.fromSeed(
        seedColor: green,
        primary: green,
        surface: Colors.white,
      ),
      appBarTheme: const AppBarTheme(
        backgroundColor: green,
        foregroundColor: Colors.white,
        centerTitle: false,
        elevation: 0,
      ),
      cardTheme: CardThemeData(
        color: Colors.white,
        elevation: 1,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(18),
        ),
      ),
      fontFamily: 'Arial',
    );
  }
}
