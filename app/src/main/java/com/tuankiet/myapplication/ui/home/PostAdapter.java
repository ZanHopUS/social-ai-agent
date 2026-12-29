package com.tuankiet.myapplication.ui.home;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuankiet.myapplication.databinding.ItemPostCardBinding;
import com.tuankiet.myapplication.model.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

    public interface OnPostClickListener {
        void onPostClick(Post post);
    }

    private final List<Post> posts = new ArrayList<>();
    private final Map<Long, List<com.tuankiet.myapplication.data.DatabaseHelper.ChannelMetricSnapshot>> metricsByPostId = new HashMap<>();
    private OnPostClickListener listener;
    private Runnable onDraftDeleted;
    public void setOnDraftDeleted(Runnable callback) { onDraftDeleted = callback; }

    public void setPosts(List<Post> newPosts) {
        setPosts(newPosts, null);
    }

    public void setPosts(List<Post> newPosts,
                         Map<Long, List<com.tuankiet.myapplication.data.DatabaseHelper.ChannelMetricSnapshot>> metricsMap) {
        posts.clear();
        if (newPosts != null) {
            posts.addAll(newPosts);
        }
        metricsByPostId.clear();
        if (metricsMap != null) {
            metricsByPostId.putAll(metricsMap);
        }
        notifyDataSetChanged();
    }

    public void setOnPostClickListener(OnPostClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPostCardBinding binding = ItemPostCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PostViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(posts.get(position));
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    class PostViewHolder extends RecyclerView.ViewHolder {
        private final ItemPostCardBinding binding;

        PostViewHolder(ItemPostCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Post post) {
            boolean draft = Post.STATUS_DRAFT.equals(post.getStatus()) &&
                    !post.isPublishedFacebook() && !post.isPublishedThreads() && !post.isPublishedLinkedIn();
            binding.btnDraftMenu.setVisibility(draft ? View.VISIBLE : View.GONE);
            binding.btnDraftMenu.setOnClickListener(view -> {
                android.widget.PopupMenu menu = new android.widget.PopupMenu(view.getContext(), view);
                menu.getMenu().add(com.tuankiet.myapplication.R.string.fix_delete_draft);
                menu.setOnMenuItemClickListener(action -> {
                    new androidx.appcompat.app.AlertDialog.Builder(view.getContext())
                            .setMessage(com.tuankiet.myapplication.R.string.fix_delete_draft_confirm)
                            .setNegativeButton(android.R.string.cancel, null)
                            .setPositiveButton(com.tuankiet.myapplication.R.string.fix_delete_draft, (dialog, which) -> {
                                boolean deleted = com.tuankiet.myapplication.data.DatabaseHelper.getInstance(view.getContext())
                                        .deleteUnpublishedDraft(post.getId());
                                if (deleted) {
                                    int index = posts.indexOf(post);
                                    if (index >= 0) { posts.remove(index); notifyItemRemoved(index); }
                                    if (onDraftDeleted != null) onDraftDeleted.run();
                                }
                            }).show();
                    return true;
                });
                menu.show();
            });

            binding.tvTopicTitle.setText(post.getTopic());
            binding.tvToneBadge.setText(post.getTone() != null ? post.getTone() : binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.tone_expert));

            String snippet = firstNonEmpty(
                    post.getContentFacebook(),
                    post.getContentThreads(),
                    post.getContentLinkedIn()
            );
            binding.tvContentSnippet.setText(snippet.replace("\n", " "));

            binding.ivFbIcon.setVisibility(post.isTargetFacebook() ? View.VISIBLE : View.GONE);
            binding.ivThreadsIcon.setVisibility((post.isTargetThreads() || post.isTargetLinkedIn()) ? View.VISIBLE : View.GONE);

            // Status Badge
            String status = post.getStatus();
            if (Post.STATUS_PUBLISHED.equals(status)) {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_published));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_green));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_green_bg));
            } else if (Post.STATUS_PUBLISHING.equals(status)) {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_publishing_2));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.primary));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.primary_light));
            } else if (Post.STATUS_HANDED_OFF.equals(status)) {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_handed_off));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_purple));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_purple_bg));
            } else if (Post.STATUS_PENDING.equals(status)) {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_queued_offline));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_blue));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_blue_bg));
            } else if (Post.STATUS_DRAFT.equals(status)) {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_draft));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_amber));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_amber_bg));
            } else {
                binding.tvStatusBadge.setText(binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_failed));
                binding.tvStatusBadge.setTextColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_red));
                binding.tvStatusBadge.setBackgroundColor(androidx.core.content.ContextCompat.getColor(binding.getRoot().getContext(), com.tuankiet.myapplication.R.color.status_red_bg));
            }

            // Per-channel status & Quick open URL buttons
            StringBuilder channelSummary = new StringBuilder();
            if (post.isTargetFacebook()) {
                channelSummary.append("FB: ").append(formatChannelLabel(post.getFbChannelStatus()));
            }
            if (post.isTargetThreads()) {
                if (channelSummary.length() > 0) channelSummary.append("  •  ");
                channelSummary.append("Threads: ").append(formatChannelLabel(post.getThreadsChannelStatus()));
            }

            boolean hasFbUrl = isValidHttpUrl(post.getFbPostUrl());
            boolean hasThreadsUrl = isValidHttpUrl(post.getThreadsPostUrl());

            if (channelSummary.length() > 0 || hasFbUrl || hasThreadsUrl) {
                binding.layoutPostFooter.setVisibility(View.VISIBLE);
                binding.tvChannelStatus.setText(channelSummary.toString());
            } else {
                binding.layoutPostFooter.setVisibility(View.GONE);
            }

            if (hasFbUrl) {
                binding.btnOpenFbUrl.setVisibility(View.VISIBLE);
                binding.btnOpenFbUrl.setOnClickListener(v -> openExternalUrl(v, post.getFbPostUrl()));
            } else {
                binding.btnOpenFbUrl.setVisibility(View.GONE);
                binding.btnOpenFbUrl.setOnClickListener(null);
            }

            if (hasThreadsUrl) {
                binding.btnOpenThreadsUrl.setVisibility(View.VISIBLE);
                binding.btnOpenThreadsUrl.setOnClickListener(v -> openExternalUrl(v, post.getThreadsPostUrl()));
            } else {
                binding.btnOpenThreadsUrl.setVisibility(View.GONE);
                binding.btnOpenThreadsUrl.setOnClickListener(null);
            }

            android.content.Context ctx = binding.getRoot().getContext();
            List<com.tuankiet.myapplication.data.DatabaseHelper.ChannelMetricSnapshot> channelMetrics =
                    metricsByPostId.get(post.getId());
            if (channelMetrics == null) {
                channelMetrics = Collections.emptyList();
            }
            if (!channelMetrics.isEmpty()) {
                String likesLabel = ctx.getString(com.tuankiet.myapplication.R.string.ui_metric_likes);
                String commentsLabel = ctx.getString(com.tuankiet.myapplication.R.string.ui_metric_comments);
                String sharesLabel = ctx.getString(com.tuankiet.myapplication.R.string.ui_metric_shares);
                StringBuilder metricText = new StringBuilder();
                for (int i = 0; i < channelMetrics.size(); i++) {
                    com.tuankiet.myapplication.data.DatabaseHelper.ChannelMetricSnapshot snap = channelMetrics.get(i);
                    if (i > 0) metricText.append("  •  ");
                    String chPrefix = snap.platform == com.tuankiet.myapplication.model.SocialPlatform.THREADS ? "Threads" : "FB";
                    metricText.append(chPrefix).append(": ")
                            .append(String.format(Locale.US, "%,d %s · %,d %s", snap.likes, likesLabel, snap.comments, commentsLabel));
                    if (snap.hasShares && snap.shares > 0) {
                        metricText.append(String.format(Locale.US, " · %,d %s", snap.shares, sharesLabel));
                    }
                    if(snap.reach>=0)metricText.append(ctx.getString(com.tuankiet.myapplication.R.string.analytics_views,snap.reach));
                    metricText.append(snap.engagementRate()>=0?
                        ctx.getString(com.tuankiet.myapplication.R.string.analytics_post_er,snap.engagementRate()):
                        ctx.getString(com.tuankiet.myapplication.R.string.analytics_post_er_unknown));
                }
                binding.tvMetrics.setText(metricText.toString());
            } else {
                binding.tvMetrics.setText(ctx.getString(com.tuankiet.myapplication.R.string.message_no_metrics_available_yet));
            }

            CharSequence timeStr = DateUtils.getRelativeTimeSpanString(
                    post.getCreatedAt(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
            binding.tvDate.setText(timeStr);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPostClick(post);
                }
            });
        }

        private String firstNonEmpty(String... values) {
            for (String value : values) {
                if (value != null && !value.trim().isEmpty()) {
                    return value;
                }
            }
            return "";
        }

        private String formatChannelLabel(String channelStatus) {
            if (Post.STATUS_PUBLISHED.equals(channelStatus)) return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_published_2);
            if (Post.STATUS_PUBLISHING.equals(channelStatus)) return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_publishing_3);
            if (Post.STATUS_HANDED_OFF.equals(channelStatus)) return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_handed_off_2);
            if (Post.STATUS_PENDING.equals(channelStatus)) return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_waiting_for_connection);
            if (Post.STATUS_FAILED.equals(channelStatus)) return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_error_2);
            return binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_draft_2);
        }

        private boolean isValidHttpUrl(String url) {
            return url != null && (url.startsWith("http://") || url.startsWith("https://"));
        }

        private void openExternalUrl(View anchor, String url) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                anchor.getContext().startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(anchor.getContext(), binding.getRoot().getContext().getString(com.tuankiet.myapplication.R.string.message_unable_to_open_the_post_link), Toast.LENGTH_SHORT).show();
            }
        }
    }
}

