
class Oras {
  final int id;
  final String nume;
  final String judet;
  final String tara;
  final String descriere;
  final double? latitudine;
  final double? longitudine;

  const Oras({
    required this.id,
    required this.nume,
    required this.judet,
    required this.tara,
    required this.descriere,
    this.latitudine,
    this.longitudine,
  });

  factory Oras.fromJson(Map<String, dynamic> json) {
    return Oras(
      id: json['id'] as int,
      nume: json['nume']?.toString() ?? '',
      judet: json['judet']?.toString() ?? '',
      tara: json['tara']?.toString() ?? '',
      descriere: json['descriere']?.toString() ?? '',
      latitudine: (json['latitudine'] as num?)?.toDouble(),
      longitudine: (json['longitudine'] as num?)?.toDouble(),
    );
  }

  String get locatie {
    return [
      judet,
      tara,
    ].where((element) => element.trim().isNotEmpty).join(', ');
  }
}
