package bf.gov.mtdpce.importexport;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Definition d'une colonne Excel pour un modele d'import/export : nom d'affichage,
 * type, accesseurs fonctionnels sur l'entite, et alias reconnus a la detection
 * automatique d'en-tete.
 */
@Getter
@Builder
public class ColonneDef<T> {

    /** Identifiant stable de la colonne (utilise comme cle de mapping cote front). */
    private final String code;

    private final String libelle;

    @Builder.Default
    private final ColonneType type = ColonneType.TEXTE;

    @Builder.Default
    private final boolean obligatoire = false;

    /** En-tetes alternatifs reconnus lors de la detection automatique (insensible casse/accents). */
    @Builder.Default
    private final List<String> alias = List.of();

    private final Function<T, Object> getter;

    private final BiConsumer<T, Object> setter;

    /** Classe de l'enum cible, uniquement si {@code type == ENUMERE}. */
    private final Class<? extends Enum> classeEnum;

    /** Code du modele reference, uniquement si {@code type == REFERENCE}. */
    private final String modeleReference;

    /** Vrai si la colonne contient plusieurs references separees par "|||". */
    @Builder.Default
    private final boolean multiple = false;
}
