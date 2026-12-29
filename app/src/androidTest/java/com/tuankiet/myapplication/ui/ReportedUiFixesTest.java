package com.tuankiet.myapplication.ui;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import com.tuankiet.myapplication.MainActivity;
import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.data.DatabaseHelper;
import com.tuankiet.myapplication.model.Post;
import com.tuankiet.myapplication.model.SocialPlatform;
import com.tuankiet.myapplication.ui.settings.ChannelDetailDialogFragment;
import org.junit.Test;
import java.util.UUID;
import static org.junit.Assert.*;

public class ReportedUiFixesTest {
    @Test public void savingDraftThenCreatingNewKeepsSavedPost() throws Exception {
        java.util.concurrent.atomic.AtomicLong savedId = new java.util.concurrent.atomic.AtomicLong();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                activity.navigateToTab(R.id.nav_create);
                activity.getSupportFragmentManager().executePendingTransactions();
                try {
                    androidx.fragment.app.Fragment create = null;
                    for (androidx.fragment.app.Fragment fragment : activity.getSupportFragmentManager().getFragments()) {
                        if (fragment instanceof com.tuankiet.myapplication.ui.create.CreatePostFragment) create = fragment;
                    }
                    assertNotNull(create);
                    Post post = new Post();
                    post.setTopic("Draft lifecycle " + UUID.randomUUID());
                    post.setContentFacebook("Saved draft body");
                    post.setTargetFacebook(true);
                    post.setStatus(Post.STATUS_DRAFT);
                    java.lang.reflect.Field field = create.getClass().getDeclaredField("currentPost");
                    field.setAccessible(true); field.set(create, post);
                    java.lang.reflect.Method bind = create.getClass().getDeclaredMethod("bindReviewData", Post.class);
                    bind.setAccessible(true); bind.invoke(create, post);
                    java.lang.reflect.Method step = create.getClass().getDeclaredMethod("goToStep", int.class);
                    step.setAccessible(true); step.invoke(create, 3);
                    activity.findViewById(R.id.btnSaveDraft).performClick();
                    savedId.set(post.getId());
                    assertTrue(post.getId() > 0);
                } catch (Exception error) { throw new AssertionError(error); }
            });
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.fix_new_post))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                    .perform(androidx.test.espresso.action.ViewActions.click());
            scenario.onActivity(activity -> {
                assertTrue(activity.findViewById(R.id.etTopic).isShown());
                assertEquals("", ((android.widget.EditText) activity.findViewById(R.id.etTopic)).getText().toString());
                Post saved = DatabaseHelper.getInstance(activity).getPostById(savedId.get());
                assertNotNull(saved);
                assertEquals("Saved draft body", saved.getContentFacebook());
                assertEquals(Post.STATUS_DRAFT, saved.getStatus());
            });
        } finally {
            if (savedId.get() > 0) DatabaseHelper.getInstance(ApplicationProvider.getApplicationContext()).deleteUnpublishedDraft(savedId.get());
        }
    }

    @Test public void draftDeleteMenuRequiresConfirmationAndRefreshesList() {
        DatabaseHelper db = DatabaseHelper.getInstance(ApplicationProvider.getApplicationContext());
        Post draft = new Post();
        draft.setTopic("Delete menu " + UUID.randomUUID());
        draft.setContentFacebook("Temporary UI test draft");
        draft.setTargetFacebook(true);
        draft.setStatus(Post.STATUS_DRAFT);
        draft.setId(db.insertPost(draft));
        java.util.concurrent.atomic.AtomicBoolean refreshed = new java.util.concurrent.atomic.AtomicBoolean();
        java.util.concurrent.atomic.AtomicReference<com.tuankiet.myapplication.ui.home.PostAdapter> adapter = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<androidx.recyclerview.widget.RecyclerView> listView = new java.util.concurrent.atomic.AtomicReference<>();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                androidx.recyclerview.widget.RecyclerView list = new androidx.recyclerview.widget.RecyclerView(activity);
                list.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(activity));
                com.tuankiet.myapplication.ui.home.PostAdapter rows = new com.tuankiet.myapplication.ui.home.PostAdapter();
                rows.setPosts(java.util.Collections.singletonList(draft));
                rows.setOnDraftDeleted(() -> refreshed.set(true));
                list.setAdapter(rows); adapter.set(rows); listView.set(list);
                new androidx.appcompat.app.AlertDialog.Builder(activity).setView(list)
                        .setNegativeButton(android.R.string.cancel, null).show();
            });
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            scenario.onActivity(activity -> listView.get().findViewById(R.id.btnDraftMenu).performClick());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.fix_delete_draft))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup())
                    .perform(androidx.test.espresso.action.ViewActions.click());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(android.R.id.button2))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            assertNotNull(db.getPostById(draft.getId()));
            assertFalse(refreshed.get());
            scenario.onActivity(activity -> listView.get().findViewById(R.id.btnDraftMenu).performClick());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.fix_delete_draft))
                    .inRoot(androidx.test.espresso.matcher.RootMatchers.isPlatformPopup())
                    .perform(androidx.test.espresso.action.ViewActions.click());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(android.R.id.button1))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            assertNull(db.getPostById(draft.getId()));
            assertTrue(refreshed.get());
            scenario.onActivity(activity -> assertEquals(0, adapter.get().getItemCount()));
        } finally { db.deleteUnpublishedDraft(draft.getId()); }
    }

    @Test public void deleteOnlyDraftAndKeepPublishedOrQueuedPosts() {
        Context app = ApplicationProvider.getApplicationContext();
        String name = "delete-draft-" + UUID.randomUUID() + ".db";
        Context isolated = new ContextWrapper(app) {
            @Override public java.io.File getDatabasePath(String ignored) { return app.getDatabasePath(name); }
            @Override public SQLiteDatabase openOrCreateDatabase(String ignored, int mode, SQLiteDatabase.CursorFactory factory) {
                return app.openOrCreateDatabase(name, mode, factory);
            }
            @Override public SQLiteDatabase openOrCreateDatabase(String ignored, int mode, SQLiteDatabase.CursorFactory factory, android.database.DatabaseErrorHandler error) {
                return app.openOrCreateDatabase(name, mode, factory, error);
            }
        };
        try (DatabaseHelper db = new DatabaseHelper(isolated)) {
            Post draft = new Post(); draft.setStatus(Post.STATUS_DRAFT);
            long draftId = db.insertPost(draft);
            Post queued = new Post(); queued.setStatus(Post.STATUS_PENDING);
            long queuedId = db.insertPost(queued);
            Post published = new Post(); published.setStatus(Post.STATUS_DRAFT); published.setPublishedFacebook(true);
            long publishedId = db.insertPost(published);
            assertFalse(db.deleteUnpublishedDraft(queuedId));
            assertFalse(db.deleteUnpublishedDraft(publishedId));
            assertTrue(db.deleteUnpublishedDraft(draftId));
            assertFalse(db.deleteUnpublishedDraft(draftId));
            assertNull(db.getPostById(draftId));
            assertNotNull(db.getPostById(queuedId));
            assertNotNull(db.getPostById(publishedId));
        } finally { app.deleteDatabase(name); }
    }

    @Test public void channelButtonsFitForBothLanguagesAndPlatforms() throws Exception {
        String original = ApplicationProvider.<Context>getApplicationContext().getResources().getConfiguration().getLocales().get(0).getLanguage();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            for (String language : new String[]{"vi", "en"}) {
                scenario.onActivity(activity -> androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                        androidx.core.os.LocaleListCompat.forLanguageTags(language)));
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                Thread.sleep(700);
                scenario.onActivity(activity -> assertEquals(language,
                        activity.getResources().getConfiguration().getLocales().get(0).getLanguage()));
                for (SocialPlatform platform : new SocialPlatform[]{SocialPlatform.FACEBOOK, SocialPlatform.THREADS}) {
                    scenario.onActivity(activity -> {
                        ChannelDetailDialogFragment sheet = ChannelDetailDialogFragment.newInstance(platform);
                        sheet.showNow(activity.getSupportFragmentManager(), "fix-channel");
                    });
                    InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                    Thread.sleep(400);
                    android.graphics.Bitmap image = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
                    if (image != null) {
                        java.io.File folder = new java.io.File(ApplicationProvider.<Context>getApplicationContext().getExternalFilesDir(null), "reported-fixes");
                        assertTrue(folder.isDirectory() || folder.mkdirs());
                        try (java.io.FileOutputStream out = new java.io.FileOutputStream(new java.io.File(folder, language + "-" + platform.name() + ".png"))) {
                            image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
                        }
                        image.recycle();
                    }
                    scenario.onActivity(activity -> {
                        ChannelDetailDialogFragment sheet = (ChannelDetailDialogFragment) activity.getSupportFragmentManager().findFragmentByTag("fix-channel");
                        android.view.View close = sheet.requireView().findViewById(R.id.btnDetailClose);
                        android.view.View disconnect = sheet.requireView().findViewById(R.id.btnDetailDisconnect);
                        android.graphics.Rect bounds = new android.graphics.Rect();
                        assertTrue(close.getGlobalVisibleRect(bounds));
                        assertTrue(bounds.height() >= close.getHeight() - 1);
                        assertTrue(disconnect.getGlobalVisibleRect(bounds));
                        for (int actionId : new int[]{R.id.btnDetailRefreshToken, R.id.btnDetailOAuth,
                                R.id.btnDetailDisconnect, R.id.btnDetailClose}) {
                            android.widget.TextView action = sheet.requireView().findViewById(actionId);
                            assertNotNull(action.getLayout());
                            assertEquals("Action label must fit without breaking words: " + action.getText(),
                                    1, action.getLayout().getLineCount());
                            assertEquals(action.getText().length(), action.getLayout().getLineEnd(0));
                            assertEquals(0, action.getLayout().getEllipsisCount(0));
                        }
                        assertTrue(sheet.requireView().getWidth() > activity.getResources().getDisplayMetrics().widthPixels * .65f);
                        sheet.dismissNow();
                    });
                }
            }
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                    androidx.core.os.LocaleListCompat.forLanguageTags(original)));
        }
    }
}
