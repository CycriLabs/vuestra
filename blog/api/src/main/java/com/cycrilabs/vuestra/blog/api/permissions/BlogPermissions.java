package com.cycrilabs.vuestra.blog.api.permissions;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Permissions of the blog module, granted through roles and checked with
 * {@code @RolesAllowed}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlogPermissions {
    public static final String MODULE = "blog";

    public static final String POSTS_CREATE = "posts.create";
}
