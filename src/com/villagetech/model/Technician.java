package com.villagetech.model;

/** A skilled worker listed on the platform. */
public class Technician extends User {

    private final Trade trade;
    private final int   yearsExperience;
    private final int   dayRateRupees;
    private final double rating;      // 0..5
    private final int    jobsDone;
    private final String bio;

    public Technician(String id, String name, String phone, String village,
                      String password, Trade trade, int yearsExperience,
                      int dayRateRupees, double rating, int jobsDone, String bio) {
        super(id, name, phone, village, password, Role.TECHNICIAN);
        this.trade           = trade;
        this.yearsExperience = yearsExperience;
        this.dayRateRupees   = dayRateRupees;
        this.rating          = rating;
        this.jobsDone        = jobsDone;
        this.bio             = bio;
    }

    public Trade  trade()            { return trade; }
    public int    yearsExperience()  { return yearsExperience; }
    public int    dayRateRupees()    { return dayRateRupees; }
    public double rating()           { return rating; }
    public int    jobsDone()         { return jobsDone; }
    public String bio()              { return bio; }
}
