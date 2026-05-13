package com.fruitbox.fruit.util;

public class Constants {
    
    // API Endpoints
    public static final String API_BASE_URL = "/api/v1";
    public static final String AUTH_ENDPOINT = API_BASE_URL + "/auth";
    public static final String FRUIT_BOX_ENDPOINT = API_BASE_URL + "/fruit-boxes";
    public static final String SUBSCRIPTION_ENDPOINT = API_BASE_URL + "/subscriptions";
    public static final String ORDER_ENDPOINT = API_BASE_URL + "/orders";
    public static final String ADMIN_ENDPOINT = API_BASE_URL + "/admin";
    
    // Cache Keys
    public static final String CACHE_FRUIT_BOXES = "fruit_boxes";
    public static final String CACHE_FRUIT_BOX_PREFIX = "fruit_box:";
    public static final String CACHE_SUBSCRIPTIONS_PREFIX = "subscriptions:";
    
    // Default Values
    public static final int PAGE_SIZE_DEFAULT = 20;
    public static final int PAGE_NUMBER_DEFAULT = 0;
    
    // Notification Types
    public static final String NOTIFICATION_SUBSCRIPTION_EXPIRY = "SUBSCRIPTION_EXPIRY";
    public static final String NOTIFICATION_ORDER_PLACED = "ORDER_PLACED";
    public static final String NOTIFICATION_DELIVERY_CONFIRMED = "DELIVERY_CONFIRMED";
    
    // Order Prefix
    public static final String ORDER_NUMBER_PREFIX = "ORD";
    
    // Date Format
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
}
