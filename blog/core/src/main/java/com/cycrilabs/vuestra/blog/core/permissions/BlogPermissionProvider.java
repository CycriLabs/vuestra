package com.cycrilabs.vuestra.blog.core.permissions;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionProvider;
import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.blog.api.permissions.BlogPermissions;

@ApplicationScoped
class BlogPermissionProvider implements PermissionProvider {
    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
                new PermissionDefinition(BlogPermissions.POSTS_CREATE,
                        BlogPermissions.MODULE, "Write blog posts")
        );
    }
}
