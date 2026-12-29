package com.tuankiet.myapplication.ui.settings;

import androidx.lifecycle.ViewModel;
import com.tuankiet.myapplication.model.LLMConfig;

/** Unsaved credentials survive configuration changes only in memory. */
public final class ApiDraftState extends ViewModel {
    LLMConfig draft;
    @Override protected void onCleared() { draft = null; }
}
