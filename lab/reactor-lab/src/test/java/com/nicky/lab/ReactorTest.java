package com.nicky.lab;

import reactor.blockhound.BlockHound;

public class ReactorTest {
    static {
        System.out.println("INSTALANDO BLOCKHOUND");
        BlockHound.install();
    }
}
