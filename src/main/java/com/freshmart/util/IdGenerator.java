package com.freshmart.util;

/** Simple sequential ID generator for every entity created at runtime. */
public final class IdGenerator {

    private static int productSeq = 0;
    private static int customerSeq = 0;
    private static int orderSeq = 0;
    private static int invoiceSeq = 0;

    private IdGenerator() {
    }

    public static synchronized String nextProductId() {
        return String.format("P%03d", ++productSeq);
    }

    public static synchronized String nextCustomerId() {
        return String.format("C%03d", ++customerSeq);
    }

    public static synchronized String nextOrderId() {
        return String.format("O%04d", ++orderSeq);
    }

    public static synchronized String nextInvoiceId() {
        return String.format("INV%04d", ++invoiceSeq);
    }
}
