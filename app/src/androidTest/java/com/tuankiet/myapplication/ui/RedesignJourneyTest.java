package com.tuankiet.myapplication.ui;

import android.graphics.Bitmap;
import android.view.View;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.tuankiet.myapplication.MainActivity;
import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.model.Post;
import com.tuankiet.myapplication.ui.create.CreatePostFragment;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/** Exercises actual routes with a review fixture held only in memory. */
@RunWith(AndroidJUnit4.class)
public class RedesignJourneyTest {
    private String previousLocale;
    private void ensureEvidenceLocale(ActivityScenario<MainActivity> scenario) {
        String target = InstrumentationRegistry.getArguments().getString("fixLocale");
        if (target == null) return;
        scenario.onActivity(activity -> androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(target)));
        java.util.concurrent.atomic.AtomicBoolean ready = new java.util.concurrent.atomic.AtomicBoolean();
        for (int attempt = 0; attempt < 30 && !ready.get(); attempt++) {
            scenario.onActivity(activity -> ready.set(target.equals(
                    activity.getResources().getConfiguration().getLocales().get(0).getLanguage())));
            if (!ready.get()) android.os.SystemClock.sleep(100);
        }
        assertTrue("Requested screenshot locale " + target, ready.get());
    }
    @org.junit.Before public void applyEvidenceLocale() {
        String requested = InstrumentationRegistry.getArguments().getString("fixLocale");
        if (requested == null) return;
        previousLocale = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                        androidx.core.os.LocaleListCompat.forLanguageTags(requested)));
    }
    @org.junit.After public void restoreEvidenceLocale() {
        if (previousLocale != null) InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                        androidx.core.os.LocaleListCompat.forLanguageTags(previousLocale)));
    }

    @Test public void homePublicationRequiresMethodAndFinalApproval() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            Post draft = new Post();
            draft.setTopic("Review before publishing");
            draft.setContentFacebook("A draft that must remain unsent until final approval.");
            draft.setTargetFacebook(true);
            draft.setStatus(Post.STATUS_DRAFT);
            draft.setUserApproved(true);
            scenario.onActivity(activity -> activity.choosePublicationMethod(draft));
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.btnOptQueue))
                    .check(androidx.test.espresso.assertion.ViewAssertions.matches(
                            androidx.test.espresso.matcher.ViewMatchers.isDisplayed()));
            assertFalse(draft.isUserApproved());
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            assertEquals(Post.STATUS_DRAFT, draft.getStatus());
            assertEquals(0, draft.getId());
        }
    }

    @Test public void replyDraftSurvivesRotationWithoutSending() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                activity.navigateToTab(R.id.nav_inbox);
                activity.getSupportFragmentManager().executePendingTransactions();
                androidx.fragment.app.Fragment inbox = null;
                for (androidx.fragment.app.Fragment fragment : activity.getSupportFragmentManager().getFragments()) {
                    if (fragment instanceof com.tuankiet.myapplication.ui.inbox.InboxFragment) inbox = fragment;
                }
                assertNotNull(inbox);
                com.tuankiet.myapplication.model.CommentItem item = new com.tuankiet.myapplication.model.CommentItem();
                item.setId(-94001);
                item.setPlatform(com.tuankiet.myapplication.model.SocialPlatform.FACEBOOK);
                item.setAuthorName("Người đọc kiểm thử");
                item.setContent("Bài viết hữu ích, cảm ơn bạn!");
                item.setCategory(com.tuankiet.myapplication.model.CommentItem.CATEGORY_PRAISE);
                com.tuankiet.myapplication.ui.inbox.CommentDetailSheet.newInstance(item)
                        .showNow(inbox.getChildFragmentManager(), "comment_detail");
            });
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.etReplyInput))
                    .perform(androidx.test.espresso.action.ViewActions.replaceText("Bản trả lời chưa gửi"));
            screenshot("20-reply-draft");
            scenario.recreate();
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.etReplyInput))
                    .check(androidx.test.espresso.assertion.ViewAssertions.matches(
                            androidx.test.espresso.matcher.ViewMatchers.withText("Bản trả lời chưa gửi")));
            screenshot("21-reply-recreated");
            androidx.test.espresso.Espresso.closeSoftKeyboard();
            androidx.test.espresso.Espresso.pressBack();
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.f6_discard_reply_keep))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.etReplyInput))
                    .check(androidx.test.espresso.assertion.ViewAssertions.matches(
                            androidx.test.espresso.matcher.ViewMatchers.withText("Bản trả lời chưa gửi")));
            androidx.test.espresso.Espresso.pressBack();
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.f6_discard_reply_confirm))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.etReplyInput))
                    .check(androidx.test.espresso.assertion.ViewAssertions.doesNotExist());
        }
    }

    @Test public void backAndUnsavedApiDraftSurviveRecreate() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                activity.navigateToTab(R.id.nav_create);
                activity.getSupportFragmentManager().executePendingTransactions();
                ((android.widget.EditText) activity.findViewById(R.id.etTopic)).setText("Unsaved brief");
            });
            scenario.recreate();
            scenario.onActivity(activity -> activity.getOnBackPressedDispatcher().onBackPressed());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withText(R.string.redesign_keep_editing))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            scenario.onActivity(activity -> {
                assertEquals("Unsaved brief", ((android.widget.EditText) activity.findViewById(R.id.etTopic)).getText().toString());
                activity.navigateToTab(R.id.nav_settings);
                activity.getSupportFragmentManager().executePendingTransactions();
                ((android.widget.EditText) activity.findViewById(R.id.etApiKey)).setText("unsaved-test-key");
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                assertEquals("unsaved-test-key", ((android.widget.EditText) activity.findViewById(R.id.etApiKey)).getText().toString());
                assertEquals(android.view.View.GONE, activity.findViewById(R.id.settingsIndex).getVisibility());
            });
        }
    }

    private void screenshot(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        Thread.sleep(300);
        Bitmap bitmap = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull(bitmap);
        File directory = new File(InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getExternalFilesDir(null), "redesign");
        assertTrue(directory.isDirectory() || directory.mkdirs());
        try (FileOutputStream out = new FileOutputStream(new File(directory, name + ".png"))) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out));
        }
        bitmap.recycle();
    }

    @Test public void mainRoutesAndReviewRemainAccessible() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            ensureEvidenceLocale(scenario);
            screenshot("01-home");
            int[] tabs = { R.id.nav_create, R.id.nav_inbox, R.id.nav_analytics, R.id.nav_settings };
            String[] names = { "02-create", "04-inbox", "05-analytics", "06-settings" };
            for (int i = 0; i < tabs.length; i++) {
                final int tab = tabs[i];
                scenario.onActivity(activity -> {
                    activity.navigateToTab(tab);
                    activity.getSupportFragmentManager().executePendingTransactions();
                });
                screenshot(names[i]);
            }
            scenario.onActivity(activity -> {
                for (int id : new int[]{ R.id.settingsSection0, R.id.settingsSection1,
                        R.id.settingsSection2, R.id.settingsSection3, R.id.advancedUsage })
                    assertEquals(View.VISIBLE, activity.findViewById(id).getVisibility());
                assertEquals(View.GONE, activity.findViewById(R.id.settingsIndex).getVisibility());
            });
            scenario.onActivity(activity -> {
                activity.navigateToTab(R.id.nav_create);
                activity.getSupportFragmentManager().executePendingTransactions();
                try {
                    CreatePostFragment create = null;
                    for (androidx.fragment.app.Fragment fragment : activity.getSupportFragmentManager().getFragments()) {
                        if (fragment instanceof CreatePostFragment) create = (CreatePostFragment) fragment;
                    }
                    assertNotNull(create);
                    Post post = new Post();
                    post.setTopic("Cà phê cuối tuần");
                    post.setContentFacebook("Cuối tuần này, mời bạn ghé quán thưởng thức một ly cà phê mới. Hương vị đậm đà, cân bằng và vừa đủ để cùng nhau thư giãn.");
                    post.setContentThreads("Một ly cà phê và cuộc trò chuyện cuối tuần. Bạn thích cà phê nóng hay lạnh?");
                    post.setTargetFacebook(true);
                    post.setTargetThreads(true);
                    post.setStatus(Post.STATUS_DRAFT);
                    post.setUserApproved(false);
                    Field field = CreatePostFragment.class.getDeclaredField("currentPost");
                    field.setAccessible(true);
                    field.set(create, post);
                    Method bind = CreatePostFragment.class.getDeclaredMethod("bindReviewData", Post.class);
                    bind.setAccessible(true);
                    bind.invoke(create, post);
                    Method step = CreatePostFragment.class.getDeclaredMethod("goToStep", int.class);
                    step.setAccessible(true);
                    step.invoke(create, 3);
                    assertTrue(activity.findViewById(R.id.etReviewContent).isShown());
                } catch (Exception error) { throw new AssertionError(error); }
            });
            screenshot("03-review-facebook");
            scenario.onActivity(activity -> ((com.google.android.material.tabs.TabLayout)
                    activity.findViewById(R.id.tabPlatformReview)).getTabAt(1).select());
            screenshot("13-review-threads");
            scenario.onActivity(activity -> activity.findViewById(R.id.btnPublishNow).performClick());
            screenshot("14-publish-methods");
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.btnOptQueue))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            screenshot("16-publish-confirm");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.onActivity(activity -> activity.findViewById(R.id.btnOpenAgentLogs).performClick());
            screenshot("15-logs");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.recreate();
            scenario.onActivity(activity -> assertTrue(activity.findViewById(R.id.etReviewContent).isShown()));
            screenshot("12-review-recreated");
            scenario.onActivity(activity -> {
                activity.navigateToTab(R.id.nav_home);
                activity.getSupportFragmentManager().executePendingTransactions();
                activity.findViewById(R.id.tvViewAll).performClick();
            });
            screenshot("17-posts");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.onActivity(activity -> activity.findViewById(R.id.rowDrafts).performClick());
            screenshot("22-drafts");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.onActivity(activity -> activity.findViewById(R.id.rowPublishQueue).performClick());
            screenshot("23-publish-queue");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.onActivity(activity -> activity.findViewById(R.id.cardFbChannel).performClick());
            screenshot("18-facebook-channel");
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK);
            scenario.onActivity(activity -> activity.findViewById(R.id.cardThreadsChannel).performClick());
            screenshot("19-threads-channel");
        }
    }
}
