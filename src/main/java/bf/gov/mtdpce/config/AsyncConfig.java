package bf.gov.mtdpce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/** MtdpceApplication porte deja @EnableAsync ; fournit ici un executor dedie et borne
 *  a une seule tache pour l'initialisation/nettoyage des donnees de demo. */
@Configuration
public class AsyncConfig {

    @Bean("donneesInitialesExecutor")
    public Executor donneesInitialesExecutor() {
        ThreadPoolTaskExecutor executeur = new ThreadPoolTaskExecutor();
        executeur.setCorePoolSize(1);
        executeur.setMaxPoolSize(1);
        executeur.setQueueCapacity(10);
        executeur.setThreadNamePrefix("donnees-init-");
        executeur.initialize();
        return executeur;
    }
}
