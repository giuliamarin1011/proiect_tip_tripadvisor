
package TravelGuide.dto.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Numele este obligatoriu")
        @Size(max = 100)
        String nume,

        @NotBlank(message = "Emailul este obligatoriu")
        @Email(message = "Adresa de email nu este validă")
        String email,

        @NotBlank(message = "Parola este obligatorie")
        @Size(min = 8, message = "Parola trebuie să aibă minimum 8 caractere")
        String parola

) {
}
