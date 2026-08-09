package bf.gov.mtdpce.interf;

import bf.gov.mtdpce.dto.importexport.StatutInitialisationDTO;

public interface DonneesInitialesService {

    StatutInitialisationDTO getStatut();

    /** Declenche (en asynchrone) le rechargement du jeu de donnees de demo, idempotent. */
    void initialiser();

    /** Purge les donnees transactionnelles/metier, en preservant comptes, roles et referentiel de base. */
    void nettoyer();
}
