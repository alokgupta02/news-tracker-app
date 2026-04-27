package com.example.newstracker.constant;

public final class AppConstants {

    private AppConstants() {}

    // API base paths
    public static final String REPORTERS_API_BASE_PATH  = "/api/v1/reporters";
    public static final String ARTICLES_API_BASE_PATH   = "/api/v1/articles";
    public static final String MEDIA_API_BASE_PATH      = "/api/v1/media";
    public static final String DASHBOARD_API_BASE_PATH  = "/api/v1/dashboard";

    // Not-found messages
    public static final String REPORTER_NOT_FOUND   = "Reporter not found with id: ";
    public static final String ARTICLE_NOT_FOUND    = "Article not found with id: ";
    public static final String MEDIA_FILE_NOT_FOUND = "MediaFile not found with id: ";

    // Duplicate messages
    public static final String REPORTER_DUPLICATE = "Reporter already exists with email: ";

    // Log messages
    public static final String LOG_REQUEST_RECEIVED = "Request received: ";
    public static final String LOG_ENTITY_SAVED     = "Entity saved with id: ";
    public static final String LOG_ENTITY_DELETED   = "Entity deleted with id: ";

    // Pagination defaults
    public static final int DEFAULT_PAGE_SIZE   = 10;
    public static final int DEFAULT_PAGE_NUMBER = 0;

    // File size limits (bytes)
    public static final long MAX_VIDEO_SIZE_BYTES = 100L * 1024 * 1024; // 100 MB
    public static final long MAX_FILE_SIZE_BYTES  = 5L  * 1024 * 1024;  // 5 MB
}
