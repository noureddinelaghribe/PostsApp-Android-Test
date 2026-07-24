package com.example.postsapp;

import static org.junit.Assert.assertEquals;

import com.example.postsapp.model.Post;

import org.junit.Test;

import java.lang.reflect.Field;

/**
 * Minimal unit test verifying Post fields are correctly set via reflection,
 * since Post has no public constructor with args (it mirrors the Gson model).
 */
public class PostModelTest {

    @Test
    public void post_fieldsAreAccessibleThroughGetters() throws Exception {
        Post post = new Post();

        setField(post, "id", 1);
        setField(post, "userId", 10);
        setField(post, "title", "Sample title");
        setField(post, "body", "Sample body");

        assertEquals(1, post.getId());
        assertEquals(10, post.getUserId());
        assertEquals("Sample title", post.getTitle());
        assertEquals("Sample body", post.getBody());
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
