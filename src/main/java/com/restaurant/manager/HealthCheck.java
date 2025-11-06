package com.restaurant.manager; 
/** 
 * Simple health check para Docker HEALTHCHECK 
 */ 
public class HealthCheck { 
    public static void main(String[] args) { 
        // En una app real, verificarías DB, servicios, etc. 
        // Por ahora, siempre retorna éxito 
        System.out.println("Health check: OK"); 
        System.exit(0); 
    } 
}