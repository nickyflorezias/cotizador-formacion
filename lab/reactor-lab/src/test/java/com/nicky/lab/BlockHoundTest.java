package com.nicky.lab;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

class BlockHoundTest extends ReactorTest {

    @Test
    void debeDetectarBloqueo() {

        Mono.fromRunnable(() -> {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                })
                .subscribeOn(Schedulers.parallel())
                .block();
    }
}