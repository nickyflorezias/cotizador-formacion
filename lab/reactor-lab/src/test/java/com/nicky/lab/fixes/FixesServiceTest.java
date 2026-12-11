package com.nicky.lab.fixes;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import java.time.Duration;

class FixesServiceTest {

    private final FixesService service = new FixesService();


    @Test
    void debeDetectarThreadSleepComoOperacionBloqueante() {

        StepVerifier.create(
                        service.obtenerTarifa()
                                .subscribeOn(Schedulers.parallel())
                )
                .expectNext("OK")
                .verifyComplete();
    }

    @Test
    void probarCatchInterruptedException() {
        Mono<String> monoConError = service.obtenerTarifa()
                .doOnSubscribe(subscription -> {
                    Mono.delay(Duration.ofMillis(100))
                            .doOnNext(n -> {
                                Thread.getAllStackTraces().keySet().stream()
                                        .filter(t -> t.getName().contains("boundedElastic"))
                                        .forEach(Thread::interrupt);
                            })
                            .subscribe();
                });

        StepVerifier.create(monoConError)
                .expectErrorMatches(throwable ->
                        throwable instanceof RuntimeException &&
                                throwable.getCause() instanceof InterruptedException
                )
                .verify(Duration.ofSeconds(2));
    }
}
