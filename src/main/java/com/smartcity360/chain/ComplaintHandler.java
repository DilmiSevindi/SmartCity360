package com.smartcity360.chain;

/**
 * Abstract handler (Chain of Responsibility pattern, Part C).
 * Each handler either resolves the complaint (if it is within its authority)
 * or passes it to the next handler. The sender only knows the first handler.
 */
public abstract class ComplaintHandler {

    private ComplaintHandler next;

    /** Sets the next handler and returns it so the chain can be built fluently. */
    public ComplaintHandler setNext(ComplaintHandler next) {
        this.next = next;
        return next;
    }

    /** @return true if some handler in the chain resolved the complaint. */
    public final boolean handle(Complaint complaint) {
        if (complaint.getSeverity().compareTo(maxSeverity()) <= 0) {
            complaint.resolve(role(), resolution(complaint));
            return true;
        }
        complaint.addTrace(role() + ": severity " + complaint.getSeverity()
                + " is beyond my authority - escalating");
        if (next != null) {
            return next.handle(complaint);
        }
        complaint.addTrace("END OF CHAIN: no handler could resolve this complaint");
        return false;
    }

    protected abstract String role();

    /** Highest severity this handler is allowed to resolve. */
    protected abstract Severity maxSeverity();

    protected abstract String resolution(Complaint complaint);
}
