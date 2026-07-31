package fr.esgi.kanban.projet.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ProjetTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Projet getProjetSample1() {
        return new Projet().id(1L).nom("nom1").code("code1");
    }

    public static Projet getProjetSample2() {
        return new Projet().id(2L).nom("nom2").code("code2");
    }

    public static Projet getProjetRandomSampleGenerator() {
        return new Projet().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString()).code(UUID.randomUUID().toString());
    }
}
