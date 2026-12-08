
import 'package:flutter/material.dart';

import '../models/atractie.dart';
import '../services/api_service.dart';

class AttractionDetailsScreen extends StatefulWidget {
  final int idAtractie;

  const AttractionDetailsScreen({
    super.key,
    required this.idAtractie,
  });

  @override
  State<AttractionDetailsScreen> createState() =>
      _AttractionDetailsScreenState();
}

class _AttractionDetailsScreenState
    extends State<AttractionDetailsScreen> {
  final ApiService api = ApiService();

  Atractie? atractie;
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    loadAttraction();
  }

  Future<void> loadAttraction() async {
    setState(() {
      loading = true;
      error = null;
    });

    try {
      final result = await api.getAtractie(widget.idAtractie);

      if (!mounted) return;

      setState(() {
        atractie = result;
        loading = false;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        error = 'Nu am putut încărca atracția.';
        loading = false;
      });
    }
  }

  Widget infoRow(IconData icon, String title, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 18),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, color: const Color(0xFF315C48)),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  style: const TextStyle(
                    fontWeight: FontWeight.bold,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  value.isNotEmpty ? value : 'Informație indisponibilă',
                  style: const TextStyle(color: Colors.black54),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  String get priceText {
    final price = atractie?.pretIntrare;

    if (price == null) return 'Informație indisponibilă';
    if (price == 0) return 'Intrare gratuită';

    return '${price.toStringAsFixed(2)}';
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(atractie?.nume ?? 'Detalii atracție'),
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
              onPressed: loadAttraction,
              child: const Text('Reîncearcă'),
            ),
          ],
        ),
      )
          : RefreshIndicator(
        onRefresh: loadAttraction,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            Container(
              height: 180,
              decoration: BoxDecoration(
                color: const Color(0xFFE5EEE8),
                borderRadius: BorderRadius.circular(20),
              ),
              child: const Icon(
                Icons.museum_outlined,
                size: 80,
                color: Color(0xFF315C48),
              ),
            ),
            const SizedBox(height: 22),
            Text(
              atractie!.nume,
              style: const TextStyle(
                fontSize: 26,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 10),
            Text(
              atractie!.descriere.isNotEmpty
                  ? atractie!.descriere
                  : 'Nu există încă o descriere disponibilă.',
              style: const TextStyle(fontSize: 15),
            ),
            const SizedBox(height: 28),
            const Text(
              'Informații utile',
              style: TextStyle(
                fontSize: 20,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 20),
            infoRow(
              Icons.location_city,
              'Oraș',
              atractie!.numeOras,
            ),
            infoRow(
              Icons.location_on_outlined,
              'Adresă',
              atractie!.adresa,
            ),
            infoRow(
              Icons.access_time,
              'Program',
              atractie!.program,
            ),
            infoRow(
              Icons.confirmation_number_outlined,
              'Preț intrare',
              priceText,
            ),
          ],
        ),
      ),
    );
  }
}
