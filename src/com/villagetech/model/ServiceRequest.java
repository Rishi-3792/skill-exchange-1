package com.villagetech.model;

import java.time.LocalDate;

/** A job posted by a customer for a specific trade. */
public class ServiceRequest {

    public enum Status { OPEN, ASSIGNED, DONE }

    private final String    id;
    private final String    customerId;
    private final String    customerName;
    private final Trade     trade;
    private final String    title;
    private final String    description;
    private final String    village;
    private final int       budgetRupees;
    private final LocalDate postedOn;
    private       Status    status;
    private       String    assignedTechId;

    public ServiceRequest(String id, String customerId, String customerName,
                          Trade trade, String title, String description,
                          String village, int budgetRupees, LocalDate postedOn) {
        this.id           = id;
        this.customerId   = customerId;
        this.customerName = customerName;
        this.trade        = trade;
        this.title        = title;
        this.description  = description;
        this.village      = village;
        this.budgetRupees = budgetRupees;
        this.postedOn     = postedOn;
        this.status       = Status.OPEN;
    }

    public String    id()             { return id; }
    public String    customerId()     { return customerId; }
    public String    customerName()   { return customerName; }
    public Trade     trade()          { return trade; }
    public String    title()          { return title; }
    public String    description()    { return description; }
    public String    village()        { return village; }
    public int       budgetRupees()   { return budgetRupees; }
    public LocalDate postedOn()       { return postedOn; }
    public Status    status()         { return status; }
    public String    assignedTechId() { return assignedTechId; }

    public void assignTo(String techId) {
        this.assignedTechId = techId;
        this.status = Status.ASSIGNED;
    }

    public void markDone() { this.status = Status.DONE; }
}
