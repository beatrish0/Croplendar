package model;

import exception.*;
import data.*;
import service.*;
import util.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** A system account. The password is kept as a private SHA-256 hash and only checked via checkPassword(). */
public abstract class User {
    private final String username;
    private String name;
    private final String passwordHash;

    protected User(String username, String name, String passwordHash) {
        this.username = username;
        this.name = name;
        this.passwordHash = passwordHash;
    }

    public boolean checkPassword(String plain) {
        return passwordHash.equals(hash(plain));
    }

    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public String getUsername() { return username; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /** Only used by DataManager when saving. */
    public String getPasswordHash() { return passwordHash; }

    public abstract String getRole();

    public Role role() { return this instanceof Admin ? Role.ADMIN : Role.FARMER; }
}
