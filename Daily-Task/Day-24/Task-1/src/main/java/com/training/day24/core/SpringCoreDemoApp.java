package com.training.day24.core;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Demonstrates Spring Core IoC, Dependency Injection, Bean Scopes, and Lifecycle.
 */
public class SpringCoreDemoApp {

    public interface NotificationService {
        void send(String message);
    }

    @Service
    public static class EmailNotificationService implements NotificationService {
        @PostConstruct
        public void init() {
            System.out.println("[Lifecycle] EmailNotificationService initialized (@PostConstruct)");
        }

        @Override
        public void send(String message) {
            System.out.println("[Email] " + message);
        }

        @PreDestroy
        public void cleanup() {
            System.out.println("[Lifecycle] EmailNotificationService destroyed (@PreDestroy)");
        }
    }

    @Component
    @Scope("prototype")
    public static class TicketOrder {
        private static int counter = 0;
        private final int orderId = ++counter;

        public int getOrderId() {
            return orderId;
        }
    }

    @Service
    public static class TicketService {
        private final NotificationService notificationService;

        // Constructor-based Dependency Injection
        @Autowired
        public TicketService(NotificationService notificationService) {
            this.notificationService = notificationService;
        }

        public void bookTicket(String eventName) {
            notificationService.send("Ticket booked for: " + eventName);
        }
    }

    @Configuration
    @ComponentScan(basePackageClasses = SpringCoreDemoApp.class)
    public static class AppConfig {
        @Bean
        public String appBanner() {
            return "=== Spring Core IoC & DI Demo ===";
        }
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println(context.getBean("appBanner", String.class));

            TicketService ticketService = context.getBean(TicketService.class);
            ticketService.bookTicket("Java & Spring Summit 2026");

            // Singleton vs Prototype scope
            TicketService s1 = context.getBean(TicketService.class);
            TicketService s2 = context.getBean(TicketService.class);
            System.out.println("TicketService (singleton) same instance? " + (s1 == s2));

            TicketOrder o1 = context.getBean(TicketOrder.class);
            TicketOrder o2 = context.getBean(TicketOrder.class);
            System.out.println("TicketOrder (prototype) same instance? " + (o1 == o2)
                    + " (ids: " + o1.getOrderId() + ", " + o2.getOrderId() + ")");
        }
    }
}
