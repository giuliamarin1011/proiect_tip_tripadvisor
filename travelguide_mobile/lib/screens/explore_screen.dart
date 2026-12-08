
import 'package:flutter/material.dart';

import '../models/oras.dart';
import '../models/atractie.dart';
import '../services/api_service.dart';
import '../widgets/city_card.dart';
import '../widgets/attraction_card.dart';
import 'city_details_screen.dart';
import 'attraction_details_screen.dart';

class ExploreScreen extends StatefulWidget {
  const ExploreScreen({super.key});

  @override
  State<ExploreScreen> createState() => _ExploreScreenState();
}

class _ExploreScreenState extends State<ExploreScreen> {
  final ApiService api = ApiService();
  final TextEditingController searchController =
  TextEditingController();

  List<Oras> orase = [];
  List<Atractie> atractii = [];

  bool loading = true;
  String? error;
  bool showCities = true;

  @override
  void initState() {
    super.initState();
    loadData();
  }

  @override
  void dispose() {
    searchController.dispose();
    super.dispose();
  }

  Future<void> loadData() async {
    setState(() {
      loading = true;
      error = null;
    });

    try {
      final results = await Future.wait([
        api.getOrase(),
        api.getAtractii(),
      ]);

      if (!mounted) return;

      setState(() {
        orase = results[0] as List<Oras>;
        atractii = results[1] as List<Atractie>;
        loading = false;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        error = 'Nu am putut încărca datele.';
        loading = false;
      });
    }
  }

  Future<void> searchAttractions(String query) async {
    try {
      final result = await api.getAtractii(
        cautare: query,
      );

      if (!mounted) return;

      setState(() {
        atractii = result;
      });
    } catch (e) {
      if (!mounted) return;

      setState(() {
        error = 'Căutarea atracțiilor a eșuat.';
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
    final cities = filteredCities;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Explorează'),
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
            child: TextField(
              controller: searchController,
              onChanged: (value) {
                if (!showCities) {
                  searchAttractions(value);
                }
                setState(() {});
              },
              decoration: InputDecoration(
                hintText: showCities
                    ? 'Caută orașe...'
                    : 'Caută atracții...',
                prefixIcon: const Icon(Icons.search),
                suffixIcon: IconButton(
                  onPressed: () {
                    searchController.clear();
                    loadData();
                  },
                  icon: const Icon(Icons.close),
                ),
                filled: true,
                fillColor: Colors.white,
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(16),
                  borderSide: BorderSide.none,
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(12),
            child: SegmentedButton<bool>(
              segments: const [
                ButtonSegment(
                  value: true,
                  label: Text('Orașe'),
                  icon: Icon(Icons.location_city),
                ),
                ButtonSegment(
                  value: false,
                  label: Text('Atracții'),
                  icon: Icon(Icons.museum_outlined),
                ),
              ],
              selected: {showCities},
              onSelectionChanged: (selection) {
                setState(() {
                  showCities = selection.first;
                  searchController.clear();
                  error = null;
                });

                if (!showCities) {
                  searchAttractions('');
                } else {
                  loadData();
                }
              },
            ),
          ),
          Expanded(
            child: loading
                ? const Center(
              child: CircularProgressIndicator(),
            )
                : error != null
                ? Center(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(error!),
                  const SizedBox(height: 12),
                  ElevatedButton(
                    onPressed: loadData,
                    child: const Text('Reîncearcă'),
                  ),
                ],
              ),
            )
                : RefreshIndicator(
              onRefresh: loadData,
              child: ListView(
                padding: const EdgeInsets.all(16),
                children: [
                  if (showCities)
                    if (cities.isEmpty)
                      const Text('Nu există rezultate.')
                    else
                      ...cities.map(
                            (oras) => CityCard(
                          oras: oras,
                          onTap: () => openCity(oras),
                        ),
                      )
                  else
                    if (atractii.isEmpty)
                      const Text('Nu există rezultate.')
                    else
                      ...atractii.map(
                            (atractie) => AttractionCard(
                          atractie: atractie,
                          onTap: () =>
                              openAttraction(atractie),
                        ),
                      ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}
