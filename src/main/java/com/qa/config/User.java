package com.qa.config;

/** The three test accounts. Values come from ConfigReader (env vars or config.properties), never from code. */
public enum User {
    A("userA"),
    B("userB"),
    C("userC");

    private final String prefix;

    User(String prefix) {
        this.prefix = prefix;
    }

    public String email() {
        return ConfigReader.get(prefix + ".email");
    }

    public String password() {
        return ConfigReader.get(prefix + ".password");
    }

    /** Name shown in the Rainbow UI (member lists, search results). */
    public String displayName() {
        return ConfigReader.get(prefix + ".displayName");
    }

    @Override
    public String toString() {
        return "User " + name();
    }
}
