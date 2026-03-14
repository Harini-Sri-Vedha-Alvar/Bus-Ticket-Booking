package com.ticketsystem.util;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static final AtomicInteger userCounter     = new AtomicInteger(1000);
    private static final AtomicInteger busCounter      = new AtomicInteger(100);
    private static final AtomicInteger routeCounter    = new AtomicInteger(200);
    private static final AtomicInteger stopCounter     = new AtomicInteger(300);
    private static final AtomicInteger vendorCounter   = new AtomicInteger(400);
    private static final AtomicInteger bookingCounter  = new AtomicInteger(500);
    private static final AtomicInteger orderCounter    = new AtomicInteger(600);
    private static final AtomicInteger itemCounter     = new AtomicInteger(700);

    public static String nextUserId()    { return "U" + userCounter.getAndIncrement(); }
    public static String nextBusId()     { return "B" + busCounter.getAndIncrement(); }
    public static String nextRouteId()   { return "R" + routeCounter.getAndIncrement(); }
    public static String nextStopId()    { return "S" + stopCounter.getAndIncrement(); }
    public static String nextVendorId()  { return "V" + vendorCounter.getAndIncrement(); }
    public static String nextBookingId() { return "BK" + bookingCounter.getAndIncrement(); }
    public static String nextOrderId()   { return "OR" + orderCounter.getAndIncrement(); }
    public static String nextItemId()    { return "I" + itemCounter.getAndIncrement(); }

    public static void setUserCounter(int val)    { userCounter.set(val); }
    public static void setBusCounter(int val)     { busCounter.set(val); }
    public static void setRouteCounter(int val)   { routeCounter.set(val); }
    public static void setStopCounter(int val)    { stopCounter.set(val); }
    public static void setVendorCounter(int val)  { vendorCounter.set(val); }
    public static void setBookingCounter(int val) { bookingCounter.set(val); }
    public static void setOrderCounter(int val)   { orderCounter.set(val); }
    public static void setItemCounter(int val)    { itemCounter.set(val); }
}
