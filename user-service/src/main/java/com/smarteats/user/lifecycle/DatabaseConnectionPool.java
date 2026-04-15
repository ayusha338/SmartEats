//package com.smarteats.user.lifecycle;
//
//import jakarta.annotation.PostConstruct;
//import jakarta.annotation.PreDestroy;
//import org.springframework.stereotype.Component;
//
//// Called by Spring AFTER the bean is constructed and all dependencies injected
//@Component
//public class DatabaseConnectionPool {
//
//    private boolean connected = false;
//
//    @PostConstruct
//    public void init(){
//       System.out.println("[Pool] Opening database connections...");
//       connected = true;
//       System.out.println("[Pool] Ready — pool size: 10");
//    }
//
//    public boolean isConnected() {
//        return connected;
//    }
//
//    // Called by Spring BEFORE the bean is destroyed (app shutdown)
//    @PreDestroy
//    public void cleanup() {
//        System.out.println("[Pool] Closing database connections...");
//        connected = false;
//        System.out.println("[Pool] Pool shut down cleanly.");
//    }
//
//}
