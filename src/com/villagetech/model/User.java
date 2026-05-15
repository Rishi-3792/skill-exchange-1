package com.villagetech.model;

/** Base user — a customer who posts jobs or a technician who does them. */
public class User {

    public enum Role { CUSTOMER, TECHNICIAN }

    private final String id;
    private final String name;
    private final String phone;
    private final String village;
    private final String password;
    private final Role   role;

    public User(String id, String name, String phone, String village,
                String password, Role role) {
        this.id       = id;
        this.name     = name;
        this.phone    = phone;
        this.village  = village;
        this.password = password;
        this.role     = role;
    }

    public String id()       { return id; }
    public String name()     { return name; }
    public String phone()    { return phone; }
    public String village()  { return village; }
    public String password() { return password; }
    public Role   role()     { return role; }
}
