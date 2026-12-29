package com.tuankiet.myapplication.worker;

import android.content.Context;
import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.data.SecurePreferenceManager;
import com.tuankiet.myapplication.util.NetworkUtils;
import com.tuankiet.myapplication.util.RealSocialPublisher;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * WorkManager Worker đồng bộ bình luận cho Hộp thư tương tác (Inbox - F6):
 * - Hỗ trợ đồng bộ ngầm định kỳ mỗi 15 phút (PeriodicWorkRequest).
 * - Hỗ trợ kích hoạt đồng bộ tức thì khi người dùng kéo để làm mới (Pull-to-refresh).
 * - Đồng bộ Facebook Page và Threads khi có token; không tự tạo bình luận mẫu.
 */
public class CommentSyncWorker extends Worker {

    public static final String WORK_NAME = "social_ai_comment_sync_worker";
    public static final String PERIODIC_WORK_NAME = "social_ai_periodic_comment_sync";
    public static final String IMMEDIATE_WORK_NAME = "social_ai_immediate_comment_sync";

    public static final String KEY_TRIGGER_SOURCE = "trigger_source";
    public static final String TRIGGER_PERIODIC = "PERIODIC";
    public static final String TRIGGER_MANUAL = "MANUAL";
    public static final String TRIGGER_POST_PUBLISH = "POST_PUBLISH";

    public static final String KEY_NEW_COUNT = "new_count";
    public static final String KEY_AUTO_REPLIED_COUNT = "auto_replied_count";
    public static final String KEY_BLOCKED_COUNT = "blocked_count";
    public static final String KEY_STATUS_MESSAGE = "status_message";

    public CommentSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context appContext = getApplicationContext();
        Context context = resolveLocalizedContext(appContext);
        SecurePreferenceManager prefs = SecurePreferenceManager.getInstance(appContext);
        String triggerSource = getInputData().getString(KEY_TRIGGER_SOURCE);
        boolean isManual = TRIGGER_MANUAL.equals(triggerSource);
        boolean autoReplyEnabled = prefs.isControlledAutoReplyEnabled();

        String threadsToken = prefs.getThreadsToken();
        String fbPageId = prefs.getFacebookPageId();
        String fbPageToken = prefs.getFacebookPageToken();

        boolean hasThreads = threadsToken != null && !threadsToken.trim().isEmpty();
        boolean hasFacebook = fbPageId != null && !fbPageId.trim().isEmpty()
                && fbPageToken != null && !fbPageToken.trim().isEmpty();

        if (!NetworkUtils.isNetworkAvailable(appContext)) {
            if (isManual) {
                return Result.success(buildOutputData(
                        0, 0, 0,
                        context.getString(R.string.comment_offline)
                ));
            }
            return Result.retry();
        }

        // 1. Có cấu hình Token thật (Threads / Facebook Page) -> Đồng bộ API thật đồng bộ trong Worker
        if (hasThreads || hasFacebook) {
            RealSocialPublisher.SyncResult syncResult =
                    RealSocialPublisher.syncAllRealCommentsSync(appContext, autoReplyEnabled);

            boolean hasWarning = syncResult.statusMessage != null && syncResult.statusMessage.contains("⚠");
            String baseSummary = syncResult.newCommentsCount > 0
                    ? context.getString(
                    R.string.comment_sync_summary,
                    syncResult.newCommentsCount,
                    syncResult.autoRepliedCount,
                    syncResult.blockedCount
            )
                    : context.getString(R.string.f6_sync_no_new_comments);
            String finalMessage = baseSummary
                    + (hasWarning ? "\n" + context.getString(R.string.social_connection_error) : "");

            return Result.success(buildOutputData(
                    syncResult.newCommentsCount,
                    syncResult.autoRepliedCount,
                    syncResult.blockedCount,
                    finalMessage
            ));
        }

        // No channel credentials: leave the existing inbox unchanged.
        return Result.success();
    }

    private static Context resolveLocalizedContext(Context base) {
        if (base == null) {
            return null;
        }
        try {
            LocaleListCompat appLocales = AppCompatDelegate.getApplicationLocales();
            if (!appLocales.isEmpty() && appLocales.get(0) != null) {
                Configuration config = new Configuration(base.getResources().getConfiguration());
                config.setLocale(appLocales.get(0));
                return base.createConfigurationContext(config);
            }
        } catch (Exception ignored) {
        }
        return base;
    }

    private static Data buildOutputData(int newCount, int autoRepliedCount, int blockedCount, String message) {
        return new Data.Builder()
                .putInt(KEY_NEW_COUNT, newCount)
                .putInt(KEY_AUTO_REPLIED_COUNT, autoRepliedCount)
                .putInt(KEY_BLOCKED_COUNT, blockedCount)
                .putString(KEY_STATUS_MESSAGE, message != null ? message : "")
                .build();
    }

    /**
     * Đăng ký đồng bộ bình luận ngầm định kỳ mỗi 15 phút bằng Android WorkManager.
     */
    public static void schedulePeriodicSync(Context context) {
        if (context == null) return;
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        Data input = new Data.Builder()
                .putString(KEY_TRIGGER_SOURCE, TRIGGER_PERIODIC)
                .build();

        PeriodicWorkRequest periodicRequest = new PeriodicWorkRequest.Builder(
                CommentSyncWorker.class,
                15,
                TimeUnit.MINUTES
        )
                .setConstraints(constraints)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext()).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
        );
    }

    /**
     * Kích hoạt đồng bộ tức thì thông qua CommentSyncWorker (dùng cho Pull-to-refresh trên Inbox).
     * Trả về UUID của WorkRequest để UI theo dõi tiến trình qua LiveData.
     */
    public static UUID enqueueImmediateSync(Context context) {
        Data input = new Data.Builder()
                .putString(KEY_TRIGGER_SOURCE, TRIGGER_MANUAL)
                .build();

        OneTimeWorkRequest immediateRequest = new OneTimeWorkRequest.Builder(CommentSyncWorker.class)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext()).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                immediateRequest
        );
        return immediateRequest.getId();
    }

    /**
     * Lập lịch tự động đồng bộ comment sau một khoảng thời gian (VD: 12 giây sau khi đăng bài).
     */
    public static void schedulePostPublishSync(Context context, long delaySeconds) {
        Data input = new Data.Builder()
                .putString(KEY_TRIGGER_SOURCE, TRIGGER_POST_PUBLISH)
                .build();

        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(CommentSyncWorker.class)
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext()).enqueueUniqueWork(
                WORK_NAME + "_" + System.currentTimeMillis(),
                ExistingWorkPolicy.REPLACE,
                syncRequest
        );
    }
}
