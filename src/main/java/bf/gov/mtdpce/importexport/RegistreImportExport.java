package bf.gov.mtdpce.importexport;

import bf.gov.mtdpce.entity.Agenda;
import bf.gov.mtdpce.entity.AgendaStatus;
import bf.gov.mtdpce.entity.Album;
import bf.gov.mtdpce.entity.Article;
import bf.gov.mtdpce.entity.ArticleCategory;
import bf.gov.mtdpce.entity.ArticleStatus;
import bf.gov.mtdpce.entity.Contact;
import bf.gov.mtdpce.entity.Document;
import bf.gov.mtdpce.entity.DocumentCategory;
import bf.gov.mtdpce.entity.Domaine;
import bf.gov.mtdpce.entity.EService;
import bf.gov.mtdpce.entity.Event;
import bf.gov.mtdpce.entity.EventStatus;
import bf.gov.mtdpce.entity.FAQ;
import bf.gov.mtdpce.entity.FlashInfo;
import bf.gov.mtdpce.entity.FlashInfoPriority;
import bf.gov.mtdpce.entity.JobOffer;
import bf.gov.mtdpce.entity.JobOfferStatus;
import bf.gov.mtdpce.entity.Media;
import bf.gov.mtdpce.entity.MediaKind;
import bf.gov.mtdpce.entity.Ministere;
import bf.gov.mtdpce.entity.Ministre;
import bf.gov.mtdpce.entity.Mission;
import bf.gov.mtdpce.entity.NewsletterSubscription;
import bf.gov.mtdpce.entity.Project;
import bf.gov.mtdpce.entity.ProjectStatus;
import bf.gov.mtdpce.entity.ProjetCategorie;
import bf.gov.mtdpce.entity.Services;
import bf.gov.mtdpce.entity.StatistiquePublic;
import bf.gov.mtdpce.entity.Structure;
import bf.gov.mtdpce.entity.StructureRattache;
import bf.gov.mtdpce.entity.StructureType;
import bf.gov.mtdpce.entity.Theme;
import bf.gov.mtdpce.entity.Type;
import bf.gov.mtdpce.entity.TypeMinistre;
import bf.gov.mtdpce.entity.User;
import bf.gov.mtdpce.repository.AgendaRepository;
import bf.gov.mtdpce.repository.AlbumRepository;
import bf.gov.mtdpce.repository.ArticleRepository;
import bf.gov.mtdpce.repository.ContactRepository;
import bf.gov.mtdpce.repository.DocumentRepository;
import bf.gov.mtdpce.repository.DomaineRepository;
import bf.gov.mtdpce.repository.EServiceRepository;
import bf.gov.mtdpce.repository.EventRepository;
import bf.gov.mtdpce.repository.FAQRepository;
import bf.gov.mtdpce.repository.FlashInfoRepository;
import bf.gov.mtdpce.repository.JobOfferRepository;
import bf.gov.mtdpce.repository.MediaRepository;
import bf.gov.mtdpce.repository.MinistereRepository;
import bf.gov.mtdpce.repository.MinistreRepository;
import bf.gov.mtdpce.repository.MissionRepository;
import bf.gov.mtdpce.repository.NewsletterSubscriptionRepository;
import bf.gov.mtdpce.repository.ProjectRepository;
import bf.gov.mtdpce.repository.ProjetCategorieRepository;
import bf.gov.mtdpce.repository.ServicesRepository;
import bf.gov.mtdpce.repository.StatistiquePublicRepository;
import bf.gov.mtdpce.repository.StructureRattacheRepository;
import bf.gov.mtdpce.repository.StructureRepository;
import bf.gov.mtdpce.repository.ThemeRepository;
import bf.gov.mtdpce.repository.TypeRepository;
import bf.gov.mtdpce.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Registre declaratif des modeles Excel importables/exportables de l'application.
 * L'ordre d'enregistrement fait foi pour l'ordre d'import (les referentiels doivent
 * etre enregistres avant les entites qui les referencent).
 *
 * NB : pour les modeles marques {@code creerReference=true}, l'auto-creation d'une
 * reference manquante utilise le setter de la PREMIERE colonne declaree comme cle
 * naturelle (cf. ImportExportServiceImpl#resoudreReference) — ces modeles doivent
 * donc toujours declarer leur champ de cle naturelle en premiere colonne.
 *
 * NB2 : pour une colonne REFERENCE avec {@code multiple=true}, le getter doit
 * retourner directement la chaine d'affichage (cles jointes par " ||| ") et le
 * setter doit accepter un {@code java.util.Set} d'entites deja resolues.
 */
@Component
@RequiredArgsConstructor
public class RegistreImportExport {

    private final DomaineRepository domaineRepository;
    private final TypeRepository typeRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final MinistereRepository ministereRepository;
    private final MinistreRepository ministreRepository;
    private final MissionRepository missionRepository;
    private final ProjetCategorieRepository projetCategorieRepository;
    private final StructureRepository structureRepository;
    private final StructureRattacheRepository structureRattacheRepository;
    private final ProjectRepository projectRepository;
    private final AgendaRepository agendaRepository;
    private final EventRepository eventRepository;
    private final FAQRepository faqRepository;
    private final EServiceRepository eServiceRepository;
    private final FlashInfoRepository flashInfoRepository;
    private final ServicesRepository servicesRepository;
    private final JobOfferRepository jobOfferRepository;
    private final StatistiquePublicRepository statistiquePublicRepository;
    private final AlbumRepository albumRepository;
    private final DocumentRepository documentRepository;
    private final MediaRepository mediaRepository;
    private final ThemeRepository themeRepository;
    private final ContactRepository contactRepository;
    private final NewsletterSubscriptionRepository newsletterSubscriptionRepository;

    private final Map<String, ModeleImportExport<?>> modeles = new LinkedHashMap<>();

    @PostConstruct
    void init() {
        // Referentiels (doivent exister avant les entites qui les referencent)
        enregistrerMinistere();
        enregistrerDomaine();
        enregistrerTypeDocument();
        enregistrerProjetCategorie();
        enregistrerUtilisateur();

        // Structures et gouvernance
        enregistrerMinistre();
        enregistrerMission();
        enregistrerStructure();
        enregistrerStructureRattachee();

        // Contenu editorial
        enregistrerArticle();
        enregistrerProjet();
        enregistrerAgenda();
        enregistrerEvenement();
        enregistrerFaq();
        enregistrerEService();
        enregistrerFlashInfo();
        enregistrerServicePublic();
        enregistrerJobOffer();
        enregistrerStatistiquePublique();
        enregistrerAlbum();

        // Export seul
        enregistrerDocument();
        enregistrerMedia();
        enregistrerTheme();
        enregistrerContact();
        enregistrerNewsletter();
    }

    private void enregistrer(ModeleImportExport<?> modele) {
        modeles.put(modele.getCode(), modele);
    }

    public List<ModeleImportExport<?>> getModeles() {
        return List.copyOf(modeles.values());
    }

    public Optional<ModeleImportExport<?>> getModele(String code) {
        return Optional.ofNullable(modeles.get(code));
    }

    // ---------------------------------------------------------------------
    // Referentiels
    // ---------------------------------------------------------------------

    private void enregistrerMinistere() {
        enregistrer(ModeleImportExport.<Ministere>builder()
                .code("MINISTERE")
                .libelle("Ministeres")
                .module("Structures")
                .entityClass(Ministere.class)
                .instancier(Ministere::new)
                .sauvegarder(ministereRepository::save)
                .lister(ministereRepository::findAll)
                .cleEntite(Ministere::getAcronyme)
                .rechercheParCle((cle, cleSecondaire) -> ministereRepository.findByAcronyme(cle))
                .creerReference(false)
                .colonne(texte("acronyme", "Acronyme", true, List.of("acronyme"), Ministere::getAcronyme, (m, v) -> m.setAcronyme((String) v)))
                .colonne(texte("nomGeneral", "Nom general", true, List.of("nom general"), Ministere::getNomGeneral, (m, v) -> m.setNomGeneral((String) v)))
                .colonne(texte("nomReel", "Nom reel", true, List.of("nom reel"), Ministere::getNomReel, (m, v) -> m.setNomReel((String) v)))
                .colonne(texte("missionGeneral", "Mission generale", true, List.of("mission generale"), Ministere::getMissionGeneral, (m, v) -> m.setMissionGeneral((String) v)))
                .colonne(texte("presentationSynthetique", "Presentation synthetique", true, List.of("presentation synthetique"), Ministere::getPresentationSynthetique, (m, v) -> m.setPresentationSynthetique((String) v)))
                .colonne(texte("presentationGlobale", "Presentation globale", true, List.of("presentation globale"), Ministere::getPresentationGlobale, (m, v) -> m.setPresentationGlobale((String) v)))
                .build());
    }

    private void enregistrerDomaine() {
        enregistrer(ModeleImportExport.<Domaine>builder()
                .code("DOMAINE")
                .libelle("Domaines")
                .module("Structures")
                .entityClass(Domaine.class)
                .instancier(Domaine::new)
                .sauvegarder(domaineRepository::save)
                .lister(domaineRepository::findAll)
                .cleEntite(Domaine::getNom)
                .rechercheParCle((cle, cleSecondaire) -> domaineRepository.findByNom(cle))
                .creerReference(true)
                .colonne(texte("nom", "Nom", true, List.of("nom", "domaine"), Domaine::getNom, (d, v) -> d.setNom((String) v)))
                .build());
    }

    private void enregistrerTypeDocument() {
        enregistrer(ModeleImportExport.<Type>builder()
                .code("TYPE_DOCUMENT")
                .libelle("Types de document")
                .module("Documents")
                .entityClass(Type.class)
                .instancier(Type::new)
                .sauvegarder(typeRepository::save)
                .lister(typeRepository::findAll)
                .cleEntite(Type::getName)
                .rechercheParCle((cle, cleSecondaire) -> typeRepository.findByName(cle))
                .creerReference(true)
                .colonne(texte("name", "Nom", true, List.of("nom", "name", "type"), Type::getName, (t, v) -> t.setName((String) v)))
                .colonne(texte("description", "Description", false, List.of("description"), Type::getDescription, (t, v) -> t.setDescription((String) v)))
                .build());
    }

    private void enregistrerProjetCategorie() {
        enregistrer(ModeleImportExport.<ProjetCategorie>builder()
                .code("PROJET_CATEGORIE")
                .libelle("Categories de projet")
                .module("Projets")
                .entityClass(ProjetCategorie.class)
                .instancier(ProjetCategorie::new)
                .sauvegarder(projetCategorieRepository::save)
                .lister(projetCategorieRepository::findAll)
                .cleEntite(ProjetCategorie::getName)
                .rechercheParCle((cle, cleSecondaire) -> projetCategorieRepository.findByName(cle))
                .creerReference(true)
                .colonne(texte("name", "Nom", true, List.of("nom", "name", "categorie"), ProjetCategorie::getName, (p, v) -> p.setName((String) v)))
                .colonne(texte("description", "Description", false, List.of("description"), ProjetCategorie::getDescription, (p, v) -> p.setDescription((String) v)))
                .build());
    }

    /** Reference uniquement (comptes utilisateurs) : jamais importable, mot de passe exclu des colonnes. */
    private void enregistrerUtilisateur() {
        enregistrer(ModeleImportExport.<User>builder()
                .code("UTILISATEUR")
                .libelle("Utilisateurs")
                .module("Administration")
                .entityClass(User.class)
                .lister(userRepository::findAll)
                .cleEntite(User::getUsername)
                .rechercheParCle((cle, cleSecondaire) -> userRepository.findByUsername(cle))
                .creerReference(false)
                .importable(false)
                .colonne(texte("username", "Identifiant", true, List.of("identifiant", "username"), User::getUsername, null))
                .colonne(texte("email", "Email", true, List.of("email"), User::getEmail, null))
                .colonne(texte("firstName", "Prenom", false, List.of("prenom"), User::getFirstName, null))
                .colonne(texte("lastName", "Nom", false, List.of("nom"), User::getLastName, null))
                .colonne(texte("phone", "Telephone", false, List.of("telephone"), User::getPhone, null))
                .colonne(texte("position", "Fonction", false, List.of("fonction", "poste"), User::getPosition, null))
                .colonne(texte("department", "Departement", false, List.of("departement"), User::getDepartment, null))
                .colonne(booleen("enabled", "Actif", User::getEnabled, null))
                .colonne(texte("roles", "Roles", false, List.of("roles"),
                        u -> u.getRoles() == null ? "" : u.getRoles().stream()
                                .map(r -> r.getName().name())
                                .sorted()
                                .collect(Collectors.joining(", ")),
                        null))
                .colonne(dateHeure("createdAt", "Cree le", User::getCreatedAt, null))
                .colonne(dateHeure("lastLogin", "Derniere connexion", User::getLastLogin, null))
                .build());
    }

    // ---------------------------------------------------------------------
    // Structures et gouvernance
    // ---------------------------------------------------------------------

    private void enregistrerMinistre() {
        enregistrer(ModeleImportExport.<Ministre>builder()
                .code("MINISTRE")
                .libelle("Ministres")
                .module("Ministere")
                .entityClass(Ministre.class)
                .instancier(Ministre::new)
                .sauvegarder(ministreRepository::save)
                .lister(ministreRepository::findAll)
                .cleEntite(m -> m.getNom() + "|" + m.getPrenom())
                .cleEntiteSecondaire(m -> m.getType() != null ? m.getType().name() : TypeMinistre.MINISTRE.name())
                .rechercheParCle((cle, cleSecondaire) -> {
                    String[] parties = cle.split("\\|", 2);
                    if (parties.length < 2) {
                        return Optional.empty();
                    }
                    TypeMinistre type = cleSecondaire != null && !cleSecondaire.isBlank()
                            ? TypeMinistre.valueOf(cleSecondaire) : TypeMinistre.MINISTRE;
                    return ministreRepository.findByNomAndPrenomAndType(parties[0], parties[1], type);
                })
                .creerReference(false)
                .colonne(texte("nom", "Nom", true, List.of("nom"), Ministre::getNom, (m, v) -> m.setNom((String) v)))
                .colonne(texte("prenom", "Prenom", true, List.of("prenom"), Ministre::getPrenom, (m, v) -> m.setPrenom((String) v)))
                .colonne(texte("profession", "Profession", true, List.of("profession"), Ministre::getProfession, (m, v) -> m.setProfession((String) v)))
                .colonne(texte("biographie", "Biographie", true, List.of("biographie"), Ministre::getBiographie, (m, v) -> m.setBiographie((String) v)))
                .colonne(texte("content", "Contenu", false, List.of("contenu"), Ministre::getContent, (m, v) -> m.setContent((String) v)))
                .colonne(booleen("isActif", "Actif", Ministre::getIsActif, (m, v) -> m.setIsActif((Boolean) v)))
                .colonne(enumere("type", "Type", TypeMinistre.class, List.of("type"), Ministre::getType, (m, v) -> m.setType((TypeMinistre) v)))
                .colonne(date("dateDebut", "Date de debut", Ministre::getDateDebut, (m, v) -> m.setDateDebut((java.time.LocalDate) v)))
                .colonne(date("dateFin", "Date de fin", Ministre::getDateFin, (m, v) -> m.setDateFin((java.time.LocalDate) v)))
                .colonne(reference("ministere", "Ministere (acronyme)", "MINISTERE", true, List.of("ministere"),
                        m -> m.getMinistere() != null ? m.getMinistere().getAcronyme() : null,
                        (m, v) -> m.setMinistere((Ministere) v)))
                .build());
    }

    private void enregistrerMission() {
        enregistrer(ModeleImportExport.<Mission>builder()
                .code("MISSION")
                .libelle("Missions")
                .module("Ministere")
                .entityClass(Mission.class)
                .instancier(Mission::new)
                .sauvegarder(missionRepository::save)
                .lister(missionRepository::findAll)
                .cleEntite(Mission::getCategorie)
                .cleEntiteSecondaire(m -> m.getMinistere() != null ? m.getMinistere().getAcronyme() : null)
                .rechercheParCle((cle, cleSecondaire) -> missionRepository.findByCategorieAndMinistereAcronyme(cle, cleSecondaire))
                .creerReference(false)
                .colonne(texte("categorie", "Categorie", true, List.of("categorie"), Mission::getCategorie, (m, v) -> m.setCategorie((String) v)))
                .colonne(texte("description", "Description", true, List.of("description"), Mission::getDescription, (m, v) -> m.setDescription((String) v)))
                .colonne(reference("ministere", "Ministere (acronyme)", "MINISTERE", true, List.of("ministere"),
                        m -> m.getMinistere() != null ? m.getMinistere().getAcronyme() : null,
                        (m, v) -> m.setMinistere((Ministere) v)))
                .build());
    }

    private void enregistrerStructure() {
        enregistrer(ModeleImportExport.<Structure>builder()
                .code("STRUCTURE")
                .libelle("Structures")
                .module("Structures")
                .entityClass(Structure.class)
                .instancier(Structure::new)
                .sauvegarder(structureRepository::save)
                .lister(structureRepository::findAll)
                .cleEntite(Structure::getAcronym)
                .cleEntiteSecondaire(s -> s.getMinistere() != null ? s.getMinistere().getAcronyme() : null)
                .rechercheParCle((cle, cleSecondaire) -> structureRepository.findByAcronymAndMinistereAcronyme(cle, cleSecondaire))
                .creerReference(false)
                .colonne(texte("acronym", "Acronyme", true, List.of("acronyme"), Structure::getAcronym, (s, v) -> s.setAcronym((String) v)))
                .colonne(texte("title", "Titre", true, List.of("titre"), Structure::getTitle, (s, v) -> s.setTitle((String) v)))
                .colonne(texte("name", "Nom", true, List.of("nom"), Structure::getName, (s, v) -> s.setName((String) v)))
                .colonne(texte("phone", "Telephone", false, List.of("telephone"), Structure::getPhone, (s, v) -> s.setPhone((String) v)))
                .colonne(texte("email", "Email", false, List.of("email"), Structure::getEmail, (s, v) -> s.setEmail((String) v)))
                .colonne(texte("niveau", "Niveau", false, List.of("niveau"), Structure::getNiveau, (s, v) -> s.setNiveau((String) v)))
                .colonne(enumere("structureType", "Type de structure", StructureType.class, List.of("type de structure"), Structure::getStructureType, (s, v) -> s.setStructureType((StructureType) v)))
                .colonne(reference("ministere", "Ministere (acronyme)", "MINISTERE", true, List.of("ministere"),
                        s -> s.getMinistere() != null ? s.getMinistere().getAcronyme() : null,
                        (s, v) -> s.setMinistere((Ministere) v)))
                .build());
    }

    @SuppressWarnings("unchecked")
    private void enregistrerStructureRattachee() {
        enregistrer(ModeleImportExport.<StructureRattache>builder()
                .code("STRUCTURE_RATTACHEE")
                .libelle("Structures rattachees")
                .module("Structures")
                .entityClass(StructureRattache.class)
                .instancier(StructureRattache::new)
                .sauvegarder(structureRattacheRepository::save)
                .lister(structureRattacheRepository::findAll)
                .cleEntite(sr -> (sr.getAcronym() != null && !sr.getAcronym().isBlank()) ? sr.getAcronym() : sr.getName())
                .rechercheParCle((cle, cleSecondaire) -> {
                    Optional<StructureRattache> parAcronyme = structureRattacheRepository.findByAcronym(cle);
                    return parAcronyme.isPresent() ? parAcronyme : structureRattacheRepository.findByName(cle);
                })
                .creerReference(false)
                .colonne(texte("name", "Nom", true, List.of("nom"), StructureRattache::getName, (sr, v) -> sr.setName((String) v)))
                .colonne(texte("acronym", "Acronyme", false, List.of("acronyme"), StructureRattache::getAcronym, (sr, v) -> sr.setAcronym((String) v)))
                .colonne(texte("type", "Type", false, List.of("type"), StructureRattache::getType, (sr, v) -> sr.setType((String) v)))
                .colonne(texte("description", "Description", true, List.of("description"), StructureRattache::getDescription, (sr, v) -> sr.setDescription((String) v)))
                .colonne(texte("address", "Adresse", false, List.of("adresse"), StructureRattache::getAddress, (sr, v) -> sr.setAddress((String) v)))
                .colonne(texte("phone", "Telephone", false, List.of("telephone"), StructureRattache::getPhone, (sr, v) -> sr.setPhone((String) v)))
                .colonne(texte("email", "Email", false, List.of("email"), StructureRattache::getEmail, (sr, v) -> sr.setEmail((String) v)))
                .colonne(texte("website", "Site web", false, List.of("site web"), StructureRattache::getWebsite, (sr, v) -> sr.setWebsite((String) v)))
                .colonne(reference("ministere", "Ministere (acronyme)", "MINISTERE", true, List.of("ministere"),
                        sr -> sr.getMinistere() != null ? sr.getMinistere().getAcronyme() : null,
                        (sr, v) -> sr.setMinistere((Ministere) v)))
                .colonne(ColonneDef.<StructureRattache>builder()
                        .code("domaines")
                        .libelle("Domaines (separes par |||)")
                        .type(ColonneType.REFERENCE)
                        .modeleReference("DOMAINE")
                        .multiple(true)
                        .alias(List.of("domaines"))
                        .getter(sr -> sr.getDomaines() == null ? "" : sr.getDomaines().stream()
                                .map(Domaine::getNom)
                                .collect(Collectors.joining(" ||| ")))
                        .setter((sr, v) -> sr.setDomaines((Set<Domaine>) v))
                        .build())
                .build());
    }

    // ---------------------------------------------------------------------
    // Contenu editorial
    // ---------------------------------------------------------------------

    private void enregistrerArticle() {
        enregistrer(ModeleImportExport.<Article>builder()
                .code("ARTICLE")
                .libelle("Articles")
                .module("Contenu")
                .entityClass(Article.class)
                .instancier(Article::new)
                .sauvegarder(articleRepository::save)
                .lister(articleRepository::findAll)
                .cleEntite(Article::getTitle)
                .rechercheParCle((cle, cleSecondaire) -> articleRepository.findByTitle(cle))
                .creerReference(false)
                .colonne(texte("title", "Titre", true, List.of("titre", "title"), Article::getTitle, (a, v) -> a.setTitle((String) v)))
                .colonne(texte("summary", "Resume", true, List.of("resume", "summary"), Article::getSummary, (a, v) -> a.setSummary((String) v)))
                .colonne(texte("content", "Contenu", true, List.of("contenu", "content"), Article::getContent, (a, v) -> a.setContent((String) v)))
                .colonne(enumere("category", "Categorie", ArticleCategory.class, List.of("categorie", "category"), Article::getCategory, (a, v) -> a.setCategory((ArticleCategory) v)))
                .colonne(enumere("status", "Statut", ArticleStatus.class, List.of("statut", "status"), Article::getStatus, (a, v) -> a.setStatus((ArticleStatus) v)))
                .colonne(booleen("featured", "Mis en avant", Article::getFeatured, (a, v) -> a.setFeatured((Boolean) v)))
                .colonne(entier("viewCount", "Nombre de vues", Article::getViewCount, (a, v) -> a.setViewCount((Integer) v)))
                .colonne(dateHeure("publishedAt", "Date de publication", Article::getPublishedAt, (a, v) -> a.setPublishedAt((java.time.LocalDateTime) v)))
                .colonne(reference("author", "Auteur (identifiant)", "UTILISATEUR", false, List.of("auteur", "author"),
                        a -> a.getAuthor() != null ? a.getAuthor().getUsername() : null,
                        (a, v) -> a.setAuthor((User) v)))
                .build());
    }

    private void enregistrerProjet() {
        enregistrer(ModeleImportExport.<Project>builder()
                .code("PROJET")
                .libelle("Projets")
                .module("Projets")
                .entityClass(Project.class)
                .instancier(Project::new)
                .sauvegarder(projectRepository::save)
                .lister(projectRepository::findAll)
                .cleEntite(Project::getName)
                .rechercheParCle((cle, cleSecondaire) -> projectRepository.findByName(cle))
                .creerReference(false)
                .colonne(texte("name", "Nom", true, List.of("nom"), Project::getName, (p, v) -> p.setName((String) v)))
                .colonne(texte("description", "Description", true, List.of("description"), Project::getDescription, (p, v) -> p.setDescription((String) v)))
                .colonne(texte("objectives", "Objectifs", false, List.of("objectifs"), Project::getObjectives, (p, v) -> p.setObjectives((String) v)))
                .colonne(texte("type", "Type", false, List.of("type"), Project::getType, (p, v) -> p.setType((String) v)))
                .colonne(enumere("status", "Statut", ProjectStatus.class, List.of("statut"), Project::getStatus, (p, v) -> p.setStatus((ProjectStatus) v)))
                .colonne(decimal("budget", "Budget", Project::getBudget, (p, v) -> p.setBudget(versBigDecimal(v))))
                .colonne(entier("progressPercentage", "Avancement (%)", Project::getProgressPercentage, (p, v) -> p.setProgressPercentage((Integer) v)))
                .colonne(date("startDate", "Date de debut", Project::getStartDate, (p, v) -> p.setStartDate((java.time.LocalDate) v)))
                .colonne(date("endDate", "Date de fin", Project::getEndDate, (p, v) -> p.setEndDate((java.time.LocalDate) v)))
                .colonne(texte("partner", "Partenaire", false, List.of("partenaire"), Project::getPartner, (p, v) -> p.setPartner((String) v)))
                .colonne(texte("responsibleDepartment", "Departement responsable", false, List.of("departement responsable"), Project::getResponsibleDepartment, (p, v) -> p.setResponsibleDepartment((String) v)))
                .colonne(reference("manager", "Responsable (identifiant)", "UTILISATEUR", false, List.of("responsable"),
                        p -> p.getManager() != null ? p.getManager().getUsername() : null,
                        (p, v) -> p.setManager((User) v)))
                .colonne(reference("projetCategorie", "Categorie de projet", "PROJET_CATEGORIE", true, List.of("categorie de projet"),
                        p -> p.getProjetCategorie() != null ? p.getProjetCategorie().getName() : null,
                        (p, v) -> p.setProjetCategorie((ProjetCategorie) v)))
                .build());
    }

    private void enregistrerAgenda() {
        enregistrer(ModeleImportExport.<Agenda>builder()
                .code("AGENDA")
                .libelle("Agenda")
                .module("Contenu")
                .entityClass(Agenda.class)
                .instancier(Agenda::new)
                .sauvegarder(agendaRepository::save)
                .lister(agendaRepository::findAll)
                .cleEntite(Agenda::getTitle)
                .rechercheParCle((cle, cleSecondaire) -> agendaRepository.findByTitle(cle))
                .creerReference(false)
                .colonne(texte("title", "Titre", true, List.of("titre"), Agenda::getTitle, (a, v) -> a.setTitle((String) v)))
                .colonne(texte("summary", "Resume", true, List.of("resume"), Agenda::getSummary, (a, v) -> a.setSummary((String) v)))
                .colonne(texte("content", "Contenu", true, List.of("contenu"), Agenda::getContent, (a, v) -> a.setContent((String) v)))
                .colonne(texte("lieux", "Lieu", true, List.of("lieu", "lieux"), Agenda::getLieux, (a, v) -> a.setLieux((String) v)))
                .colonne(date("datePublication", "Date de publication", Agenda::getDatePublication, (a, v) -> a.setDatePublication((java.time.LocalDate) v)))
                .colonne(enumere("status", "Statut", AgendaStatus.class, List.of("statut"), Agenda::getStatus, (a, v) -> a.setStatus((AgendaStatus) v)))
                .colonne(dateHeure("publishedAt", "Date/heure de publication", Agenda::getPublishedAt, (a, v) -> a.setPublishedAt((java.time.LocalDateTime) v)))
                .colonne(reference("author", "Auteur (identifiant)", "UTILISATEUR", true, List.of("auteur"),
                        a -> a.getAuthor() != null ? a.getAuthor().getUsername() : null,
                        (a, v) -> a.setAuthor((User) v)))
                .build());
    }

    private void enregistrerEvenement() {
        enregistrer(ModeleImportExport.<Event>builder()
                .code("EVENEMENT")
                .libelle("Evenements")
                .module("Contenu")
                .entityClass(Event.class)
                .instancier(Event::new)
                .sauvegarder(eventRepository::save)
                .lister(eventRepository::findAll)
                .cleEntite(Event::getTitle)
                .rechercheParCle((cle, cleSecondaire) -> eventRepository.findByTitle(cle))
                .creerReference(false)
                .avantSauvegarde((event, ligneBrute) -> {
                    if (event.getStatus() == null) {
                        event.setStatus(EventStatus.UPCOMING);
                    }
                    if (event.getStatut() == null) {
                        event.setStatut(event.getStatus().name());
                    }
                })
                .colonne(texte("title", "Titre", true, List.of("titre"), Event::getTitle, (e, v) -> e.setTitle((String) v)))
                .colonne(texte("description", "Description", false, List.of("description"), Event::getDescription, (e, v) -> e.setDescription((String) v)))
                .colonne(dateHeure("startDate", "Date de debut", true, Event::getStartDate, (e, v) -> e.setStartDate((java.time.LocalDateTime) v)))
                .colonne(dateHeure("endDate", "Date de fin", Event::getEndDate, (e, v) -> e.setEndDate((java.time.LocalDateTime) v)))
                .colonne(texte("location", "Lieu", false, List.of("lieu"), Event::getLocation, (e, v) -> e.setLocation((String) v)))
                .colonne(texte("category", "Categorie", false, List.of("categorie"), Event::getCategory, (e, v) -> e.setCategory((String) v)))
                .colonne(booleen("isPublic", "Public", Event::getIsPublic, (e, v) -> e.setIsPublic((Boolean) v)))
                .colonne(entier("maxParticipants", "Max participants", Event::getMaxParticipants, (e, v) -> e.setMaxParticipants((Integer) v)))
                .colonne(booleen("registrationRequired", "Inscription requise", Event::getRegistrationRequired, (e, v) -> e.setRegistrationRequired((Boolean) v)))
                .colonne(enumere("status", "Statut", EventStatus.class, List.of("statut"), Event::getStatus, (e, v) -> e.setStatus((EventStatus) v)))
                .build());
    }

    private void enregistrerFaq() {
        enregistrer(ModeleImportExport.<FAQ>builder()
                .code("FAQ")
                .libelle("FAQ")
                .module("Contenu")
                .entityClass(FAQ.class)
                .instancier(FAQ::new)
                .sauvegarder(faqRepository::save)
                .lister(faqRepository::findAll)
                .cleEntite(FAQ::getQuestion)
                .rechercheParCle((cle, cleSecondaire) -> faqRepository.findByQuestion(cle))
                .creerReference(false)
                .colonne(texte("question", "Question", true, List.of("question"), FAQ::getQuestion, FAQ::setQuestion))
                .colonne(texte("answer", "Reponse", true, List.of("reponse"), FAQ::getAnswer, FAQ::setAnswer))
                .colonne(texte("category", "Categorie", false, List.of("categorie"), FAQ::getCategory, FAQ::setCategory))
                .colonne(texte("tags", "Mots-cles", false, List.of("mots-cles", "tags"), FAQ::getTags, FAQ::setTags))
                .colonne(entier("displayOrder", "Ordre d'affichage", FAQ::getDisplayOrder, (f, v) -> f.setDisplayOrder((Integer) v)))
                .colonne(booleen("isPublished", "Publie", FAQ::getIsPublished, (f, v) -> f.setIsPublished((Boolean) v)))
                .build());
    }

    private void enregistrerEService() {
        enregistrer(ModeleImportExport.<EService>builder()
                .code("E_SERVICE")
                .libelle("E-services")
                .module("Services")
                .entityClass(EService.class)
                .instancier(EService::new)
                .sauvegarder(eServiceRepository::save)
                .lister(eServiceRepository::findAll)
                .cleEntite(EService::getName)
                .rechercheParCle((cle, cleSecondaire) -> eServiceRepository.findByName(cle))
                .creerReference(false)
                .colonne(texte("name", "Nom", true, List.of("nom"), EService::getName, EService::setName))
                .colonne(texte("description", "Description", false, List.of("description"), EService::getDescription, EService::setDescription))
                .colonne(texte("category", "Categorie", false, List.of("categorie"), EService::getCategory, EService::setCategory))
                .colonne(texte("subcategory", "Sous-categorie", false, List.of("sous-categorie"), EService::getSubcategory, EService::setSubcategory))
                .colonne(texte("targetAudience", "Public cible", false, List.of("public cible"), EService::getTargetAudience, EService::setTargetAudience))
                .colonne(decimal("cost", "Cout", EService::getCost, (e, v) -> e.setCost(versBigDecimal(v))))
                .colonne(texte("costDetails", "Details du cout", false, List.of("details du cout"), EService::getCostDetails, EService::setCostDetails))
                .colonne(texte("processingTime", "Delai de traitement", false, List.of("delai de traitement"), EService::getProcessingTime, EService::setProcessingTime))
                .colonne(texte("accessConditions", "Conditions d'acces", false, List.of("conditions d'acces"), EService::getAccessConditions, EService::setAccessConditions))
                .colonne(texte("requiredDocuments", "Documents requis", false, List.of("documents requis"), EService::getRequiredDocuments, EService::setRequiredDocuments))
                .colonne(texte("procedureSteps", "Etapes de la procedure", false, List.of("etapes"), EService::getProcedureSteps, EService::setProcedureSteps))
                .colonne(texte("onlineUrl", "URL en ligne", false, List.of("url en ligne"), EService::getOnlineUrl, EService::setOnlineUrl))
                .colonne(texte("physicalAddress", "Adresse physique", false, List.of("adresse physique"), EService::getPhysicalAddress, EService::setPhysicalAddress))
                .colonne(texte("contactEmail", "Email de contact", false, List.of("email de contact"), EService::getContactEmail, EService::setContactEmail))
                .colonne(texte("contactPhone", "Telephone de contact", false, List.of("telephone de contact"), EService::getContactPhone, EService::setContactPhone))
                .colonne(texte("iconName", "Icone", false, List.of("icone"), EService::getIconName, EService::setIconName))
                .colonne(booleen("isOnline", "En ligne", EService::getIsOnline, (e, v) -> e.setIsOnline((Boolean) v)))
                .colonne(booleen("isActive", "Actif", EService::getIsActive, (e, v) -> e.setIsActive((Boolean) v)))
                .colonne(entier("displayOrder", "Ordre d'affichage", EService::getDisplayOrder, (e, v) -> e.setDisplayOrder((Integer) v)))
                .build());
    }

    private void enregistrerFlashInfo() {
        enregistrer(ModeleImportExport.<FlashInfo>builder()
                .code("FLASH_INFO")
                .libelle("Flash infos")
                .module("Contenu")
                .entityClass(FlashInfo.class)
                .instancier(FlashInfo::new)
                .sauvegarder(flashInfoRepository::save)
                .lister(flashInfoRepository::findAll)
                .cleEntite(FlashInfo::getTitle)
                .rechercheParCle((cle, cleSecondaire) -> flashInfoRepository.findByTitle(cle))
                .creerReference(false)
                .colonne(texte("title", "Titre", true, List.of("titre"), FlashInfo::getTitle, FlashInfo::setTitle))
                .colonne(texte("content", "Contenu", true, List.of("contenu"), FlashInfo::getContent, FlashInfo::setContent))
                .colonne(texte("linkUrl", "Lien URL", false, List.of("lien url"), FlashInfo::getLinkUrl, FlashInfo::setLinkUrl))
                .colonne(texte("linkText", "Texte du lien", false, List.of("texte du lien"), FlashInfo::getLinkText, FlashInfo::setLinkText))
                .colonne(enumere("priority", "Priorite", FlashInfoPriority.class, List.of("priorite"), FlashInfo::getPriority, (f, v) -> f.setPriority((FlashInfoPriority) v)))
                .colonne(dateHeure("startDate", "Date de debut", FlashInfo::getStartDate, (f, v) -> f.setStartDate((java.time.LocalDateTime) v)))
                .colonne(dateHeure("endDate", "Date de fin", FlashInfo::getEndDate, (f, v) -> f.setEndDate((java.time.LocalDateTime) v)))
                .colonne(booleen("isActive", "Actif", FlashInfo::getIsActive, (f, v) -> f.setIsActive((Boolean) v)))
                .build());
    }

    private void enregistrerServicePublic() {
        enregistrer(ModeleImportExport.<Services>builder()
                .code("SERVICE_PUBLIC")
                .libelle("Services publics")
                .module("Services")
                .entityClass(Services.class)
                .instancier(Services::new)
                .sauvegarder(servicesRepository::save)
                .lister(servicesRepository::findAll)
                .cleEntite(Services::getName)
                .rechercheParCle((cle, cleSecondaire) -> servicesRepository.findByName(cle))
                .creerReference(false)
                .colonne(texte("name", "Nom", true, List.of("nom"), Services::getName, (s, v) -> s.setName((String) v)))
                .colonne(texte("description", "Description", true, List.of("description"), Services::getDescription, (s, v) -> s.setDescription((String) v)))
                .colonne(texte("url", "URL", true, List.of("url"), Services::getUrl, (s, v) -> s.setUrl((String) v)))
                .build());
    }

    private void enregistrerJobOffer() {
        enregistrer(ModeleImportExport.<JobOffer>builder()
                .code("JOB_OFFER")
                .libelle("Offres d'emploi")
                .module("RH")
                .entityClass(JobOffer.class)
                .instancier(JobOffer::new)
                .sauvegarder(jobOfferRepository::save)
                .lister(jobOfferRepository::findAll)
                .cleEntite(j -> (j.getReferenceNumber() != null && !j.getReferenceNumber().isBlank()) ? j.getReferenceNumber() : j.getTitle())
                .rechercheParCle((cle, cleSecondaire) -> {
                    Optional<JobOffer> parRef = jobOfferRepository.findByReferenceNumber(cle);
                    return parRef.isPresent() ? parRef : jobOfferRepository.findByTitle(cle);
                })
                .creerReference(false)
                .colonne(texte("title", "Titre", true, List.of("titre"), JobOffer::getTitle, JobOffer::setTitle))
                .colonne(texte("description", "Description", false, List.of("description"), JobOffer::getDescription, JobOffer::setDescription))
                .colonne(texte("contractType", "Type de contrat", false, List.of("type de contrat"), JobOffer::getContractType, JobOffer::setContractType))
                .colonne(texte("department", "Departement", false, List.of("departement"), JobOffer::getDepartment, JobOffer::setDepartment))
                .colonne(texte("location", "Lieu", false, List.of("lieu"), JobOffer::getLocation, JobOffer::setLocation))
                .colonne(date("deadline", "Date limite", JobOffer::getDeadline, (j, v) -> j.setDeadline((java.time.LocalDate) v)))
                .colonne(texte("requirements", "Exigences", false, List.of("exigences"), JobOffer::getRequirements, JobOffer::setRequirements))
                .colonne(texte("responsibilities", "Responsabilites", false, List.of("responsabilites"), JobOffer::getResponsibilities, JobOffer::setResponsibilities))
                .colonne(texte("qualifications", "Qualifications", false, List.of("qualifications"), JobOffer::getQualifications, JobOffer::setQualifications))
                .colonne(texte("experience", "Experience", false, List.of("experience"), JobOffer::getExperience, JobOffer::setExperience))
                .colonne(texte("salary", "Salaire", false, List.of("salaire"), JobOffer::getSalary, JobOffer::setSalary))
                .colonne(texte("applicationEmail", "Email de candidature", false, List.of("email de candidature"), JobOffer::getApplicationEmail, JobOffer::setApplicationEmail))
                .colonne(texte("applicationUrl", "URL de candidature", false, List.of("url de candidature"), JobOffer::getApplicationUrl, JobOffer::setApplicationUrl))
                .colonne(texte("applicationInstructions", "Instructions de candidature", false, List.of("instructions"), JobOffer::getApplicationInstructions, JobOffer::setApplicationInstructions))
                .colonne(texte("requiredDocuments", "Documents requis", false, List.of("documents requis"), JobOffer::getRequiredDocuments, JobOffer::setRequiredDocuments))
                .colonne(entier("numberOfPositions", "Nombre de postes", JobOffer::getNumberOfPositions, (j, v) -> j.setNumberOfPositions((Integer) v)))
                .colonne(texte("referenceNumber", "Reference", false, List.of("reference"), JobOffer::getReferenceNumber, JobOffer::setReferenceNumber))
                .colonne(booleen("isPublished", "Publie", JobOffer::getIsPublished, (j, v) -> j.setIsPublished((Boolean) v)))
                .colonne(enumere("status", "Statut", JobOfferStatus.class, List.of("statut"), JobOffer::getStatus, (j, v) -> j.setStatus((JobOfferStatus) v)))
                .build());
    }

    private void enregistrerStatistiquePublique() {
        enregistrer(ModeleImportExport.<StatistiquePublic>builder()
                .code("STATISTIQUE_PUBLIQUE")
                .libelle("Statistiques publiques")
                .module("Contenu")
                .entityClass(StatistiquePublic.class)
                .instancier(StatistiquePublic::new)
                .sauvegarder(statistiquePublicRepository::save)
                .lister(statistiquePublicRepository::findAll)
                .cleEntite(StatistiquePublic::getNom)
                .rechercheParCle((cle, cleSecondaire) -> statistiquePublicRepository.findByNom(cle))
                .creerReference(false)
                .colonne(texte("nom", "Nom", true, List.of("nom"), StatistiquePublic::getNom, (s, v) -> s.setNom((String) v)))
                .colonne(texte("valeur", "Valeur", true, List.of("valeur"), StatistiquePublic::getValeur, (s, v) -> s.setValeur((String) v)))
                .build());
    }

    private void enregistrerAlbum() {
        enregistrer(ModeleImportExport.<Album>builder()
                .code("ALBUM")
                .libelle("Albums")
                .module("Medias")
                .entityClass(Album.class)
                .instancier(Album::new)
                .sauvegarder(albumRepository::save)
                .lister(albumRepository::findAll)
                .cleEntite(Album::getName)
                .rechercheParCle((cle, cleSecondaire) -> albumRepository.findByName(cle))
                .creerReference(false)
                .colonne(texte("name", "Nom", true, List.of("nom"), Album::getName, Album::setName))
                .colonne(texte("description", "Description", false, List.of("description"), Album::getDescription, Album::setDescription))
                .colonne(texte("category", "Categorie", false, List.of("categorie"), Album::getCategory, Album::setCategory))
                .colonne(booleen("isPublic", "Public", Album::getIsPublic, (a, v) -> a.setIsPublic((Boolean) v)))
                .colonne(entier("displayOrder", "Ordre d'affichage", Album::getDisplayOrder, (a, v) -> a.setDisplayOrder((Integer) v)))
                .build());
    }

    // ---------------------------------------------------------------------
    // Export seul
    // ---------------------------------------------------------------------

    private void enregistrerDocument() {
        enregistrer(ModeleImportExport.<Document>builder()
                .code("DOCUMENT")
                .libelle("Documents")
                .module("Documents")
                .entityClass(Document.class)
                .lister(documentRepository::findAll)
                .importable(false)
                .colonne(texte("title", "Titre", false, List.of("titre"), Document::getTitle, null))
                .colonne(texte("description", "Description", false, List.of("description"), Document::getDescription, null))
                .colonne(texte("fileName", "Nom du fichier", false, List.of("nom du fichier"), Document::getFileName, null))
                .colonne(texte("filePath", "Chemin du fichier", false, List.of("chemin"), Document::getFilePath, null))
                .colonne(texte("fileType", "Type de fichier", false, List.of("type de fichier"), Document::getFileType, null))
                .colonne(enumere("category", "Categorie", DocumentCategory.class, List.of("categorie"), Document::getCategory, null))
                .colonne(booleen("isPublic", "Public", Document::getIsPublic, null))
                .colonne(entier("downloadCount", "Nombre de telechargements", Document::getDownloadCount, null))
                .colonne(texte("uploadedBy", "Depose par", false, List.of("depose par"),
                        d -> d.getUploadedBy() != null ? d.getUploadedBy().getUsername() : null, null))
                .colonne(dateHeure("createdAt", "Cree le", Document::getCreatedAt, null))
                .build());
    }

    private void enregistrerMedia() {
        enregistrer(ModeleImportExport.<Media>builder()
                .code("MEDIA")
                .libelle("Medias")
                .module("Medias")
                .entityClass(Media.class)
                .lister(mediaRepository::findAll)
                .importable(false)
                .colonne(texte("title", "Titre", false, List.of("titre"), Media::getTitle, null))
                .colonne(texte("description", "Description", false, List.of("description"), Media::getDescription, null))
                .colonne(enumere("mediaType", "Type", MediaKind.class, List.of("type"), Media::getMediaType, null))
                .colonne(texte("category", "Categorie", false, List.of("categorie"), Media::getCategory, null))
                .colonne(texte("tags", "Mots-cles", false, List.of("mots-cles"), Media::getTags, null))
                .colonne(booleen("isPublic", "Public", Media::getIsPublic, null))
                .colonne(texte("album", "Album", false, List.of("album"),
                        m -> m.getAlbum() != null ? m.getAlbum().getName() : null, null))
                .colonne(texte("fileUrl", "URL du fichier", false, List.of("url du fichier"), Media::getFileUrl, null))
                .colonne(texte("mimeType", "Type MIME", false, List.of("type mime"), Media::getMimeType, null))
                .colonne(entier("fileSize", "Taille (octets)", Media::getFileSize, null))
                .colonne(entier("viewCount", "Nombre de vues", Media::getViewCount, null))
                .colonne(entier("downloadCount", "Nombre de telechargements", Media::getDownloadCount, null))
                .colonne(dateHeure("createdAt", "Cree le", Media::getCreatedAt, null))
                .build());
    }

    private void enregistrerTheme() {
        enregistrer(ModeleImportExport.<Theme>builder()
                .code("THEME")
                .libelle("Themes")
                .module("Administration")
                .entityClass(Theme.class)
                .lister(themeRepository::findAll)
                .importable(false)
                .colonne(texte("title", "Titre", false, List.of("titre"), Theme::getTitle, null))
                .colonne(texte("primaryColor", "Couleur primaire", false, List.of("couleur primaire"), Theme::getPrimaryColor, null))
                .colonne(texte("accentColor", "Couleur d'accent", false, List.of("couleur d'accent"), Theme::getAccentColor, null))
                .colonne(texte("secondaryColor", "Couleur secondaire", false, List.of("couleur secondaire"), Theme::getSecondaryColor, null))
                .colonne(texte("tertiaryColor", "Couleur tertiaire", false, List.of("couleur tertiaire"), Theme::getTertiaryColor, null))
                .colonne(dateHeure("createdAt", "Cree le", Theme::getCreatedAt, null))
                .build());
    }

    private void enregistrerContact() {
        enregistrer(ModeleImportExport.<Contact>builder()
                .code("CONTACT")
                .libelle("Messages de contact")
                .module("Communication")
                .entityClass(Contact.class)
                .lister(contactRepository::findAll)
                .importable(false)
                .colonne(texte("name", "Nom", false, List.of("nom"), Contact::getName, null))
                .colonne(texte("email", "Email", false, List.of("email"), Contact::getEmail, null))
                .colonne(texte("phone", "Telephone", false, List.of("telephone"), Contact::getPhone, null))
                .colonne(texte("subject", "Sujet", false, List.of("sujet"), Contact::getSubject, null))
                .colonne(texte("message", "Message", false, List.of("message"), Contact::getMessage, null))
                .colonne(enumere("status", "Statut", bf.gov.mtdpce.entity.ContactStatus.class, List.of("statut"), Contact::getStatus, null))
                .colonne(dateHeure("createdAt", "Recu le", Contact::getCreatedAt, null))
                .build());
    }

    private void enregistrerNewsletter() {
        enregistrer(ModeleImportExport.<NewsletterSubscription>builder()
                .code("NEWSLETTER")
                .libelle("Abonnes newsletter")
                .module("Communication")
                .entityClass(NewsletterSubscription.class)
                .lister(newsletterSubscriptionRepository::findAll)
                .importable(false)
                .colonne(texte("email", "Email", false, List.of("email"), NewsletterSubscription::getEmail, null))
                .colonne(texte("firstName", "Prenom", false, List.of("prenom"), NewsletterSubscription::getFirstName, null))
                .colonne(texte("lastName", "Nom", false, List.of("nom"), NewsletterSubscription::getLastName, null))
                .colonne(booleen("isActive", "Actif", NewsletterSubscription::getIsActive, null))
                .colonne(booleen("isVerified", "Verifie", NewsletterSubscription::getIsVerified, null))
                .colonne(dateHeure("subscribedAt", "Abonne le", NewsletterSubscription::getSubscribedAt, null))
                .build());
    }

    // ---------------------------------------------------------------------
    // Fabriques de colonnes (raccourcis pour reduire le boilerplate ci-dessus)
    // ---------------------------------------------------------------------

    private static <T> ColonneDef<T> texte(String code, String libelle, boolean obligatoire, List<String> alias,
                                            java.util.function.Function<T, Object> getter,
                                            java.util.function.BiConsumer<T, String> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.TEXTE).obligatoire(obligatoire)
                .alias(alias).getter(getter)
                .setter(setter == null ? null : (t, v) -> setter.accept(t, (String) v))
                .build();
    }

    private static <T> ColonneDef<T> entier(String code, String libelle,
                                             java.util.function.Function<T, Object> getter,
                                             java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.ENTIER)
                .alias(List.of(libelle.toLowerCase())).getter(getter).setter(setter).build();
    }

    private static <T> ColonneDef<T> decimal(String code, String libelle,
                                              java.util.function.Function<T, Object> getter,
                                              java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.DECIMAL)
                .alias(List.of(libelle.toLowerCase())).getter(getter).setter(setter).build();
    }

    private static <T> ColonneDef<T> booleen(String code, String libelle,
                                              java.util.function.Function<T, Object> getter,
                                              java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.BOOLEEN)
                .alias(List.of(libelle.toLowerCase())).getter(getter).setter(setter).build();
    }

    private static <T> ColonneDef<T> date(String code, String libelle,
                                           java.util.function.Function<T, Object> getter,
                                           java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.DATE)
                .alias(List.of(libelle.toLowerCase())).getter(getter).setter(setter).build();
    }

    private static <T> ColonneDef<T> dateHeure(String code, String libelle,
                                                java.util.function.Function<T, Object> getter,
                                                java.util.function.BiConsumer<T, Object> setter) {
        return dateHeure(code, libelle, false, getter, setter);
    }

    private static <T> ColonneDef<T> dateHeure(String code, String libelle, boolean obligatoire,
                                                java.util.function.Function<T, Object> getter,
                                                java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.DATE_HEURE).obligatoire(obligatoire)
                .alias(List.of(libelle.toLowerCase())).getter(getter).setter(setter).build();
    }

    private static <T, E extends Enum<E>> ColonneDef<T> enumere(String code, String libelle, Class<E> classeEnum, List<String> alias,
                                                                  java.util.function.Function<T, Object> getter,
                                                                  java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.ENUMERE).classeEnum(classeEnum)
                .alias(alias).getter(getter).setter(setter).build();
    }

    private static <T> ColonneDef<T> reference(String code, String libelle, String modeleReference, boolean obligatoire, List<String> alias,
                                                java.util.function.Function<T, Object> getter,
                                                java.util.function.BiConsumer<T, Object> setter) {
        return ColonneDef.<T>builder()
                .code(code).libelle(libelle).type(ColonneType.REFERENCE).modeleReference(modeleReference).obligatoire(obligatoire)
                .alias(alias).getter(getter).setter(setter).build();
    }

    private static java.math.BigDecimal versBigDecimal(Object valeur) {
        if (valeur == null) {
            return null;
        }
        if (valeur instanceof java.math.BigDecimal bd) {
            return bd;
        }
        return new java.math.BigDecimal(valeur.toString());
    }
}
