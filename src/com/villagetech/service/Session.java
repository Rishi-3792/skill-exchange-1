package com.villagetech.service;

import com.villagetech.model.User;

/** Tracks the currently logged-in user. */
public final class Session {

    private static User current;

    private Session() {}

    public static User current()            { return current; }
    public static void set(User u)          { current = u; }
    public static void clear()              { current = null; }
    public static boolean isLoggedIn()      { return current != null; }
}
