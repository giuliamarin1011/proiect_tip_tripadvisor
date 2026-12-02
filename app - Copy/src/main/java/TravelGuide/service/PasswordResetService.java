
package TravelGuide.service;

import TravelGuide.entity.PasswordResetToken;
import TravelGuide.entity.Utilizator;
import TravelGuide.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UtilizatorService utilizatorService;
    private final JavaMailSender mailSender;

    @Value("${app.url}")
    private String appUrl;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UtilizatorService utilizatorService,
            JavaMailSender mailSender) {

        this.tokenRepository = tokenRepository;
        this.utilizatorService = utilizatorService;
        this.mailSender = mailSender;
    }

    public void trimiteEmailResetare(String email) {

        Optional<Utilizator> utilizator =
                utilizatorService.getUtilizatorByEmail(email);

        if (utilizator.isEmpty()) {
            return;
        }

        tokenRepository.deleteByEmail(email);

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(email);
        resetToken.setToken(token);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(15));

        tokenRepository.save(resetToken);

        String link = appUrl + "/resetare-parola?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(email);
        message.setSubject("TravelGuide - Resetare parolă");
        message.setText(
                "Ai solicitat resetarea parolei pentru contul TravelGuide.\n\n" +
                        "Accesează linkul următor pentru a seta o parolă nouă:\n" +
                        link + "\n\n" +
                        "Linkul este valabil 15 minute.\n" +
                        "Dacă nu ai solicitat această operațiune, ignoră mesajul."
        );

        // Tratarea erorilor la trimiterea emailului
        try {
            mailSender.send(message);
            System.out.println("EMAIL TRIMIS CU SUCCES!");
        } catch (Exception e) {
            System.out.println("EROARE LA TRIMITEREA EMAILULUI:");
            e.printStackTrace();
            throw new RuntimeException(
                    "Nu s-a putut trimite emailul de resetare a parolei.", e
            );
        }
    }

    @Transactional
    public boolean reseteazaParola(String token, String parolaNoua) {

        Optional<PasswordResetToken> rezultat =
                tokenRepository.findByToken(token);

        if (rezultat.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = rezultat.get();

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(resetToken);
            return false;
        }

        Optional<Utilizator> utilizator =
                utilizatorService.getUtilizatorByEmail(resetToken.getEmail());

        if (utilizator.isEmpty()) {
            tokenRepository.delete(resetToken);
            return false;
        }

        utilizatorService.saveUtilizator(
                utilizator.get(),
                parolaNoua
        );

        tokenRepository.delete(resetToken);

        return true;
    }
}
