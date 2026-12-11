package com.nicky.lab;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

class BlockHoundTest extends ReactorTest {

    @Test
    void debeDetectarThreadSleep() {

        StepVerifier.create(
                        Mono.fromCallable(() -> {
                                    Thread.sleep(100);
                                    return "OK";
                                })
                                .subscribeOn(Schedulers.parallel())
                )
                .expectErrorMatches(error ->
                        error.getClass().getSimpleName()
                                .contains("BlockingOperationError"))
                .verify();
    }

//    @Test
//    void debeDetectarBloqueo() {
//
//        Mono.fromRunnable(() -> {
//                    try {
//                        Thread.sleep(100);
//                    } catch (InterruptedException e) {
//                        throw new RuntimeException(e);
//                    }
//                })
//                .subscribeOn(Schedulers.parallel())
//                .block();
//    }
}