package org.example.instagram.service;

import org.example.instagram.config.DataAccessException;
import org.example.instagram.model.Post;
import org.example.instagram.repository.PostRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Publishing photos, the feed, profile posts and likes.
 */
public class PostService {

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "bmp");

    private final PostRepository posts;
    private final Path uploadsDirectory;

    public PostService(PostRepository posts, Path uploadsDirectory) {
        this.posts = posts;
        this.uploadsDirectory = uploadsDirectory;
    }

    /**
     * Copies the chosen image into the uploads directory and records a new post for {@code author}.
     */
    public Post createPost(String author, Path imageFile) {
        if (imageFile == null || !Files.isRegularFile(imageFile)) {
            throw new IllegalArgumentException("Please choose an image file");
        }
        String extension = extensionOf(imageFile);
        if (!IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported image type. Use JPG, PNG, GIF or BMP");
        }
        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(uploadsDirectory);
            Files.copy(imageFile, uploadsDirectory.resolve(storedName));
        } catch (IOException e) {
            throw new DataAccessException("Cannot copy image into uploads folder", e);
        }
        long id = posts.insert(author, storedName);
        return new Post(id, author, storedName, 0, false);
    }

    public List<Post> feedFor(String viewer) {
        return posts.findFeed(viewer);
    }

    public List<Post> postsBy(String author, String viewer) {
        return posts.findByAuthor(author, viewer);
    }

    public void setLiked(long postId, String viewer, boolean liked) {
        if (liked) {
            posts.like(postId, viewer);
        } else {
            posts.unlike(postId, viewer);
        }
    }

    public Path imagePath(Post post) {
        return uploadsDirectory.resolve(post.imageFileName());
    }

    private static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
