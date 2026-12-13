package com.smartcity360.chain;

/** Final link: city managers can resolve everything up to CRITICAL. */
public class CityManagerHandler extends ComplaintHandler {

    @Override
    protected String role() {
        return "City Manager";
    }

    @Override
    protected Severity maxSeverity() {
        return Severity.CRITICAL;
    }

    @Override
    protected String resolution(Complaint complaint) {
        return "emergency response authorised and budget released";
    }
}
