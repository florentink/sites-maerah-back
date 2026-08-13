package bf.gov.mtdpce.importexport;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * Execute le seed de demo en tache de fond. Isole dans un bean distinct de
 * {@code DonneesInitialesServiceImpl} : l'auto-invocation depuis la meme classe
 * contournerait le proxy Spring et desactiverait silencieusement {@code @Async}.
 */
@Component
@RequiredArgsConstructor
public class InitialisationAsyncRunner {

    private final DemoDataSeeder demoDataSeeder;

    @Async("donneesInitialesExecutor")
    public void lancer(Consumer<String> journal, Runnable surSucces, Consumer<Exception> surEchec) {
        try {
            demoDataSeeder.seed(journal);
            surSucces.run();
        } catch (Exception e) {
            surEchec.accept(e);
        }
    }
}
