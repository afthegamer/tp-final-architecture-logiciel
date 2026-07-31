package fr.esgi.kanban.tache.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TacheTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Tache getTacheSample1() {
        return new Tache().id(1L).intitule("intitule1").nbHeuresEstimees(1).nbHeuresReelles(1).developpeurId(1L).projetId(1L);
    }

    public static Tache getTacheSample2() {
        return new Tache().id(2L).intitule("intitule2").nbHeuresEstimees(2).nbHeuresReelles(2).developpeurId(2L).projetId(2L);
    }

    public static Tache getTacheRandomSampleGenerator() {
        return new Tache()
            .id(longCount.incrementAndGet())
            .intitule(UUID.randomUUID().toString())
            .nbHeuresEstimees(intCount.incrementAndGet())
            .nbHeuresReelles(intCount.incrementAndGet())
            .developpeurId(longCount.incrementAndGet())
            .projetId(longCount.incrementAndGet());
    }
}
