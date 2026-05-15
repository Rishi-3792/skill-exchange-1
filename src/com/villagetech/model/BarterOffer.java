package com.villagetech.model;

import java.time.LocalDate;

/** A skill-for-skill barter offer. */
public class BarterOffer {

    private final String    id;
    private final String    posterId;
    private final String    posterName;
    private final String    village;
    private final Trade     offering;   // what I can do
    private final Trade     wanting;    // what I need
    private final String    details;
    private final LocalDate postedOn;
    private       boolean   matched;

    public BarterOffer(String id, String posterId, String posterName, String village,
                       Trade offering, Trade wanting, String details, LocalDate postedOn) {
        this.id         = id;
        this.posterId   = posterId;
        this.posterName = posterName;
        this.village    = village;
        this.offering   = offering;
        this.wanting    = wanting;
        this.details    = details;
        this.postedOn   = postedOn;
    }

    public String    id()         { return id; }
    public String    posterId()   { return posterId; }
    public String    posterName() { return posterName; }
    public String    village()    { return village; }
    public Trade     offering()   { return offering; }
    public Trade     wanting()    { return wanting; }
    public String    details()    { return details; }
    public LocalDate postedOn()   { return postedOn; }
    public boolean   matched()    { return matched; }

    public void markMatched() { this.matched = true; }
}
