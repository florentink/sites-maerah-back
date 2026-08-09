package bf.gov.mtdpce.config;

import bf.gov.mtdpce.importexport.DemoDataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Peuple la base au tout premier demarrage. Delegue a {@link DemoDataSeeder}, reutilise
 *  aussi par l'ecran "Donnees initiales" du back-office. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DemoDataSeeder demoDataSeeder;

    @Override
    public void run(String... args) {
        demoDataSeeder.seed(ligne -> { });
    }
}
