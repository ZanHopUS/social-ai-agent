package com.tuankiet.myapplication.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.data.DatabaseHelper;
import com.tuankiet.myapplication.data.OAuthManager;
import com.tuankiet.myapplication.data.SecurePreferenceManager;
import com.tuankiet.myapplication.databinding.DialogChannelDetailBinding;
import com.tuankiet.myapplication.model.SocialAccount;
import com.tuankiet.myapplication.model.SocialPlatform;
import com.tuankiet.myapplication.util.AppDialogHelper;

import java.util.List;

public class ChannelDetailDialogFragment extends DialogFragment {

    private static final String ARG_PLATFORM = "platform_arg";
    private DialogChannelDetailBinding binding;
    private SocialPlatform platform = SocialPlatform.FACEBOOK;
    private Runnable onDismissCallback;

    public static ChannelDetailDialogFragment newInstance(SocialPlatform platform) {
        ChannelDetailDialogFragment fragment = new ChannelDetailDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PLATFORM, platform.name());
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnDismissCallback(Runnable callback) {
        this.onDismissCallback = callback;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, com.google.android.material.R.style.Theme_Material3_DayNight_Dialog_Alert);
        if (getArguments() != null) {
            String platStr = getArguments().getString(ARG_PLATFORM, SocialPlatform.FACEBOOK.name());
            try {
                platform = SocialPlatform.valueOf(platStr);
            } catch (Exception ignored) {
                platform = SocialPlatform.FACEBOOK;
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogChannelDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadAccountData();
        setupListeners();
    }

    @Override public void onStart() {
        super.onStart();
        if (getDialog() == null || getDialog().getWindow() == null) return;
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        int margin = (int) (24 * metrics.density);
        int width = Math.min(metrics.widthPixels - margin * 2, (int) (520 * metrics.density));
        int maxHeight = (int) (metrics.heightPixels * 0.85f);
        // Keep action labels whole when accessibility fonts cannot fit two columns.
        android.widget.TextView[] actions = {binding.btnDetailRefreshToken, binding.btnDetailOAuth,
                binding.btnDetailDisconnect, binding.btnDetailClose};
        int contentWidth = width - binding.getRoot().getPaddingLeft() - binding.getRoot().getPaddingRight();
        int columnWidth = (contentWidth - (int) (12 * metrics.density)) / 2;
        boolean stackActions = false;
        for (android.widget.TextView action : actions) {
            float labelWidth = action.getPaint().measureText(action.getText().toString());
            if (labelWidth + action.getCompoundPaddingLeft() + action.getCompoundPaddingRight() > columnWidth)
                stackActions = true;
        }
        if (stackActions) {
            for (android.widget.TextView action : actions) {
                android.widget.LinearLayout row = (android.widget.LinearLayout) action.getParent();
                row.setOrientation(android.widget.LinearLayout.VERTICAL);
                android.widget.LinearLayout.LayoutParams params = (android.widget.LinearLayout.LayoutParams) action.getLayoutParams();
                params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                params.weight = 0;
                params.setMarginStart(0);
                params.setMarginEnd(0);
                params.topMargin = row.indexOfChild(action) == 0 ? 0 : (int) (8 * metrics.density);
                action.setLayoutParams(params);
            }
        }
        binding.getRoot().measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
        getDialog().getWindow().setLayout(width, Math.min(maxHeight, binding.getRoot().getMeasuredHeight()));
    }

    private void loadAccountData() {
        if (binding == null || getContext() == null) return;

        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        List<SocialAccount> accounts = db.getAllAccounts();
        SocialAccount target = null;
        for (SocialAccount acc : accounts) {
            if (acc.getPlatform() == platform) {
                target = acc;
                break;
            }
        }

        SecurePreferenceManager prefs = SecurePreferenceManager.getInstance(requireContext());
        boolean hasDedicatedFbPageToken = platform == SocialPlatform.FACEBOOK && prefs.hasDedicatedFacebookPageToken();

        if (platform == SocialPlatform.FACEBOOK) {
            binding.ivDetailPlatformIcon.setImageResource(R.drawable.ic_facebook);
            String pageName = (target != null && target.getAccountName() != null && !target.getAccountName().trim().isEmpty())
                    ? target.getAccountName()
                    : (!prefs.getFacebookPageName().isEmpty() ? prefs.getFacebookPageName() : "Facebook Page");
            String pageHandle = hasDedicatedFbPageToken && !prefs.getFacebookPageId().isEmpty()
                    ? "@" + prefs.getFacebookPageId()
                    : (target != null ? target.getHandle() : getString(com.tuankiet.myapplication.R.string.message_no_page_id_connected));
            binding.tvDetailAccountName.setText(pageName);
            binding.tvDetailHandle.setText(pageHandle);
            binding.tvCapPublish.setText(getString(com.tuankiet.myapplication.R.string.message_publish_to_facebook_page));
            binding.tvCapComments.setText(getString(com.tuankiet.myapplication.R.string.message_read_page_comments_and_mentions));
            binding.tvCapReplies.setText(getString(com.tuankiet.myapplication.R.string.message_controlled_ai_replies));
            binding.tvCapAnalytics.setText(getString(com.tuankiet.myapplication.R.string.message_track_reach_likes_shares_and_growth));
        } else {
            binding.ivDetailPlatformIcon.setImageResource(R.drawable.ic_threads);
            binding.tvDetailAccountName.setText(target != null ? target.getAccountName() : "Meta Threads");
            binding.tvDetailHandle.setText(target != null ? target.getHandle() : getString(com.tuankiet.myapplication.R.string.message_no_username_connected));
            binding.tvCapPublish.setText(getString(com.tuankiet.myapplication.R.string.message_publish_to_threads));
            binding.tvCapComments.setText(getString(com.tuankiet.myapplication.R.string.message_read_replies_and_mentions));
            binding.tvCapReplies.setText(getString(com.tuankiet.myapplication.R.string.message_controlled_ai_replies_with_negative_content_blocked));
            binding.tvCapAnalytics.setText(getString(com.tuankiet.myapplication.R.string.message_get_original_post_links_and_engagement_metrics));
        }

        int status = com.tuankiet.myapplication.ui.common.ChannelConnectionUiState.statusResource(prefs, platform);
        binding.tvDetailStatusBadge.setText(status);
        binding.tvDetailStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
        binding.tvDetailStatusBadge.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(requireContext(), R.color.bg_soft_fill)));
        String name = platform == SocialPlatform.FACEBOOK ? prefs.getFacebookPageName() : prefs.getThreadsUsername();
        binding.tvDetailAccountName.setText(name == null || name.trim().isEmpty() ?
                platform.getDisplayName() : name);
        binding.tvDetailHandle.setText(platform == SocialPlatform.FACEBOOK ?
                getString(R.string.message_no_page_id_connected) : getString(R.string.message_no_username_connected));
        if (status != R.string.message_not_connected) {
            String identity = platform == SocialPlatform.FACEBOOK ? prefs.getFacebookPageId() : prefs.getThreadsUsername();
            if (identity != null && !identity.trim().isEmpty()) binding.tvDetailHandle.setText(identity);
        }
        binding.tvDetailStatusMessage.setText(status == R.string.message_not_connected ?
                R.string.message_connection_not_configured : status);
        binding.btnDetailRefreshToken.setEnabled(status != R.string.message_not_connected);
        binding.btnDetailDisconnect.setEnabled(status != R.string.message_not_connected);

    }

    private void setupListeners() {
        binding.btnDetailRefreshToken.setOnClickListener(v -> {
            Toast.makeText(getContext(), getString(com.tuankiet.myapplication.R.string.message_refreshing_token), Toast.LENGTH_SHORT).show();
            OAuthManager.getInstance(requireContext()).checkAndRefreshTokenIfNeeded(platform, new OAuthManager.OAuthCallback() {
                @Override
                public void onSuccess(SocialPlatform p, String message) {
                    if (isAdded()) {
                        String msg = (message != null && !message.trim().isEmpty())
                                ? message
                                : getString(com.tuankiet.myapplication.R.string.social_connection_updated);
                        Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                        loadAccountData();
                    }
                }

                @Override
                public void onUnverified(SocialPlatform p, String message) {
                    if (isAdded()) {
                        String msg = (message != null && !message.trim().isEmpty())
                                ? message
                                : getString(com.tuankiet.myapplication.R.string.social_connection_error);
                        Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                        loadAccountData();
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (isAdded()) {
                        String msg = (errorMessage != null && !errorMessage.trim().isEmpty())
                                ? errorMessage
                                : getString(com.tuankiet.myapplication.R.string.social_connection_error);
                        Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                        loadAccountData();
                    }
                }
            });
        });

        binding.btnDetailOAuth.setOnClickListener(v -> {
            dismiss();
            OAuthManager.getInstance(requireContext()).launchOAuth(requireActivity(), platform);
        });

        binding.btnDetailDisconnect.setOnClickListener(v -> {
            if (!isAdded() || getContext() == null) return;
            AppDialogHelper.showConfirmSheet(
                    requireContext(),
                    getString(R.string.f1_disconnect_confirm_title),
                    getString(R.string.f1_disconnect_confirm_message, platform.getDisplayName()),
                    getString(R.string.f1_disconnect_confirm_positive),
                    getString(R.string.message_cancel),
                    true,
                    () -> {
                        if (!isAdded() || getContext() == null) return;
                        OAuthManager.getInstance(requireContext()).disconnectChannel(platform);
                        Toast.makeText(getContext(), getString(com.tuankiet.myapplication.R.string.message_disconnected_and_removed_the_token_for) + platform.getDisplayName(), Toast.LENGTH_SHORT).show();
                        loadAccountData();
                    }
            );
        });

        binding.btnDetailClose.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        if (onDismissCallback != null) {
            onDismissCallback.run();
        }
    }
}
