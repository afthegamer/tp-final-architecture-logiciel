package fr.esgi.kanban.tache.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ColonneTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Colonne getColonneSample1() {
        return new Colonne().id(1L).nom("nom1");
    }

    public static Colonne getColonneSample2() {
        return new Colonne().id(2L).nom("nom2");
    }

    public static Colonne getColonneRandomSampleGenerator() {
        return new Colonne().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString());
    }
}
