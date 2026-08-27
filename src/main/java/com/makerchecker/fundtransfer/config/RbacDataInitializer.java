package com.makerchecker.fundtransfer.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RbacDataInitializer {

    @EventListener(ApplicationReadyEvent.class)
    public void initializeRbacData() {
        System.out.println("======================================");
        System.out.println("RBAC DATA INITIALIZATION TEMPORARILY DISABLED");
        System.out.println("======================================");
    }
}
