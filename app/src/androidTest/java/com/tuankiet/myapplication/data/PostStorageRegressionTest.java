package com.tuankiet.myapplication.data;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.tuankiet.myapplication.model.Post;
import com.tuankiet.myapplication.model.WebImageOption;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class PostStorageRegressionTest {
    @Test
    public void insertAndUpdatePreserveDraftAndChannelStateWithoutChangingCreationTime() {
        DatabaseHelper database = DatabaseHelper.getInstance(ApplicationProvider.getApplicationContext());
        Post post = new Post();
        post.setTopic("Storage regression " + UUID.randomUUID());
        post.setTone("Chuyên gia");
        post.setCreatedAt(123456789L);
        post.setTargetFacebook(true);
        post.setContentFacebook("Facebook draft");
        post.setContentThreads("Threads draft");
        post.setContentLinkedIn("Legacy content");
        post.setImagePrompt("Coffee shop");
        post.setImageVariantIndex(2);
        WebImageOption image = new WebImageOption();
        image.localUri = "file:///storage-regression.jpg";
        image.sourceUrl = "https://example.com/photo";
        image.license = "cc0";
        post.setImageUrl(image.localUri);
        post.setImageOptions(Collections.singletonList(image));

        long id = database.insertPost(post);
        assertTrue(id > 0);
        try {
            Post draft = database.getPostById(id);
            assertNotNull(draft);
            assertEquals(post.getTopic(), draft.getTopic());
            assertEquals("Chuyên gia", draft.getTone());
            assertEquals("Facebook draft", draft.getContentFacebook());
            assertEquals("Threads draft", draft.getContentThreads());
            assertEquals("Legacy content", draft.getContentLinkedIn());
            assertEquals(Post.STATUS_DRAFT, draft.getStatus());
            assertEquals(123456789L, draft.getCreatedAt());
            assertTrue(draft.isTargetFacebook());
            assertFalse(draft.isTargetThreads());
            assertEquals("Coffee shop", draft.getImagePrompt());
            assertEquals(2, draft.getImageVariantIndex());
            assertNotNull(draft.getSelectedWebImage());
            assertEquals(image.sourceUrl, draft.getSelectedWebImage().sourceUrl);
            assertEquals("cc0", draft.getSelectedWebImage().license);

            draft.setCreatedAt(999L);
            draft.setTopic("Updated storage regression");
            draft.setContentFacebook("Updated Facebook");
            draft.setContentThreads("Updated Threads");
            draft.setTargetThreads(true);
            draft.setTargetLinkedIn(true);
            draft.setStatus(Post.STATUS_FAILED);
            draft.setIdempotencyKey("storage-" + UUID.randomUUID());
            draft.setPublishedFacebook(true);
            draft.setFbChannelStatus(Post.STATUS_PUBLISHED);
            draft.setThreadsChannelStatus(Post.STATUS_FAILED);
            draft.setFbPostId("fb-storage-test");
            draft.setThreadsPostId("threads-storage-test");
            draft.setFbPostUrl("https://example.com/facebook");
            draft.setThreadsPostUrl("https://example.com/threads");
            draft.setFbError("Facebook diagnostic");
            draft.setThreadsError("Threads diagnostic");
            draft.setPublishError("Partial publication");
            draft.setRetryCount(2);
            draft.setReachCount(123);
            draft.setLikeCount(12);
            draft.setCommentCount(3);
            draft.setShareCount(4);
            database.updatePost(draft);

            Post updated = database.getPostByIdempotencyKey(draft.getIdempotencyKey());
            assertNotNull(updated);
            assertEquals(id, updated.getId());
            assertEquals(123456789L, updated.getCreatedAt());
            assertEquals("Updated storage regression", updated.getTopic());
            assertEquals("Updated Facebook", updated.getContentFacebook());
            assertEquals("Updated Threads", updated.getContentThreads());
            assertTrue(updated.isTargetFacebook());
            assertTrue(updated.isTargetThreads());
            assertTrue(updated.isTargetLinkedIn());
            assertTrue(updated.isPublishedFacebook());
            assertFalse(updated.isPublishedThreads());
            assertEquals(Post.STATUS_FAILED, updated.getStatus());
            assertEquals(Post.STATUS_PUBLISHED, updated.getFbChannelStatus());
            assertEquals(Post.STATUS_FAILED, updated.getThreadsChannelStatus());
            assertEquals("fb-storage-test", updated.getFbPostId());
            assertEquals("threads-storage-test", updated.getThreadsPostId());
            assertEquals("https://example.com/facebook", updated.getFbPostUrl());
            assertEquals("https://example.com/threads", updated.getThreadsPostUrl());
            assertEquals("Facebook diagnostic", updated.getFbError());
            assertEquals("Threads diagnostic", updated.getThreadsError());
            assertEquals("Partial publication", updated.getPublishError());
            assertEquals(2, updated.getRetryCount());
            assertEquals(123, updated.getReachCount());
            assertEquals(12, updated.getLikeCount());
            assertEquals(3, updated.getCommentCount());
            assertEquals(4, updated.getShareCount());
            assertEquals(image.localUri, updated.getImageUrl());
            assertEquals("cc0", updated.getSelectedWebImage().license);
        } finally {
            database.deletePost(id);
        }
    }
}
