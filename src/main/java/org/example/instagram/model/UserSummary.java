package org.example.instagram.model;

/**
 * A user as listed in the explore page, with the viewer's follow status.
 */
public record UserSummary(String username, boolean followedByViewer) {
}
