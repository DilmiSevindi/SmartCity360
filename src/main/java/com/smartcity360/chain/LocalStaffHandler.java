package com.smartcity360.chain;

/** First link: local staff resolve routine (LOW) complaints. */
public class LocalStaffHandler extends ComplaintHandler {

    @Override
    protected String role() {
        return "Local Staff";
    }

    @Override
    protected Severity maxSeverity() {
        return Severity.LOW;
    }

    @Override
    protected String resolution(Complaint complaint) {
        return "ticket closed after routine field visit";
    }
}
