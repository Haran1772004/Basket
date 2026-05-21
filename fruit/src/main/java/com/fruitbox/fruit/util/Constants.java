package com.fruitbox.fruit.util;

/**
 * Application-wide Constants
 * 
 * Centralized location for all magic strings and numbers used throughout the application
 */
public final class Constants {

    // ==================== API Endpoints ====================
    public static final String API_BASE_URL = "/api/v1";
    public static final String AUTH_ENDPOINT = API_BASE_URL + "/auth";
    public static final String FRUIT_BOX_ENDPOINT = API_BASE_URL + "/fruit-boxes";
    public static final String SUBSCRIPTION_ENDPOINT = API_BASE_URL + "/subscriptions";
    public static final String ORDER_ENDPOINT = API_BASE_URL + "/orders";
    public static final String ADMIN_ENDPOINT = API_BASE_URL + "/admin";

    // ==================== Roles ====================
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    // ==================== Subscription Types ====================
    public static final String SUBSCRIPTION_DAILY = "DAILY";
    public static final String SUBSCRIPTION_WEEKLY = "WEEKLY";
    public static final String SUBSCRIPTION_MONTHLY = "MONTHLY";

    // ==================== Subscription Status ====================
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_PAUSED = "PAUSED";
    public static final String STATUS_EXPIRED = "EXPIRED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // ==================== Order Status ====================
    public static final String ORDER_PENDING = "PENDING";
    public static final String ORDER_CONFIRMED = "CONFIRMED";
    public static final String ORDER_DELIVERED = "DELIVERED";
    public static final String ORDER_CANCELLED = "CANCELLED";

    // ==================== Payment Status ====================
    public static final String PAYMENT_UNPAID = "UNPAID";
    public static final String PAYMENT_PAID = "PAID";
    public static final String PAYMENT_PARTIAL = "PARTIAL";

    public static final String PAYMENT_METHOD_CASH = "CASH";
    public static final String PAYMENT_METHOD_ONLINE = "ONLINE";
    public static final String PAYMENT_METHOD_UPI = "UPI";

    public static final String PAYMENT_PENDING = "PENDING";
    public static final String PAYMENT_COMPLETED = "COMPLETED";
    public static final String PAYMENT_FAILED = "FAILED";

    // ==================== Notification Types ====================
    public static final String NOTIFICATION_ORDER = "ORDER";
    public static final String NOTIFICATION_EXPIRY = "EXPIRY";
    public static final String NOTIFICATION_REPORT = "REPORT";
    public static final String NOTIFICATION_PAYMENT = "PAYMENT";

    public static final String NOTIFICATION_SUBSCRIPTION_EXPIRY = "SUBSCRIPTION_EXPIRY";
    public static final String NOTIFICATION_ORDER_PLACED = "ORDER_PLACED";
    public static final String NOTIFICATION_DELIVERY_CONFIRMED = "DELIVERY_CONFIRMED";

    // ==================== Report Status ====================
    public static final String REPORT_GENERATED = "GENERATED";
    public static final String REPORT_DOWNLOADED = "DOWNLOADED";
    public static final String REPORT_ARCHIVED = "ARCHIVED";

    // ==================== Cache Names ====================
    public static final String CACHE_FRUIT_BOXES = "FRUIT_BOXES";
    public static final String CACHE_FRUIT_BOX_PREFIX = "fruit_box:";
    public static final String CACHE_SUBSCRIPTIONS = "SUBSCRIPTIONS";
    public static final String CACHE_SUBSCRIPTIONS_PREFIX = "subscriptions:";
    public static final String CACHE_USERS = "USERS";

    // ==================== API Messages ====================
    public static final String MSG_SUCCESS = "Request processed successfully";
    public static final String MSG_CREATED = "Resource created successfully";
    public static final String MSG_UPDATED = "Resource updated successfully";
    public static final String MSG_DELETED = "Resource deleted successfully";
    public static final String MSG_NOT_FOUND = "Resource not found";
    public static final String MSG_UNAUTHORIZED = "Unauthorized access";
    public static final String MSG_FORBIDDEN = "Access forbidden";
    public static final String MSG_INVALID_INPUT = "Invalid input provided";
    public static final String MSG_DUPLICATE_USER = "Email already registered";
    public static final String MSG_INVALID_CREDENTIALS = "Invalid email or password";
    public static final String MSG_SUBSCRIPTION_EXPIRED = "Subscription has expired";
    public static final String MSG_INVALID_SUBSCRIPTION = "Invalid subscription type";

    // ==================== Pagination ====================
    public static final int PAGE_SIZE_DEFAULT = 20;
    public static final int PAGE_NUMBER_DEFAULT = 0;
    public static final int PAGE_SIZE_MAX = 100;

    // ==================== Price Constants ====================
    public static final int MIN_PRICE_PAISE = 500;    // ₹5 minimum
    public static final int MAX_PRICE_PAISE = 10000;  // ₹100 maximum
    public static final int PRICE_DIVISOR = 100;      // To convert paise to rupees

    // ==================== Date Format ====================
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIME_FORMAT = "HH:mm";

    // ==================== Scheduler Cron Expressions ====================
    public static final String CRON_GENERATE_ORDERS = "0 0 * * * *";        // Every hour
    public static final String CRON_EXPIRY_CHECK = "0 0 9 * * *";            // 9:00 AM daily
    public static final String CRON_GENERATE_REPORT = "0 0 22 * * *";        // 10:00 PM daily
    public static final String CRON_SEND_NOTIFICATIONS = "0 */10 * * * *";   // Every 10 minutes

    // ==================== Regex Patterns ====================
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    public static final String PHONE_REGEX = "^[0-9]{10}$";
    public static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

    // ==================== File Paths ====================
    public static final String REPORTS_DIRECTORY = "reports/";
    public static final String REPORT_FILENAME_PATTERN = "delivery_report_%s.xlsx";

    // ==================== JWT ====================
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String JWT_CLAIM_TOKEN_TYPE = "tokenType";
    public static final String JWT_TOKEN_TYPE_ACCESS = "access";
    public static final String JWT_TOKEN_TYPE_REFRESH = "refresh";

    // ==================== Order Number Prefix ====================
    public static final String ORDER_NUMBER_PREFIX = "ORD";

    private Constants() {
        throw new AssertionError("Cannot instantiate Constants class");
    }
}
