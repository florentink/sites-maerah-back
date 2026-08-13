package bf.gov.mtdpce.service;

import bf.gov.mtdpce.dto.importexport.StatutInitialisationDTO;
import bf.gov.mtdpce.exception.BadRequestException;
import bf.gov.mtdpce.importexport.InitialisationAsyncRunner;
import bf.gov.mtdpce.interf.DonneesInitialesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class DonneesInitialesServiceImpl implements DonneesInitialesService {

    /** Ordre enfant -> parent ; preserve volontairement roles, users, themes et ministere. */
    private static final List<String> TABLES_A_PURGER = List.of(
            "article_images", "facebook_images", "agenda_images",
            "articles", "agenda",
            "medias", "albums",
            "documents", "projects",
            "events", "faqs", "e_services", "flash_infos", "job_offers", "statistiques",
            "contacts", "newsletter_subscriptions",
            "structure_rattache_domaines", "structure_rattaches", "structures",
            "missions", "ministre",
            "domaines", "typeS", "projet_categorie"
    );

    private final InitialisationAsyncRunner asyncRunner;
    private final JdbcTemplate jdbcTemplate;

    private final AtomicBoolean enCours = new AtomicBoolean(false);
    private final AtomicReference<String> type = new AtomicReference<>();
    private final AtomicInteger pourcentage = new AtomicInteger(0);
    private final CopyOnWriteArrayList<String> journal = new CopyOnWriteArrayList<>();
    private final AtomicBoolean termine = new AtomicBoolean(false);
    private final AtomicReference<String> erreur = new AtomicReference<>();

    @Override
    public StatutInitialisationDTO getStatut() {
        return StatutInitialisationDTO.builder()
                .enCours(enCours.get())
                .type(type.get())
                .pourcentage(pourcentage.get())
                .journal(List.copyOf(journal))
                .termine(termine.get())
                .erreur(erreur.get())
                .build();
    }

    @Override
    public synchronized void initialiser() {
        if (enCours.get()) {
            throw new BadRequestException("Une initialisation est deja en cours");
        }
        type.set("INITIALISATION");
        pourcentage.set(0);
        journal.clear();
        termine.set(false);
        erreur.set(null);
        enCours.set(true);

        asyncRunner.lancer(
                this::ajouterAuJournal,
                () -> {
                    pourcentage.set(100);
                    termine.set(true);
                    enCours.set(false);
                },
                (Exception e) -> {
                    log.error("Echec de l'initialisation des donnees de demo", e);
                    erreur.set(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
                    termine.set(true);
                    enCours.set(false);
                }
        );
    }

    private void ajouterAuJournal(String ligne) {
        journal.add(ligne);
        pourcentage.updateAndGet(p -> Math.min(95, p + 10));
    }

    @Override
    @Transactional
    public synchronized void nettoyer() {
        if (enCours.get()) {
            throw new BadRequestException("Une operation est deja en cours");
        }
        type.set("NETTOYAGE");
        pourcentage.set(0);
        journal.clear();
        termine.set(false);
        erreur.set(null);
        enCours.set(true);
        try {
            int nbTables = TABLES_A_PURGER.size();
            for (int i = 0; i < nbTables; i++) {
                String table = TABLES_A_PURGER.get(i);
                jdbcTemplate.update("DELETE FROM " + table);
                journal.add("Table " + table + " videe.");
                pourcentage.set((int) Math.round(100.0 * (i + 1) / nbTables));
            }
            journal.add("Nettoyage termine. Comptes, roles, theme et ministere preserves.");
            termine.set(true);
        } catch (Exception e) {
            log.error("Echec du nettoyage des donnees", e);
            erreur.set(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            termine.set(true);
            throw e;
        } finally {
            enCours.set(false);
        }
    }
}
