package fr.esgi.kanban.developpeur.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DeveloppeurTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Developpeur getDeveloppeurSample1() {
        return new Developpeur().id(1L).prenom("prenom1").nom("nom1").email("email1");
    }

    public static Developpeur getDeveloppeurSample2() {
        return new Developpeur().id(2L).prenom("prenom2").nom("nom2").email("email2");
    }

    public static Developpeur getDeveloppeurRandomSampleGenerator() {
        return new Developpeur()
            .id(longCount.incrementAndGet())
            .prenom(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
