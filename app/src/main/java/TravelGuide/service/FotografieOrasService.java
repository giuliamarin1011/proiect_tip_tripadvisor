package TravelGuide.service;

import TravelGuide.entity.FotografieOras;
import TravelGuide.entity.Oras;
import TravelGuide.repository.FotografieOrasRepository;
import TravelGuide.repository.OrasRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class FotografieOrasService {

    private final FotografieOrasRepository fotografieRepository;
    private final OrasRepository orasRepository;
    private final StocareFotografiiOrasService stocareService;

    public FotografieOrasService(
            FotografieOrasRepository fotografieRepository,
            OrasRepository orasRepository,
            StocareFotografiiOrasService stocareService) {

        this.fotografieRepository = fotografieRepository;
        this.orasRepository = orasRepository;
        this.stocareService = stocareService;
    }

    public List<FotografieOras> getFotografiiOras(Integer idOras) {
        return fotografieRepository
                .findByOras_IdOrasOrderByDataAdaugariiDesc(idOras);
    }

    @Transactional
    public void adaugaFotografii(
            Integer idOras,
            MultipartFile[] fotografii) {

        if (fotografii == null || fotografii.length == 0) {
            throw new IllegalArgumentException(
                    "Selectează cel puțin o fotografie."
            );
        }

        Oras oras = orasRepository.findById(idOras)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Orașul nu a fost găsit."
                ));

        long dimensiuneTotala = 0;

        for (MultipartFile fotografie : fotografii) {
            if (fotografie != null && !fotografie.isEmpty()) {
                dimensiuneTotala += fotografie.getSize();
            }
        }

        if (dimensiuneTotala > 100L * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Dimensiunea totală a fotografiilor nu poate depăși 100 MB."
            );
        }

        List<String> fisiereSalvate = new ArrayList<>();

        try {
            for (MultipartFile fotografie : fotografii) {

                if (fotografie == null || fotografie.isEmpty()) {
                    continue;
                }

                StocareFotografiiOrasService.DateFisier date =
                        stocareService.salveaza(fotografie);

                fisiereSalvate.add(date.caleFisier());

                FotografieOras fotografieOras =
                        new FotografieOras();

                fotografieOras.setOras(oras);
                fotografieOras.setNumeFisier(date.numeFisier());
                fotografieOras.setCaleFisier(date.caleFisier());
                fotografieOras.setTipContinut(date.tipContinut());

                fotografieRepository.save(fotografieOras);
            }

            if (fisiereSalvate.isEmpty()) {
                throw new IllegalArgumentException(
                        "Nu ai selectat nicio fotografie validă."
                );
            }

        } catch (RuntimeException e) {

            for (String cale : fisiereSalvate) {
                try {
                    stocareService.sterge(cale);
                } catch (RuntimeException ignored) {
                    // Nu înlocuim eroarea inițială.
                }
            }

            throw e;
        }
    }

    public FotografieOras getFotografie(Integer idFotografie) {
        return fotografieRepository.findById(idFotografie)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fotografia nu a fost găsită."
                ));
    }

    public byte[] citesteFotografie(Integer idFotografie) {
        FotografieOras fotografie = getFotografie(idFotografie);
        return stocareService.citeste(fotografie.getCaleFisier());
    }

    public String getTipContinut(Integer idFotografie) {
        return getFotografie(idFotografie).getTipContinut();
    }

    @Transactional
    public void stergeFotografie(Integer idFotografie) {

        FotografieOras fotografie = getFotografie(idFotografie);

        stocareService.sterge(fotografie.getCaleFisier());

        fotografieRepository.delete(fotografie);
    }

    @Transactional
    public void stergeToateFotografiile(Integer idOras) {

        List<FotografieOras> fotografii =
                fotografieRepository.findByOras_IdOras(idOras);

        for (FotografieOras fotografie : fotografii) {
            stocareService.sterge(fotografie.getCaleFisier());
            fotografieRepository.delete(fotografie);
        }
    }
    @Transactional(readOnly = true)
    public Integer getIdOrasFotografie(Integer idFotografie) {

        FotografieOras fotografie = fotografieRepository
                .findById(idFotografie)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fotografia nu a fost găsită."
                ));

        return fotografie.getOras().getIdOras();
    }
}