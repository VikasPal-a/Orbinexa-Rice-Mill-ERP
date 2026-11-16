package com.orbinexa.erp;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class MainClass {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("pass123");
        System.out.println("BCrypt Hash: " + hash);
    }
}