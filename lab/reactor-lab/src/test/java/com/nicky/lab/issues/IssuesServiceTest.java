package com.nicky.lab.issues;

import com.nicky.lab.ReactorTest;
import org.junit.jupiter.api.Test;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

class IssuesServiceTest extends ReactorTest {

    private final IssuesService service = new IssuesService();

    @Test
    void debeDetectarThreadSleepComoOperacionBloqueante() {

        StepVerifier.create(
                        service.obtenerTarifa()
                                .subscribeOn(Schedulers.parallel())
                )
                .expectErrorMatches(error ->
                        error.getClass()
                                .getSimpleName()
                                .contains("BlockingOperationError"))
                .verify();
    }
}