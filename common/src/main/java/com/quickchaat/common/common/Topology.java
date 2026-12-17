package com.quickchaat.common.common;

public final class Topology {
    private Topology() {
    }

    public static final String EXCHANGE = "quickchaat.events";
    public static final String ORDER_CREATED = "order.created";
    public static final String INVENTORY_RESERVED = "inventory.reserved";
    public static final String INVENTORY_FAILED = "inventory.reservation-failed";
    public static final String PAYMENT_INITIATED = "payment.initiated";
    public static final String PAYMENT_SUCCESS = "payment.successful";
    public static final String PAYMENT_FAILED = "payment.failed";
    public static final String ORDER_CONFIRMED = "order.confirmed";
    public static final String ORDER_CANCELLED = "order.cancelled";
    public static final String ORDER_STATUS_CHANGED = "order.status-changed";
    public static final String ORDER_READY = "order.ready-for-pickup";
    public static final String DELIVERY_ASSIGNED = "delivery.assigned";
    public static final String ORDER_PICKED_UP = "delivery.picked-up";
    public static final String ORDER_DELIVERED = "delivery.delivered";
}
