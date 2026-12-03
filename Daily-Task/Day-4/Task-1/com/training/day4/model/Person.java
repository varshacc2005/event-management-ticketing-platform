package com.training.day4.model;

/**
 * Base class demonstrating access modifiers (private, protected, package-private, public)
 * and constructor initialization using 'this'.
 */
public class Person {
    private final String internalId;      // Accessible only inside Person
    protected String fullName;            // Accessible in subclasses and same package
    protected String email;               // Accessible in subclasses and same package
    String auditTag = "CORE_PERSON";      // Package-private: accessible only in com.training.day4.model

    public Person(String internalId, String fullName, String email) {
        if (internalId == null || internalId.isBlank()) {
            throw new IllegalArgumentException("Internal ID cannot be blank.");
        }
        this.internalId = internalId;
        setFullName(fullName);
        setEmail(email);
    }

    public String getInternalId() {
        return internalId;
    }

    public String getFullName() {
        return fullName;
    }

    public final void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be blank.");
        }
        this.fullName = fullName.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        this.email = email.trim();
    }

    public String describeRole() {
        return "Person[" + internalId + "] " + fullName + " <" + email + ">";
    }
}
