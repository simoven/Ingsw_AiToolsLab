package org.example.instagram.service;

import org.example.instagram.model.Post;
import org.example.instagram.model.UserSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostServiceTest {

    @TempDir
    Path tempDir;

    private AppServices services;
    private Path photo;

    @BeforeEach
    void setUp() throws Exception {
        services = AppServices.create(tempDir);
        services.auth().signUp("alice", "secret1");
        services.auth().signUp("bob", "secret1");
        services.auth().signUp("carol", "secret1");
        photo = tempDir.resolve("photo.JPG");
        Files.write(photo, new byte[]{1, 2, 3});
    }

    @Test
    void feedContainsOnlyPostsOfFollowedUsersNewestFirst() {
        Post bobPost = services.posts().createPost("bob", photo);
        Post carolPost = services.posts().createPost("carol", photo);
        services.posts().createPost("alice", photo);
        services.users().follow("alice", "bob");

        List<Post> feed = services.posts().feedFor("alice");

        assertEquals(1, feed.size());
        assertEquals(bobPost.id(), feed.get(0).id());
        assertFalse(feed.stream().anyMatch(p -> p.id() == carolPost.id()));
    }

    @Test
    void unfollowRemovesPostsFromFeed() {
        services.posts().createPost("bob", photo);
        services.users().follow("alice", "bob");
        assertEquals(1, services.posts().feedFor("alice").size());

        services.users().unfollow("alice", "bob");

        assertTrue(services.posts().feedFor("alice").isEmpty());
    }

    @Test
    void likesAreCountedOncePerUserAndReflectedInFeed() {
        Post post = services.posts().createPost("bob", photo);
        services.users().follow("alice", "bob");
        services.users().follow("carol", "bob");

        services.posts().setLiked(post.id(), "alice", true);
        services.posts().setLiked(post.id(), "alice", true);
        services.posts().setLiked(post.id(), "carol", true);

        Post seenByAlice = services.posts().feedFor("alice").get(0);
        assertEquals(2, seenByAlice.likeCount());
        assertTrue(seenByAlice.likedByViewer());
        assertTrue(services.posts().feedFor("carol").get(0).likedByViewer());

        services.posts().setLiked(post.id(), "alice", false);
        Post afterUnlike = services.posts().feedFor("alice").get(0);
        assertEquals(1, afterUnlike.likeCount());
        assertFalse(afterUnlike.likedByViewer());
    }

    @Test
    void profilePostsShowOnlyThatAuthor() {
        services.posts().createPost("alice", photo);
        services.posts().createPost("alice", photo);
        services.posts().createPost("bob", photo);

        assertEquals(2, services.posts().postsBy("alice", "bob").size());
        assertEquals(1, services.posts().postsBy("bob", "bob").size());
    }

    @Test
    void createPostCopiesImageIntoUploadsFolder() {
        Post post = services.posts().createPost("alice", photo);

        Path stored = services.posts().imagePath(post);
        assertTrue(Files.isRegularFile(stored));
        assertTrue(stored.getFileName().toString().endsWith(".jpg"));
    }

    @Test
    void createPostRejectsNonImagesAndMissingFiles() throws Exception {
        Path text = tempDir.resolve("notes.txt");
        Files.writeString(text, "hello");

        assertThrows(IllegalArgumentException.class, () -> services.posts().createPost("alice", text));
        assertThrows(IllegalArgumentException.class,
                () -> services.posts().createPost("alice", tempDir.resolve("missing.png")));
        assertThrows(IllegalArgumentException.class, () -> services.posts().createPost("alice", null));
    }

    @Test
    void discoverFlagsUsersFollowedByViewer() {
        services.users().follow("alice", "carol");

        List<UserSummary> users = services.users().discover("alice");

        assertEquals(List.of(
                new UserSummary("bob", false),
                new UserSummary("carol", true)), users);
    }

    @Test
    void followersAndFollowingAreListed() {
        services.users().follow("alice", "bob");
        services.users().follow("carol", "bob");

        assertEquals(List.of("alice", "carol"), services.users().followersOf("bob"));
        assertEquals(List.of("bob"), services.users().followingOf("alice"));
    }

    @Test
    void cannotFollowYourself() {
        assertThrows(IllegalArgumentException.class, () -> services.users().follow("alice", "alice"));
    }
}
