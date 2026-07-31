package fr.esgi.kanban.tache.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TypeTacheTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static TypeTache getTypeTacheSample1() {
        return new TypeTache().id(1L).nom("nom1").couleur("couleur1");
    }

    public static TypeTache getTypeTacheSample2() {
        return new TypeTache().id(2L).nom("nom2").couleur("couleur2");
    }

    public static TypeTache getTypeTacheRandomSampleGenerator() {
        return new TypeTache().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString()).couleur(UUID.randomUUID().toString());
    }
}
