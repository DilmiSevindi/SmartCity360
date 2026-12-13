package com.smartcity360.chain;

/** Second link: supervisors resolve MEDIUM complaints (and anything below). */
public class SupervisorHandler extends ComplaintHandler {

    @Override
    protected String role() {
        return "Supervisor";
    }

    @Override
    protected Severity maxSeverity() {
        return Severity.MEDIUM;
    }

    @Override
    protected String resolution(Complaint complaint) {
        return "repair crew scheduled within 48 hours";
    }
}
