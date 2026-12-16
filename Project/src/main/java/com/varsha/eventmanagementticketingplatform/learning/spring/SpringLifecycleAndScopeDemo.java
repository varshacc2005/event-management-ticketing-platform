package com.varsha.eventmanagementticketingplatform.learning.spring;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Module 6: Demonstrates Spring Bean lifecycle callbacks (@PostConstruct/@PreDestroy)
 * and bean scopes (singleton vs prototype).
 */
public final class SpringLifecycleAndScopeDemo {

    private SpringLifecycleAndScopeDemo() {}

    @Component
    public static class LifecycleSingletonBean {
        private boolean initialized;

        @PostConstruct
        public void init() {
            this.initialized = true;
        }

        @PreDestroy
        public void cleanup() {
            this.initialized = false;
        }

        public boolean isInitialized() {
            return initialized;
        }
    }

    @Component
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public static class PrototypeTokenBean {
        private final String instanceId = UUID.randomUUID().toString();

        public String getInstanceId() {
            return instanceId;
        }
    }
}
