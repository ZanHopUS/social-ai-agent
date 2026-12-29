package com.tuankiet.myapplication.ui.inbox;

import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.tuankiet.myapplication.databinding.DialogReplyCommentBinding;
import com.tuankiet.myapplication.model.CommentItem;

/** FragmentManager owns restoration of the reply editor and its working state. */
public class CommentDetailSheet extends BottomSheetDialogFragment {
    private DialogReplyCommentBinding binding;
    private Bundle restoredState;
    private boolean bound;
    Runnable onDismissCleanup;
    boolean manualDraftRevealed;
    boolean extraReplyUnlocked;

    public static CommentDetailSheet newInstance(CommentItem item) {
        CommentDetailSheet sheet = new CommentDetailSheet();
        Bundle arguments = new Bundle();
        arguments.putSerializable("comment", item);
        sheet.setArguments(arguments);
        return sheet;
    }

    @NonNull @Override public Dialog onCreateDialog(Bundle state) {
        restoredState = state;
        manualDraftRevealed = state != null && state.getBoolean("manual");
        extraReplyUnlocked = state != null && state.getBoolean("extra");
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext(), getTheme());
        binding = DialogReplyCommentBinding.inflate(getLayoutInflater());
        dialog.setContentView(binding.getRoot());
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        return dialog;
    }

    @Override public void onStart() {
        super.onStart();
        if (!bound && getParentFragment() instanceof InboxFragment) {
            bound = true;
            CommentItem item = (CommentItem) requireArguments().getSerializable("comment");
            ((InboxFragment) getParentFragment()).bindReplySheet(this, binding, item);
            if (restoredState != null) {
                binding.etReplyInput.setText(restoredState.getString("reply", ""));
                int end = Math.min(restoredState.getInt("selection", 0), binding.etReplyInput.length());
                binding.etReplyInput.setSelection(Math.max(0, end));
                restoredState = null;
            }
        }
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        if (binding != null) {
            state.putString("reply", binding.etReplyInput.getText().toString());
            state.putInt("selection", binding.etReplyInput.getSelectionStart());
        }
        state.putBoolean("manual", manualDraftRevealed);
        state.putBoolean("extra", extraReplyUnlocked);
    }

    @Override public void onDismiss(@NonNull android.content.DialogInterface dialog) {
        if (onDismissCleanup != null) {
            onDismissCleanup.run();
            onDismissCleanup = null;
        }
        super.onDismiss(dialog);
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        bound = false;
    }
}
