package com.tuankiet.myapplication.ui.home;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.model.Post;
import com.tuankiet.myapplication.model.SocialPlatform;
import com.tuankiet.myapplication.repository.MockDataRepository;
import com.tuankiet.myapplication.ui.preview.PreviewDialogFragment;
import java.util.ArrayList;
import java.util.List;

/** Full list shares the same persisted posts and review actions as Home. */
public class PostsFragment extends DialogFragment {
    private final PostAdapter adapter = new PostAdapter();
    private int filter;
    private int metricsRequest;
    private final java.util.concurrent.ExecutorService metricsExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();
    private android.widget.TextView emptyView;

    public static PostsFragment newInstance(int filter) {
        PostsFragment fragment = new PostsFragment();
        Bundle arguments = new Bundle();
        arguments.putInt("initial_filter", filter);
        fragment.setArguments(arguments);
        return fragment;
    }

    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        filter = state == null ? (getArguments() == null ? 0 : getArguments().getInt("initial_filter", 0)) : state.getInt("filter", 0);
        Dialog dialog = new Dialog(requireContext(), R.style.Theme_MyApplication);
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.bg_main));
        MaterialButton back = new MaterialButton(requireContext());
        back.setText(R.string.redesign_back);
        back.setOnClickListener(v -> dismiss());
        root.addView(back);
        Spinner filters = new Spinner(requireContext());
        filters.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                getResources().getStringArray(R.array.redesign_post_filters)));
        root.addView(filters);
        emptyView = new android.widget.TextView(requireContext());
        emptyView.setText(R.string.redesign_no_posts);
        root.addView(emptyView);
        RecyclerView list = new RecyclerView(requireContext());
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        adapter.setOnDraftDeleted(() -> {
            refresh();
            if (getParentFragment() instanceof HomeFragment) ((HomeFragment) getParentFragment()).loadData();
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        filters.setSelection(filter);
        filters.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filter = position;
                refresh();
            }
        });
        adapter.setOnPostClickListener(post -> {
            PreviewDialogFragment preview = PreviewDialogFragment.newInstance(post,
                    post.isTargetFacebook() ? SocialPlatform.FACEBOOK : SocialPlatform.THREADS);
            attachPreviewActions(preview);
            preview.show(getChildFragmentManager(), "post_preview");
        });
        dialog.setContentView(root);
        return dialog;
    }

    private void refresh() {
        List<Post> shown = new ArrayList<>();
        for (Post post : MockDataRepository.getInstance(requireContext()).getPosts()) {
            boolean match = filter == 0 || filter == 1 && Post.STATUS_DRAFT.equals(post.getStatus())
                    || filter == 2 && (Post.STATUS_PENDING.equals(post.getStatus()) || Post.STATUS_PUBLISHING.equals(post.getStatus()))
                    || filter == 3 && Post.STATUS_FAILED.equals(post.getStatus());
            if (match) shown.add(post);
        }
        adapter.setPosts(shown);
        final int request = ++metricsRequest;
        final com.tuankiet.myapplication.data.DatabaseHelper database =
                com.tuankiet.myapplication.data.DatabaseHelper.getInstance(requireContext().getApplicationContext());
        metricsExecutor.execute(() -> {
            java.util.Map<Long, List<com.tuankiet.myapplication.data.DatabaseHelper.ChannelMetricSnapshot>> metrics = new java.util.HashMap<>();
            for (Post post : shown) metrics.put(post.getId(), database.getPostChannelMetrics(post.getId()));
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (isAdded() && getDialog() != null && request == metricsRequest) adapter.setPosts(shown, metrics);
            });
        });
        emptyView.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public void onDestroy() {
        metricsRequest++;
        metricsExecutor.shutdownNow();
        super.onDestroy();
    }

    @Override public void onStart() {
        super.onStart();
        androidx.fragment.app.Fragment restored = getChildFragmentManager().findFragmentByTag("post_preview");
        if (restored instanceof PreviewDialogFragment) attachPreviewActions((PreviewDialogFragment) restored);
        if (requireDialog().getWindow() != null) requireDialog().getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("filter", filter);
    }
    private void attachPreviewActions(PreviewDialogFragment preview) {
    preview.setOnPreviewActionListener(new PreviewDialogFragment.OnPreviewActionListener() {
        @Override public void onPostUpdated(Post updated) {
            MockDataRepository.getInstance(requireContext()).updatePost(updated);
            refresh();
        }
        @Override public void onPostDeleted(Post deleted) {
            if (!isAdded()) return;
            refresh();
            if (getParentFragment() instanceof HomeFragment) ((HomeFragment) getParentFragment()).loadData();
        }
        @Override public void onApprovedForPublish(Post approved, SocialPlatform platform) {
            if (getParentFragment() instanceof HomeFragment) {
                ((HomeFragment) getParentFragment()).publishApprovedPostFromHome(approved, platform);
            }
        }
    });
    }

}
