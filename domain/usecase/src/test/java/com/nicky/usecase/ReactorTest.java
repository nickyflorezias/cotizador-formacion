package com.nicky.usecase;

import org.junit.jupiter.api.BeforeAll;
import reactor.blockhound.BlockHound;

public abstract class ReactorTest {
    private static boolean installed = false;

    @BeforeAll
    static void installBlockHound() {
        if (!installed) {
            BlockHound.install();
            installed = true;
        }
    }
}
