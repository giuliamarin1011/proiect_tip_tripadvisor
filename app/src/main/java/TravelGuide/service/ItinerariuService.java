
package TravelGuide.service;

import TravelGuide.entity.Atractie;
import TravelGuide.entity.Itinerariu;
import TravelGuide.entity.ItinerariuAtractie;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.AtractieRepository;
import TravelGuide.repository.ItinerariuAtractieRepository;
import TravelGuide.repository.ItinerariuRepository;
import TravelGuide.repository.UtilizatorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ItinerariuService {

    private final ItinerariuRepository itinerariuRepository;
    private final ItinerariuAtractieRepository itinerariuAtractieRepository;
    private final AtractieRepository atractieRepository;
    private final UtilizatorRepository utilizatorRepository;

    public ItinerariuService(
            ItinerariuRepository itinerariuRepository,
            ItinerariuAtractieRepository itinerariuAtractieRepository,
            AtractieRepository atractieRepository,
            UtilizatorRepository utilizatorRepository) {

        this.itinerariuRepository = itinerariuRepository;
        this.itinerariuAtractieRepository = itinerariuAtractieRepository;
        this.atractieRepository = atractieRepository;
        this.utilizatorRepository = utilizatorRepository;
    }

    // CREARE ITINERARIU

    @Transactional
    public Itinerariu creeazaItinerariu(
            String email,
            String nume,
            String descriere) {

        if (nume == null || nume.isBlank()) {
            throw new IllegalArgumentException(
                    "Numele itinerariului este obligatoriu.");
        }

        if (nume.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Numele nu poate depăși 150 de caractere.");
        }

        Utilizator utilizator = utilizatorRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilizatorul nu există."));

        Itinerariu itinerariu = new Itinerariu();

        itinerariu.setNume(nume.trim());
        itinerariu.setDescriere(
                descriere == null || descriere.isBlank()
                        ? null
                        : descriere.trim()
        );
        itinerariu.setUtilizator(utilizator);

        return itinerariuRepository.save(itinerariu);
    }

    // LISTA ITINERARIILOR UTILIZATORULUI

    @Transactional(readOnly = true)
    public List<Itinerariu> getItinerariiUtilizator(String email) {
        return itinerariuRepository
                .findByUtilizator_EmailOrderByDataCreariiDesc(email);
    }

    // DETALII ITINERARIU

    @Transactional(readOnly = true)
    public Itinerariu getItinerariu(
            Integer idItinerariu,
            String email,
            boolean administrator) {

        Itinerariu itinerariu = itinerariuRepository
                .findById(idItinerariu)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Itinerariul nu există."));

        verificaAcces(itinerariu, email, administrator);

        return itinerariu;
    }

    // ATRACȚIILE ITINERARIULUI

    @Transactional(readOnly = true)
    public List<ItinerariuAtractie> getAtractiiItinerariu(
            Integer idItinerariu,
            String email,
            boolean administrator) {

        Itinerariu itinerariu = getItinerariu(
                idItinerariu, email, administrator);

        return itinerariuAtractieRepository
                .findByItinerariu_IdItinerariuOrderByPozitieAsc(
                        itinerariu.getIdItinerariu());
    }

    // ADAUGARE ATRACȚIE

    @Transactional
    public void adaugaAtractie(
            Integer idItinerariu,
            Integer idAtractie,
            String email) {

        Itinerariu itinerariu = getItinerariu(
                idItinerariu, email, false);

        Atractie atractie = atractieRepository.findById(idAtractie)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Atracția nu există."));

        List<ItinerariuAtractie> existente =
                itinerariuAtractieRepository
                        .findByItinerariu_IdItinerariuOrderByPozitieAsc(
                                idItinerariu);

        boolean existaDeja = existente.stream()
                .anyMatch(ia ->
                        ia.getAtractie().getIdAtractie()
                                .equals(idAtractie));

        if (existaDeja) {
            throw new IllegalArgumentException(
                    "Această atracție există deja în itinerariu.");
        }

        ItinerariuAtractie element = new ItinerariuAtractie();

        element.setItinerariu(itinerariu);
        element.setAtractie(atractie);
        element.setPozitie(existente.size() + 1);

        itinerariuAtractieRepository.save(element);
    }

    // ELIMINARE ATRACȚIE

    @Transactional
    public void eliminaAtractie(
            Integer idItinerariu,
            Integer idAtractie,
            String email) {

        getItinerariu(idItinerariu, email, false);

        ItinerariuAtractie element =
                itinerariuAtractieRepository
                        .findByItinerariu_IdItinerariuAndAtractie_IdAtractie(
                                idItinerariu, idAtractie)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Atracția nu există în itinerariu."));

        itinerariuAtractieRepository.delete(element);
        itinerariuAtractieRepository.flush();

        reindexeazaAtractii(idItinerariu);
    }

    // REORDONARE ATRACȚII

    @Transactional
    public void reordoneazaAtractii(
            Integer idItinerariu,
            List<Integer> idAtractii,
            String email) {

        getItinerariu(idItinerariu, email, false);

        if (idAtractii == null || idAtractii.isEmpty()) {
            throw new IllegalArgumentException(
                    "Lista atracțiilor nu poate fi goală.");
        }

        List<ItinerariuAtractie> existente =
                itinerariuAtractieRepository
                        .findByItinerariu_IdItinerariuOrderByPozitieAsc(
                                idItinerariu);

        if (existente.size() != idAtractii.size()) {
            throw new IllegalArgumentException(
                    "Lista trebuie să conțină toate atracțiile din itinerariu.");
        }

        Set<Integer> idExistente = new HashSet<>();

        for (ItinerariuAtractie element : existente) {
            idExistente.add(
                    element.getAtractie().getIdAtractie());
        }

        Set<Integer> idNoi = new HashSet<>(idAtractii);

        if (idNoi.size() != idAtractii.size()
                || !idExistente.equals(idNoi)) {
            throw new IllegalArgumentException(
                    "Ordinea conține atracții invalide sau duplicate.");
        }

        // Mutăm temporar pozițiile la valori pozitive
        // mai mari decât toate pozițiile existente.

        int offset = existente.stream()
                .mapToInt(ItinerariuAtractie::getPozitie)
                .max()
                .orElse(0) + existente.size() + 1;

        for (int i = 0; i < existente.size(); i++) {
            existente.get(i).setPozitie(offset + i + 1);
        }

        itinerariuAtractieRepository.saveAllAndFlush(existente);

        List<ItinerariuAtractie> reordonate = new ArrayList<>();

        for (int i = 0; i < idAtractii.size(); i++) {
            Integer idAtractie = idAtractii.get(i);

            ItinerariuAtractie element = existente.stream()
                    .filter(ia ->
                            ia.getAtractie().getIdAtractie()
                                    .equals(idAtractie))
                    .findFirst()
                    .orElseThrow();

            element.setPozitie(i + 1);
            reordonate.add(element);
        }

        itinerariuAtractieRepository.saveAllAndFlush(reordonate);
    }

    // REINDEXARE DUPĂ ELIMINARE

    private void reindexeazaAtractii(Integer idItinerariu) {

        List<ItinerariuAtractie> elemente =
                itinerariuAtractieRepository
                        .findByItinerariu_IdItinerariuOrderByPozitieAsc(
                                idItinerariu);

        if (elemente.isEmpty()) {
            return;
        }

        int offset = elemente.stream()
                .mapToInt(ItinerariuAtractie::getPozitie)
                .max()
                .orElse(0) + elemente.size() + 1;

        for (int i = 0; i < elemente.size(); i++) {
            elemente.get(i).setPozitie(offset + i + 1);
        }

        itinerariuAtractieRepository.saveAllAndFlush(elemente);

        for (int i = 0; i < elemente.size(); i++) {
            elemente.get(i).setPozitie(i + 1);
        }

        itinerariuAtractieRepository.saveAllAndFlush(elemente);
    }

    // ȘTERGERE ITINERARIU

    @Transactional
    public void stergeItinerariu(
            Integer idItinerariu,
            String email) {

        Itinerariu itinerariu = getItinerariu(
                idItinerariu, email, false);

        itinerariuRepository.delete(itinerariu);
    }

    // VERIFICARE DREPTURI DE ACCES

    private void verificaAcces(
            Itinerariu itinerariu,
            String email,
            boolean administrator) {

        if (!administrator
                && !itinerariu.getUtilizator()
                .getEmail().equals(email)) {

            throw new SecurityException(
                    "Nu ai dreptul să accesezi acest itinerariu.");
        }
    }
}
