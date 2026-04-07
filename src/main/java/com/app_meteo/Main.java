package com.app_meteo;

import com.app_meteo.ui.ConsoleUI;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "console".equalsIgnoreCase(args[0])) {
            new ConsoleUI().showDefaultCities();
            return;
        }

        int port = 8080;
        try {
            String portEnv = System.getenv("PORT");
            if (portEnv != null && !portEnv.isBlank()) {
                port = Integer.parseInt(portEnv.trim());
            }
        } catch (NumberFormatException ignored) {
            System.err.println("WARN: variabile PORT non valida, uso 8080");
        }

        try {
            new WebServer(port).start();
        } catch (IOException e) {
            System.err.println("Impossibile avviare il server web: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
