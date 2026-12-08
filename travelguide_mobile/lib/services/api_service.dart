
import 'dart:convert';

import 'package:http/http.dart' as http;

import '../config/api_config.dart';
import '../models/oras.dart';
import '../models/atractie.dart';

class ApiService {
  Future<dynamic> _get(String url) async {
    final response = await http
        .get(
      Uri.parse(url),
      headers: {
        'Accept': 'application/json',
      },
    )
        .timeout(ApiConfig.timeout);

    if (response.statusCode < 200 ||
        response.statusCode >= 300) {
      throw Exception(
        'Eroare server: ${response.statusCode}',
      );
    }

    return jsonDecode(
      utf8.decode(response.bodyBytes),
    );
  }

  Future<List<Oras>> getOrase() async {
    final data = await _get(ApiConfig.oraseUrl);

    if (data is! List) {
      throw Exception('Formatul listei de orașe este invalid.');
    }

    return data
        .map(
          (element) => Oras.fromJson(
        Map<String, dynamic>.from(element),
      ),
    )
        .toList();
  }

  Future<Oras> getOras(int id) async {
    final data = await _get(ApiConfig.orasUrl(id));

    return Oras.fromJson(
      Map<String, dynamic>.from(data),
    );
  }

  Future<List<Atractie>> getAtractii({
    int? idOras,
    String? cautare,
  }) async {
    final queryParameters = <String, String>{};

    if (idOras != null) {
      queryParameters['oras'] = idOras.toString();
    }

    if (cautare != null && cautare.trim().isNotEmpty) {
      queryParameters['q'] = cautare.trim();
    }

    final uri = Uri.parse(ApiConfig.atractiiUrl)
        .replace(queryParameters: queryParameters.isEmpty
        ? null
        : queryParameters);

    final data = await _get(uri.toString());

    if (data is! List) {
      throw Exception('Formatul listei de atracții este invalid.');
    }

    return data
        .map(
          (element) => Atractie.fromJson(
        Map<String, dynamic>.from(element),
      ),
    )
        .toList();
  }

  Future<Atractie> getAtractie(int id) async {
    final data = await _get(ApiConfig.atractieUrl(id));

    return Atractie.fromJson(
      Map<String, dynamic>.from(data),
    );
  }
}
