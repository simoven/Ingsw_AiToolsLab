package org.example.instagram.model;

/**
 * A photo post with its like count and whether the viewing user has liked it.
 *
 * @param id               database identifier
 * @param author           username of the publisher
 * @param imageFileName    name of the stored image inside the uploads directory
 * @param likeCount        total number of likes
 * @param likedByViewer    whether the user the post is shown to has liked it
 */
public record Post(long id, String author, String imageFileName, int likeCount, boolean likedByViewer) {
}
