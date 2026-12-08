
import 'package:flutter/material.dart';

import '../models/oras.dart';
import '../models/atractie.dart';
import '../services/api_service.dart';
import '../widgets/attraction_card.dart';
import 'attraction_details_screen.dart';

class CityDetailsScreen extends StatefulWidget {
  final int idOras;

  const CityDetailsScreen({
    super.key,
    required this.idOras,
  });

  @override
  State<CityDetailsScreen> createState() =>
      _CityDetailsScreenState();
}

class _CityDetailsScreenState extends State<CityDetailsScreen> {
  final ApiService api = ApiService();

  Oras? oras;
  List<Atractie> atractii = [];

  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    loadDetails();
  }

  Future<void> loadDetails() async {
    setState(() {
      loading = true;
      error = null;
    });

    try {
      final results = await Future.wait([
        api.getOras(widget.idOras),
        api.getAtractii(idOras: widget.idOras),
      ]);

      if (!mounted) return;

      setState(() {
        oras = results[0] as Oras;
        atractii = results[1] as List<Atractie>;
        loading = false;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        error = 'Nu am putut încărca detaliile orașului.';
        loading = false;
      });
    }
  }

  void openAttraction(Atractie atractie) {
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) => AttractionDetailsScreen(
          idAtractie: atractie.id,
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(oras?.nume ?? 'Detalii oraș'),
      ),
      body: loading
          ? const Center(child: CircularProgressIndicator())
          : error != null
          ? Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(error!),
            const SizedBox(height: 12),
            ElevatedButton(
              onPressed: loadDetails,
              child: const Text('Reîncearcă'),
            ),
          ],
        ),
      )
          : RefreshIndicator(
        onRefresh: loadDetails,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            Container(
              height: 150,
              decoration: BoxDecoration(
                color: const Color(0xFFE5EEE8),
                borderRadius: BorderRadius.circular(20),
              ),
              child: const Icon(
                Icons.location_city,
                size: 75,
                color: Color(0xFF315C48),
              ),
            ),
            const SizedBox(height: 20),
            Text(
              oras!.nume,
              style: const TextStyle(
                fontSize: 27,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              oras!.locatie,
              style: const TextStyle(
                color: Colors.black54,
                fontSize: 15,
              ),
            ),
            const SizedBox(height: 18),
            const Text(
              'Despre oraș',
              style: TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 8),
            Text(
              oras!.descriere.isNotEmpty
                  ? oras!.descriere
                  : 'Nu există încă o descriere disponibilă.',
              style: const TextStyle(fontSize: 15),
            ),
            const SizedBox(height: 28),
            Text(
              'Atracții turistice (${atractii.length})',
              style: const TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 14),
            if (atractii.isEmpty)
              const Text(
                'Nu există atracții înregistrate pentru acest oraș.',
              )
            else
              ...atractii.map(
                    (atractie) => AttractionCard(
                  atractie: atractie,
                  onTap: () => openAttraction(atractie),
                ),
              ),
          ],
        ),
      ),
    );
  }
}
