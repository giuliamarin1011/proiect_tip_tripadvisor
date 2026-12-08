
class Atractie {
  final int id;
  final String nume;
  final String descriere;
  final String adresa;
  final int? idOras;
  final String numeOras;
  final String program;
  final double? latitudine;
  final double? longitudine;
  final double? pretIntrare;

  const Atractie({
    required this.id,
    required this.nume,
    required this.descriere,
    required this.adresa,
    this.idOras,
    required this.numeOras,
    required this.program,
    this.latitudine,
    this.longitudine,
    this.pretIntrare,
  });

  factory Atractie.fromJson(Map<String, dynamic> json) {
    return Atractie(
      id: json['id'] as int,
      nume: json['nume']?.toString() ?? '',
      descriere: json['descriere']?.toString() ?? '',
      adresa: json['adresa']?.toString() ?? '',
      idOras: json['idOras'] as int?,
      numeOras: json['numeOras']?.toString() ?? '',
      program: json['program']?.toString() ?? '',
      latitudine: (json['latitudine'] as num?)?.toDouble(),
      longitudine: (json['longitudine'] as num?)?.toDouble(),
      pretIntrare: (json['pretIntrare'] as num?)?.toDouble(),
    );
  }
}
