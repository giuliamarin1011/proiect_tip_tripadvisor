
package TravelGuide.service;

import TravelGuide.entity.FotografieRecenzie;
import TravelGuide.entity.Recenzie;
import TravelGuide.repository.FotografieRecenzieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
public class FotografieRecenzieService {

    private final FotografieRecenzieRepository repository;
    private final StocareFotografiiService stocareService;

    public FotografieRecenzieService(
            FotografieRecenzieRepository repository,
            StocareFotografiiService stocareService) {
        this.repository = repository;
        this.stocareService = stocareService;
    }

    public List<FotografieRecenzie> getFotografiiRecenzie(Integer idRecenzie) {
        return repository.findByRecenzie_IdRecenzieOrderByDataIncarcariiAsc(
                idRecenzie
        );
    }

    public List<FotografieRecenzie> getFotografiiAtractie(Integer idAtractie) {
        return repository.findByRecenzie_Atractie_IdAtractieOrderByDataIncarcariiDesc(
                idAtractie
        );
    }

    @Transactional
    public void adaugaFotografie(
            Recenzie recenzie,
            StocareFotografiiService.FotografieStocata stocata) {

        FotografieRecenzie fotografie = new FotografieRecenzie();
        fotografie.setRecenzie(recenzie);
        fotografie.setNumeFisier(stocata.numeFisier());
        fotografie.setNumeOriginal(stocata.numeOriginal());
        fotografie.setTipMime(stocata.tipMime());
        fotografie.setDimensiune(stocata.dimensiune());

        repository.save(fotografie);
    }

    @Transactional
    public void stergeFotografie(Integer idFotografie) throws IOException {
        FotografieRecenzie fotografie = repository.findById(idFotografie)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fotografia nu există."
                ));

        stocareService.sterge(fotografie.getNumeFisier());
        repository.delete(fotografie);
    }

    @Transactional
    public void stergeToatePentruRecenzie(Integer idRecenzie) throws IOException {
        List<FotografieRecenzie> fotografii =
                getFotografiiRecenzie(idRecenzie);

        for (FotografieRecenzie fotografie : fotografii) {
            stocareService.sterge(fotografie.getNumeFisier());
        }

        repository.deleteAll(fotografii);
    }

    public FotografieRecenzie getFotografie(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fotografia nu există."
                ));
    }
}
