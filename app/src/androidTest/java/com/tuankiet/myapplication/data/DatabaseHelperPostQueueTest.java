package com.tuankiet.myapplication.data;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.tuankiet.myapplication.model.Post;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperPostQueueTest {

    private DatabaseHelper dbHelper;
    private Context context;
    private String databaseName;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        databaseName = "post-queue-test-" + UUID.randomUUID() + ".db";
        Context isolated = new ContextWrapper(context) {
            @Override
            public java.io.File getDatabasePath(String name) {
                return context.getDatabasePath(databaseName);
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory) {
                return context.openOrCreateDatabase(databaseName, mode, factory);
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(String name, int mode, SQLiteDatabase.CursorFactory factory,
                                                       DatabaseErrorHandler errorHandler) {
                return context.openOrCreateDatabase(databaseName, mode, factory, errorHandler);
            }
        };
        dbHelper = new DatabaseHelper(isolated);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(databaseName);
    }

    @Test
    public void testInsertAndGetPendingPosts() {
        String testKey = "idempotency-" + UUID.randomUUID().toString();
        Post post = new Post();
        post.setTopic("Test F5 Offline Queue Post");
        post.setTone("Chuyên gia");
        post.setContentFacebook("Nội dung bài viết Facebook F5");
        post.setContentThreads("Nội dung bài viết Threads F5");
        post.setStatus(Post.STATUS_PENDING);
        post.setTargetFacebook(true);
        post.setTargetThreads(true);
        post.setIdempotencyKey(testKey);

        long id = dbHelper.insertPost(post);
        assertTrue(id > 0);

        List<Post> pendingPosts = dbHelper.getPendingPosts();
        assertNotNull(pendingPosts);
        boolean found = false;
        for (Post p : pendingPosts) {
            if (testKey.equals(p.getIdempotencyKey())) {
                found = true;
                assertEquals(Post.STATUS_PENDING, p.getStatus());
                assertEquals("Test F5 Offline Queue Post", p.getTopic());
                break;
            }
        }
        assertTrue("Post must be found in pending queue", found);
    }

    @Test
    public void testGetPostByIdempotencyKeyAndPostUpdate() {
        String testKey = "idempotency-unique-" + UUID.randomUUID().toString();
        Post post = new Post();
        post.setTopic("Test Idempotency Key Search");
        post.setStatus(Post.STATUS_PENDING);
        post.setIdempotencyKey(testKey);

        long id = dbHelper.insertPost(post);
        assertTrue(id > 0);

        Post retrieved = dbHelper.getPostByIdempotencyKey(testKey);
        assertNotNull("Post should be retrieved by idempotency key", retrieved);
        assertEquals(testKey, retrieved.getIdempotencyKey());

        // Update post with published state and permalink
        retrieved.setStatus(Post.STATUS_PUBLISHED);
        retrieved.setFbPostUrl("https://facebook.com/socialai/posts/999888");
        retrieved.setThreadsPostUrl("https://www.threads.net/@user/post/888777");
        retrieved.setPublishedFacebook(true);
        retrieved.setPublishedThreads(true);
        retrieved.setRetryCount(2);

        dbHelper.updatePost(retrieved);

        Post updated = dbHelper.getPostById(retrieved.getId());
        assertNotNull(updated);
        assertEquals(Post.STATUS_PUBLISHED, updated.getStatus());
        assertEquals("https://facebook.com/socialai/posts/999888", updated.getFbPostUrl());
        assertEquals("https://www.threads.net/@user/post/888777", updated.getThreadsPostUrl());
        assertTrue(updated.isPublishedFacebook());
        assertTrue(updated.isPublishedThreads());
        assertEquals(2, updated.getRetryCount());
    }

    @Test
    public void testDeletePostAndFindThreadsContentByTitle() {
        String topic = "Threads Context & Delete Draft " + UUID.randomUUID();
        Post draft = new Post();
        draft.setTopic(topic);
        draft.setStatus(Post.STATUS_DRAFT);
        draft.setTargetFacebook(false);
        draft.setTargetThreads(true);
        draft.setContentFacebook("");
        draft.setContentThreads("Nội dung bài đăng chỉ dành riêng cho Threads <= 500 ký tự.");

        long postId = dbHelper.insertPost(draft);
        assertTrue(postId > 0);

        String resolvedThreadsContent = dbHelper.findPostContentByTitle(topic);
        assertEquals("Nội dung bài đăng chỉ dành riêng cho Threads <= 500 ký tự.", resolvedThreadsContent);

        assertTrue(dbHelper.deletePost(String.valueOf(postId)));
        org.junit.Assert.assertNull(dbHelper.getPostById(postId));
        org.junit.Assert.assertFalse(dbHelper.deletePost(String.valueOf(postId)));
    }

    @Test
    public void testParseLlmAnalysisJson_respectsEnglishLocalizedContext() {
        android.content.res.Configuration enConfig =
                new android.content.res.Configuration(context.getResources().getConfiguration());
        enConfig.setLocale(java.util.Locale.ENGLISH);
        Context enContext = context.createConfigurationContext(enConfig);

        // Fallback when rawResponse is null/invalid must produce English suggestedReply, not Vietnamese
        com.tuankiet.myapplication.agent.CommentSafetyPolicy.CommentAnalysis praise =
                com.tuankiet.myapplication.agent.CommentSafetyPolicy.parseLlmAnalysisJson(
                        enContext,
                        null,
                        com.tuankiet.myapplication.model.SocialPlatform.FACEBOOK,
                        "AI Trends 2026",
                        "Post content",
                        "Sarah",
                        "Very helpful post, thank you!"
                );
        assertNotNull(praise.suggestedReply);
        assertTrue("Expected English reply, got: " + praise.suggestedReply,
                praise.suggestedReply.contains("Thank you"));

        // PII guardrail with missing LLM reply must produce English PII-safe draft & English warning
        String llmNoReply = "{\"category\":\"PRAISE\",\"is_faq\":false,\"has_personal_info\":false,\"confidence\":0.95,\"suggested_reply\":null}";
        com.tuankiet.myapplication.agent.CommentSafetyPolicy.CommentAnalysis piiGuarded =
                com.tuankiet.myapplication.agent.CommentSafetyPolicy.parseLlmAnalysisJson(
                        enContext,
                        llmNoReply,
                        com.tuankiet.myapplication.model.SocialPlatform.THREADS,
                        "AI Trends 2026",
                        "Post content",
                        "@alex",
                        "Great post, contact me at alex@example.com!"
                );
        assertTrue(piiGuarded.hasPersonalInfo);
        assertNotNull(piiGuarded.suggestedReply);
        assertTrue("Expected English PII-safe draft, got: " + piiGuarded.suggestedReply,
                piiGuarded.suggestedReply.contains("direct message"));
        assertNotNull(piiGuarded.riskWarning);
        assertTrue("Expected English risk warning, got: " + piiGuarded.riskWarning,
                piiGuarded.riskWarning.contains("PRIVACY WARNING"));
    }
}
