package mg.elahatra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SignalementForm {

    @NotBlank(message = "Indiquez un prénom ou un identifiant.")
    @Size(max = 50, message = "50 caractères maximum.")
    @Pattern(regexp = "^[\\p{L}0-9][\\p{L}0-9 .'’-]*$",
            message = "Utilisez uniquement des lettres, des chiffres, des espaces, des points, des apostrophes ou des tirets.")
    private String identifiant;

    private boolean besoinAssistance;

    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }
    public boolean isBesoinAssistance() { return besoinAssistance; }
    public void setBesoinAssistance(boolean besoinAssistance) { this.besoinAssistance = besoinAssistance; }
}
