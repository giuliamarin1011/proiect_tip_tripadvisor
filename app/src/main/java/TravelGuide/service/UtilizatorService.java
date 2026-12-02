
package TravelGuide.service;

import TravelGuide.entity.Utilizator;
import TravelGuide.repository.UtilizatorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtilizatorService {

    private final UtilizatorRepository utilizatorRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilizatorService(
            UtilizatorRepository utilizatorRepository,
            PasswordEncoder passwordEncoder) {

        this.utilizatorRepository = utilizatorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Afiseaza toti utilizatorii
    public List<Utilizator> getAllUtilizatori() {
        return utilizatorRepository.findAll();
    }

    // Cauta un utilizator dupa ID
    public Optional<Utilizator> getUtilizatorById(Integer id) {
        return utilizatorRepository.findById(id);
    }

    // Cauta un utilizator dupa email
    public Optional<Utilizator> getUtilizatorByEmail(String email) {
        return utilizatorRepository.findByEmail(email);
    }

    // Verifica daca emailul exista deja
    public boolean existsByEmail(String email) {
        return utilizatorRepository.existsByEmail(email);
    }

    // Salveaza utilizatorul si cripteaza parola cu BCrypt
    public Utilizator saveUtilizator(Utilizator utilizator, String parola) {

        if (parola != null && !parola.isBlank()) {
            String parolaHash = passwordEncoder.encode(parola);
            utilizator.setParolaHash(parolaHash);
        }

        return utilizatorRepository.save(utilizator);
    }

    // Inregistrarea unui utilizator nou
    public Utilizator inregistreazaUtilizator(
            String nume,
            String email,
            String parola) {

        if (utilizatorRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Adresa de email este deja utilizata."
            );
        }

        Utilizator utilizator = new Utilizator();

        utilizator.setNume(nume);
        utilizator.setEmail(email);
        utilizator.setRol("USER");

        return saveUtilizator(utilizator, parola);
    }

    // Verifica parola introdusa
    public boolean verificaParola(String parola, String parolaHash) {
        return passwordEncoder.matches(parola, parolaHash);
    }

    // Sterge un utilizator dupa ID
    public void deleteUtilizator(Integer id) {
        utilizatorRepository.deleteById(id);
    }
}
