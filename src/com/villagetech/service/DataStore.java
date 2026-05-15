package com.villagetech.service;

import com.villagetech.model.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * In-memory repository for users, technicians, service requests and barter offers.
 * Singleton — easy to access from any Swing panel without wiring a DI framework.
 */
public final class DataStore {

    private static final DataStore INSTANCE = new DataStore();
    public  static DataStore get() { return INSTANCE; }

    private final Map<String, User>           users    = new LinkedHashMap<>();
    private final List<ServiceRequest>        requests = new ArrayList<>();
    private final List<BarterOffer>           barters  = new ArrayList<>();
    private int idSeq = 1000;

    private DataStore() { seed(); }

    /* ---------------- users ---------------- */

    public User register(User u) {
        if (users.values().stream().anyMatch(x -> x.phone().equals(u.phone()))) {
            throw new IllegalArgumentException("Phone already registered");
        }
        users.put(u.id(), u);
        return u;
    }

    public User login(String phone, String password) {
        return users.values().stream()
                .filter(u -> u.phone().equals(phone) && u.password().equals(password))
                .findFirst()
                .orElse(null);
    }

    public List<Technician> technicians() {
        return users.values().stream()
                .filter(u -> u instanceof Technician)
                .map(u -> (Technician) u)
                .collect(Collectors.toList());
    }

    public List<Technician> techniciansByTrade(Trade t) {
        return technicians().stream()
                .filter(tech -> t == null || tech.trade() == t)
                .sorted(Comparator.comparingDouble(Technician::rating).reversed())
                .collect(Collectors.toList());
    }

    /* ---------------- service requests ---------------- */

    public ServiceRequest postRequest(User customer, Trade trade, String title,
                                      String description, int budget) {
        ServiceRequest r = new ServiceRequest(
                nextId("REQ"), customer.id(), customer.name(),
                trade, title, description, customer.village(),
                budget, LocalDate.now());
        requests.add(0, r);
        return r;
    }

    public List<ServiceRequest> allRequests() {
        return Collections.unmodifiableList(requests);
    }

    public List<ServiceRequest> requestsFor(Trade trade) {
        return requests.stream()
                .filter(r -> r.trade() == trade)
                .collect(Collectors.toList());
    }

    public List<ServiceRequest> requestsBy(String customerId) {
        return requests.stream()
                .filter(r -> r.customerId().equals(customerId))
                .collect(Collectors.toList());
    }

    /* ---------------- barter ---------------- */

    public BarterOffer postBarter(User poster, Trade offering, Trade wanting, String details) {
        BarterOffer o = new BarterOffer(
                nextId("BAR"), poster.id(), poster.name(), poster.village(),
                offering, wanting, details, LocalDate.now());
        barters.add(0, o);
        return o;
    }

    public List<BarterOffer> allBarters() {
        return Collections.unmodifiableList(barters);
    }

    /* ---------------- helpers ---------------- */

    private String nextId(String prefix) { return prefix + "-" + (++idSeq); }

    private void seed() {
        // customers
        users.put("C1", new User("C1", "Ramesh Kumar",   "9000000001", "Anandpur", "pass", User.Role.CUSTOMER));
        users.put("C2", new User("C2", "Lakshmi Devi",   "9000000002", "Anandpur", "pass", User.Role.CUSTOMER));
        users.put("C3", new User("C3", "Sunita Patel",   "9000000003", "Khairpur", "pass", User.Role.CUSTOMER));

        // technicians
        addTech("T1", "Mohan Lal",      "9111100001", "Anandpur", Trade.PLUMBER,
                12, 600, 4.7, 84, "Leak repair, tank fitting, bathroom plumbing. Same-day service.");
        addTech("T2", "Suresh Yadav",   "9111100002", "Anandpur", Trade.ELECTRICIAN,
                9, 700, 4.8, 120, "House wiring, motor repair, solar panel installation.");
        addTech("T3", "Ishaan Verma",   "9111100003", "Khairpur", Trade.ELECTRICIAN,
                5, 550, 4.3, 41, "Fan, inverter and submersible pump specialist.");
        addTech("T4", "Arjun Singh",    "9111100004", "Anandpur", Trade.CARPENTER,
                15, 800, 4.9, 156, "Doors, windows, farm furniture. Seasoned teak work.");
        addTech("T5", "Rafiq Ahmed",    "9111100005", "Khairpur", Trade.MASON,
                20, 750, 4.6, 98, "Brickwork, plastering, small construction.");
        addTech("T6", "Gopal Reddy",    "9111100006", "Madupur",  Trade.MECHANIC,
                8, 500, 4.5, 73, "Tractor, bike and pumpset repairs. Pickup available.");
        addTech("T7", "Feroz Khan",     "9111100007", "Anandpur", Trade.WELDER,
                6, 650, 4.4, 52, "Gates, grills, farm implement repair.");
        addTech("T8", "Kavita Sharma",  "9111100008", "Khairpur", Trade.TAILOR,
                10, 400, 4.8, 210, "Saree falls, blouse stitching, school uniforms.");
        addTech("T9", "Vikram Naik",    "9111100009", "Madupur",  Trade.PAINTER,
                7, 500, 4.2, 60, "Interior and exterior painting. Weather-proof coats.");
        addTech("T10","Hari Prasad",    "9111100010", "Anandpur", Trade.BOREWELL,
                18, 1200, 4.9, 45, "Borewell drilling, casing and pump installation.");
        addTech("T11","Geeta Bai",      "9111100011", "Anandpur", Trade.FARMER,
                25, 450, 4.7, 130, "Paddy, wheat and vegetable cultivation. Organic methods.");

        // sample requests
        requests.add(new ServiceRequest("REQ-901", "C1", "Ramesh Kumar",
                Trade.PLUMBER, "Kitchen tap leaking",
                "The tap under the kitchen sink drips constantly. Need replacement.",
                "Anandpur", 400, LocalDate.now().minusDays(1)));
        requests.add(new ServiceRequest("REQ-902", "C2", "Lakshmi Devi",
                Trade.ELECTRICIAN, "New fan in veranda",
                "Install one ceiling fan with regulator in the front veranda.",
                "Anandpur", 350, LocalDate.now().minusDays(2)));
        requests.add(new ServiceRequest("REQ-903", "C3", "Sunita Patel",
                Trade.CARPENTER, "Broken door frame",
                "Main door frame cracked after rains. Needs reinforcement.",
                "Khairpur", 1200, LocalDate.now().minusDays(3)));

        // sample barters
        barters.add(new BarterOffer("BAR-701", "T2", "Suresh Yadav", "Anandpur",
                Trade.ELECTRICIAN, Trade.PLUMBER,
                "Will do full wiring of your workshop if you fix my bathroom plumbing.",
                LocalDate.now().minusDays(1)));
        barters.add(new BarterOffer("BAR-702", "T11", "Geeta Bai", "Anandpur",
                Trade.FARMER, Trade.MECHANIC,
                "One day of help in my paddy field for tuning my tractor engine.",
                LocalDate.now().minusDays(4)));
        barters.add(new BarterOffer("BAR-703", "T8", "Kavita Sharma", "Khairpur",
                Trade.TAILOR, Trade.CARPENTER,
                "Stitch 5 school uniforms in exchange for a new wooden cupboard.",
                LocalDate.now().minusDays(2)));
    }

    private void addTech(String id, String name, String phone, String village, Trade trade,
                         int years, int rate, double rating, int jobs, String bio) {
        users.put(id, new Technician(id, name, phone, village, "pass",
                trade, years, rate, rating, jobs, bio));
    }
}
