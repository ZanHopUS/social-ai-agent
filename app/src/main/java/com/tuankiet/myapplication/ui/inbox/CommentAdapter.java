package com.tuankiet.myapplication.ui.inbox;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.agent.CommentSafetyPolicy;
import com.tuankiet.myapplication.databinding.ItemCommentCardBinding;
import com.tuankiet.myapplication.model.CommentItem;
import com.tuankiet.myapplication.model.SocialPlatform;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    public interface OnCommentClickListener {
        void onCommentClick(CommentItem item);
    }

    private final List<CommentItem> allComments = new ArrayList<>();
    private final List<CommentItem> displayedComments = new ArrayList<>();
    private String currentChannelFilter = InboxFilterHelper.CHANNEL_ALL;
    private String currentPostFilter = InboxFilterHelper.POST_ALL;
    private String currentStatusFilter = InboxFilterHelper.STATUS_ALL;
    private OnCommentClickListener listener;

    public void setComments(List<CommentItem> items) {
        allComments.clear();
        if (items != null) {
            allComments.addAll(items);
        }
        rebuildFilteredList();
    }

    public void setOnCommentClickListener(OnCommentClickListener listener) {
        this.listener = listener;
    }

    public void applyFilter(String channelFilter) {
        applyFilters(channelFilter, currentPostFilter, currentStatusFilter);
    }

    public void applyFilters(String channelFilter, String postFilter, String statusFilter) {
        currentChannelFilter = channelFilter != null ? channelFilter : InboxFilterHelper.CHANNEL_ALL;
        currentPostFilter = postFilter != null ? postFilter : InboxFilterHelper.POST_ALL;
        currentStatusFilter = statusFilter != null ? statusFilter : InboxFilterHelper.STATUS_ALL;
        rebuildFilteredList();
    }

    private void rebuildFilteredList() {
        displayedComments.clear();
        displayedComments.addAll(
                InboxFilterHelper.filter(allComments, currentChannelFilter, currentPostFilter, currentStatusFilter)
        );
        notifyDataSetChanged();
    }

    public int getFilteredCount() {
        return displayedComments.size();
    }

    public int getRiskAlertCountInDisplayed() {
        int count = 0;
        for (CommentItem item : displayedComments) {
            if (CommentSafetyPolicy.shouldShowSafetyAlert(item)) {
                count++;
            }
        }
        return count;
    }

    public static void bindCategoryBadge(TextView badge, CommentItem item) {
        if (badge == null || item == null) return;
        String cat = item.getCategory();
        badge.setBackgroundResource(R.drawable.bg_soft_pill);

        if (CommentItem.CATEGORY_PRAISE.equalsIgnoreCase(cat)) {
            badge.setText(badge.getContext().getString(com.tuankiet.myapplication.R.string.badge_praise));
            badge.setTextColor(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_green));
            badge.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_green_bg)));
        } else if (CommentItem.CATEGORY_QUESTION.equalsIgnoreCase(cat)) {
            String label = (item.isFaq() && !item.hasPersonalInfo() && !CommentSafetyPolicy.containsPersonalInfo(item.getContent()))
                    ? badge.getContext().getString(com.tuankiet.myapplication.R.string.message_question_faq)
                    : badge.getContext().getString(com.tuankiet.myapplication.R.string.message_question);
            badge.setText(label);
            badge.setTextColor(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.primary_dark));
            badge.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.primary_light)));
        } else if (CommentItem.CATEGORY_SUGGESTION.equalsIgnoreCase(cat)) {
            badge.setText(badge.getContext().getString(com.tuankiet.myapplication.R.string.message_suggestion));
            badge.setTextColor(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_purple));
            badge.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_purple_bg)));
        } else if (CommentItem.CATEGORY_NEGATIVE.equalsIgnoreCase(cat)) {
            badge.setText(badge.getContext().getString(com.tuankiet.myapplication.R.string.message_negative));
            badge.setTextColor(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_red));
            badge.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.status_red_bg)));
        } else {
            badge.setText("Spam");
            badge.setTextColor(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.text_secondary));
            badge.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(badge.getContext(), com.tuankiet.myapplication.R.color.bg_soft_alt)));
        }
    }

    public static String localizeTimeAgo(android.content.Context ctx, String raw) {
        if (ctx == null) {
            return raw != null ? raw : "";
        }
        if (raw == null || raw.trim().isEmpty()) {
            return ctx.getString(R.string.message_just_now);
        }
        String trimmed = raw.trim();
        int idIdx = trimmed.indexOf("• ID:");
        if (idIdx < 0) {
            idIdx = trimmed.indexOf("ID:");
        }
        if (idIdx > 0) {
            trimmed = trimmed.substring(0, idIdx).trim();
            if (trimmed.endsWith("•")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
            }
        }
        if ("Vừa xong".equalsIgnoreCase(trimmed)
                || "Vừa đồng bộ".equalsIgnoreCase(trimmed)
                || "Just now".equalsIgnoreCase(trimmed)
                || "Just synced".equalsIgnoreCase(trimmed)) {
            return ctx.getString(R.string.message_just_now);
        }
        String lang = ctx.getResources().getConfiguration().getLocales().get(0).getLanguage();
        if (!"vi".equalsIgnoreCase(lang)) {
            if ("Hôm qua".equalsIgnoreCase(trimmed)) {
                return ctx.getString(R.string.f6_time_yesterday);
            }
            if (trimmed.endsWith(" phút trước")) {
                return trimmed.replace(" phút trước", "m ago");
            }
            if (trimmed.endsWith(" giờ trước")) {
                return trimmed.replace(" giờ trước", "h ago");
            }
            if (trimmed.endsWith(" ngày trước")) {
                return trimmed.replace(" ngày trước", "d ago");
            }
        }
        return trimmed;
    }

    private static String localizeSafetyBanner(android.content.Context ctx, CommentItem item) {
        if (item == null) return "";
        if (CommentItem.CATEGORY_NEGATIVE.equalsIgnoreCase(item.getCategory())) {
            return ctx.getString(R.string.ui_safety_banner_negative);
        }
        if (CommentItem.CATEGORY_SPAM.equalsIgnoreCase(item.getCategory())) {
            return ctx.getString(R.string.ui_safety_banner_spam);
        }
        if (item.hasPersonalInfo() || CommentSafetyPolicy.containsPersonalInfo(item.getContent())) {
            return ctx.getString(R.string.ui_safety_banner_pii);
        }
        if (item.getAiConfidence() < CommentSafetyPolicy.MIN_AUTO_REPLY_CONFIDENCE) {
            return ctx.getString(R.string.ui_safety_banner_low_conf);
        }
        return CommentSafetyPolicy.getSafetyBannerSummary(ctx,item);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCommentCardBinding binding = ItemCommentCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CommentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        holder.bind(displayedComments.get(position));
    }

    @Override
    public int getItemCount() {
        return displayedComments.size();
    }

    class CommentViewHolder extends RecyclerView.ViewHolder {
        private final ItemCommentCardBinding binding;

        CommentViewHolder(ItemCommentCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CommentItem item) {
            if (item.getPlatform() == SocialPlatform.FACEBOOK) {
                binding.ivCommentPlatform.setImageResource(R.drawable.ic_facebook);
            } else {
                binding.ivCommentPlatform.setImageResource(R.drawable.ic_threads);
            }

            String postTitle = item.getPostTitle() != null ? item.getPostTitle() : binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_post_4);
            binding.tvPostContextTitle.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_post) + postTitle);
            binding.tvAuthorName.setText(item.getAuthorName());
            String author = String.valueOf(binding.tvAuthorName.getText()).trim();
            binding.tvAuthorAvatar.setText(author.isEmpty() ? "" :
                    new String(Character.toChars(author.codePointAt(0))).toUpperCase(java.util.Locale.getDefault()));


            binding.tvCommentTime.setText("• " + localizeTimeAgo(binding.getRoot().getContext(), item.getTimeAgo()));
            binding.tvCommentContent.setText(item.getContent());

            // 5-Category AI Badge styling
            bindCategoryBadge(binding.tvCategoryBadge, item);

            // Reply Status
            binding.tvReplyStatusBadge.setBackground(null);
            if (item.isAnswered()) {
                binding.tvReplyStatusBadge.setText(item.isAutoReplied() ? binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_replied_automatically) : binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.filter_status_answered));
                binding.tvReplyStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_green));
                binding.tvTapHint.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_view_reply));
            } else {
                binding.tvReplyStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.filter_status_unanswered));
                binding.tvReplyStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_amber));
                binding.tvTapHint.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.fix_reply_action));
            }

            // AI Confidence Meta
            int confidencePct = (int) Math.round(item.getAiConfidence() * 100.0);
            if (item.getAiConfidence() < CommentSafetyPolicy.MIN_AUTO_REPLY_CONFIDENCE) {
                binding.tvConfidenceMeta.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_ai_confidence_is_low) + confidencePct + "%)");
                binding.tvConfidenceMeta.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_amber));
            } else {
                binding.tvConfidenceMeta.setText("• AI " + confidencePct + "%");
                binding.tvConfidenceMeta.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.text_muted));
            }

            // Safety Warning Banner (Negative / Spam / PII / Low AI Confidence)
            if (CommentSafetyPolicy.shouldShowSafetyAlert(item)) {
                binding.layoutAlertWarning.setVisibility(View.GONE);
                binding.tvReplyStatusBadge.setText(com.tuankiet.myapplication.R.string.fix_needs_review);
                binding.tvAlertWarningText.setText(localizeSafetyBanner(binding.getRoot().getContext(), item));
            } else {
                binding.layoutAlertWarning.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCommentClick(item);
                }
            });
        }
    }
}
