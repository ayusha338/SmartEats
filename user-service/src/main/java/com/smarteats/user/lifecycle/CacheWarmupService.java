//package com.smarteats.user.lifecycle;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.stereotype.Service;
//
//@Service
//public class CacheWarmupService {
//    private final DatabaseConnectionPool pool;
//
//    public CacheWarmupService(DatabaseConnectionPool pool){
//        this.pool=pool;
//    }
//
//    @PostConstruct
//    public void warmup(){
//        if(pool.isConnected()){
//            System.out.println("[Cache] Loading top restaurants into cache...");
//            System.out.println("[Cache] Warmup complete.");
//        }
//    }
//}
