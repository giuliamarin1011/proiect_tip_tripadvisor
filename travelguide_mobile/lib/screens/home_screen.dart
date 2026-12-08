
import 'package:flutter/material.dart';

import '../models/oras.dart';
import '../services/api_service.dart';
import '../widgets/city_card.dart';
import 'city_details_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final ApiService api = ApiService();
  final TextEditingController searchController =
  TextEditingController();

  List<Oras> orase = [];
  bool loading = true;
  String? error;

  @override
  void initState() {
    super.initState();
    loadCities();
  }

  @override
  void dispose() {
    searchController.dispose();
    super.dispose();
  }

  Future<void> loadCities() async {
    setState(() {
      loading = true;
      error = null;
    });

    try {
      final result = await api.getOrase();

      if (!mounted) return;

      setState(() {
        orase = result;
        loading = false;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        error = 'Nu am putut încărca orașele.';
        loading = false;
      });
    }
  }

  List<Oras> get filteredCities {
    final query = searchController.text.toLowerCase().trim();

    if (query.isEmpty) return orase;

    return orase.where((oras) {
      return oras.nume.toLowerCase().contains(query) ||
          oras.judet.toLowerCase().contains(query) ||
          oras.tara.toLowerCase().contains(query);
    }).toList();
  }

  void openCity(Oras oras) {
    Navigator.push(
      context,
      MaterialPageRoute(
        builder: (_) => CityDetailsScreen(
          idOras: oras.id,
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final cities = filteredCities;

    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'TravelGuide',
          style: TextStyle(fontWeight: FontWeight.bold),
        ),
        actions: [
          IconButton(
            onPressed: loadCities,
            icon: const Icon(Icons.refresh),
            tooltip: 'Reîncarcă',
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: loadCities,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const SizedBox(height: 10),
            const Text(
              'Descoperă lumea',
              style: TextStyle(
                fontSize: 29,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 8),
            const Text(
              'Explorează orașe, descoperă atracții și '
                  'planifică următoarea ta călătorie.',
              style: TextStyle(
                fontSize: 15,
                color: Colors.black54,
              ),
            ),
            const SizedBox(height: 24),
            TextField(
              controller: searchController,
              onChanged: (_) => setState(() {}),
              decoration: InputDecoration(
                hintText: 'Caută o destinație...',
                prefixIcon: const Icon(Icons.search),
                suffixIcon: searchController.text.isNotEmpty
                    ? IconButton(
                  onPressed: () {
                    searchController.clear();
                    setState(() {});
                  },
                  icon: const Icon(Icons.close),
                )
                    : null,
                filled: true,
                fillColor: Colors.white,
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(16),
                  borderSide: BorderSide.none,
                ),
              ),
            ),
            const SizedBox(height: 28),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                const Text(
                  'Destinații populare',
                  style: TextStyle(
                    fontSize: 21,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                Text(
                  '${cities.length} orașe',
                  style: const TextStyle(color: Colors.black54),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (loading)
              const Center(
                child: Padding(
                  padding: EdgeInsets.all(30),
                  child: CircularProgressIndicator(),
                ),
              )
            else if (error != null)
              _ErrorMessage(
                message: error!,
                onRetry: loadCities,
              )
            else if (cities.isEmpty)
                const Padding(
                  padding: EdgeInsets.all(24),
                  child: Text(
                    'Nu am găsit nicio destinație.',
                    textAlign: TextAlign.center,
                  ),
                )
              else
                ...cities.map(
                      (oras) => CityCard(
                    oras: oras,
                    onTap: () => openCity(oras),
                  ),
                ),
          ],
        ),
      ),
    );
  }
}

class _ErrorMessage extends StatelessWidget {
  final String message;
  final VoidCallback onRetry;

  const _ErrorMessage({
    required this.message,
    required this.onRetry,
  });

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        const Icon(
          Icons.cloud_off,
          size: 45,
          color: Colors.grey,
        ),
        const SizedBox(height: 12),
        Text(message),
        const SizedBox(height: 12),
        ElevatedButton(
          onPressed: onRetry,
          child: const Text('Încearcă din nou'),
        ),
      ],
    );
  }
}
