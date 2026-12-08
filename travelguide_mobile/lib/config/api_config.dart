class ApiConfig {
  static const String baseUrl =
      'https://familiar-interpretation-owns-gained.trycloudflare.com';
  static const Duration timeout =
  Duration(seconds: 20);

  static String get oraseUrl => '$baseUrl/api/orase';

  static String get atractiiUrl => '$baseUrl/api/atractii';

  static String orasUrl(int id) =>
      '$baseUrl/api/orase/$id';

  static String atractieUrl(int id) =>
      '$baseUrl/api/atractii/$id';

  static String meteoUrl(int idOras) =>
      '$baseUrl/api/meteo/orase/$idOras';
}