package com.novel.common;

public class Constants {
    public static final String JWT_HEADER = "Authorization";
    public static final String JWT_PREFIX = "Bearer ";

    public static final int PAGE_SIZE = 20;

    public static final String ADMIN_USERNAME = "admin";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_AUTHOR = "AUTHOR";
    public static final String ROLE_USER = "USER";

    public static final int ROLE_CODE_USER = 0;
    public static final int ROLE_CODE_AUTHOR = 1;
    public static final int ROLE_CODE_ADMIN = 2;

    public static final String TARGET_TYPE_NOVEL = "NOVEL";
    public static final String TARGET_TYPE_CHAPTER = "CHAPTER";
    public static final String TARGET_TYPE_AUTHOR_APPLY = "AUTHOR_APPLY";

    public static final int REVIEW_PASS = 1;
    public static final int REVIEW_REJECT = 2;
}