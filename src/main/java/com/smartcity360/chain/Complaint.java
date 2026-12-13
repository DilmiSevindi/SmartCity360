package com.smartcity360.chain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The request object that travels along the chain. It also records an audit
 * trail, which is how we regain the traceability that the pattern otherwise
 * makes harder (the sender never knows who will handle the request).
 */
public class Complaint {

    private final int id;
    private final String resident;
    private final String description;
    private final Severity severity;
    private final List<String> trail = new ArrayList<>();
    private String resolvedBy;

    public Complaint(int id, String resident, String description, Severity severity) {
        this.id = id;
        this.resident = resident;
        this.description = description;
        this.severity = severity;
    }

    public int getId() {
        return id;
    }

    public String getResident() {
        return resident;
    }

    public String getDescription() {
        return description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public boolean isResolved() {
        return resolvedBy != null;
    }

    public String getResolvedBy() {
        return resolvedBy;
    }

    public List<String> getTrail() {
        return Collections.unmodifiableList(trail);
    }

    void addTrace(String entry) {
        trail.add(entry);
    }

    void resolve(String role, String action) {
        this.resolvedBy = role;
        trail.add(role + ": RESOLVED - " + action);
    }
}
