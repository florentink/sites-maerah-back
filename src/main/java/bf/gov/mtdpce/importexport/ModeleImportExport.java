package bf.gov.mtdpce.importexport;

import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Description declarative d'une entite importable et/ou exportable en Excel :
 * cle naturelle utilisee pour l'upsert, colonnes exposees, et fonctions d'acces
 * a la couche de persistance (volontairement decouplees des repositories JPA
 * pour que le registre reste independant du type d'entite).
 */
@Getter
@Builder
public class ModeleImportExport<T> {

    private final String code;

    private final String libelle;

    private final String module;

    private final Class<T> entityClass;

    private final Supplier<T> instancier;

    /** Cree ou met a jour l'entite en base et retourne l'instance persistee. */
    private final UnaryOperator<T> sauvegarder;

    /** Fournit l'ensemble des entites a exporter. */
    private final Supplier<List<T>> lister;

    /** Cle naturelle principale utilisee pour decider creation vs mise a jour. */
    private final Function<T, String> cleEntite;

    /** Cle naturelle secondaire (nullable), combinee a la principale si necessaire. */
    private final Function<T, String> cleEntiteSecondaire;

    /** Recherche une entite existante a partir de (cle principale, cle secondaire). */
    private final BiFunction<String, String, Optional<T>> rechercheParCle;

    /** Vrai si ce modele peut etre auto-cree lorsqu'il est reference par un autre modele. */
    @Builder.Default
    private final boolean creerReference = false;

    /** Hook optionnel execute juste avant la sauvegarde, avec la ligne brute (champ -> valeur texte). */
    private final BiConsumer<T, java.util.Map<String, String>> avantSauvegarde;

    /** Faux pour les modeles disponibles en export uniquement. */
    @Builder.Default
    private final boolean importable = true;

    @Singular
    private final List<ColonneDef<T>> colonnes;

    public Optional<ColonneDef<T>> getColonne(String code) {
        return colonnes.stream().filter(c -> c.getCode().equals(code)).findFirst();
    }
}
