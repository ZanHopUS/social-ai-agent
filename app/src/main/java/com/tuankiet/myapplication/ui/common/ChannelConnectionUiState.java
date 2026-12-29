package com.tuankiet.myapplication.ui.common;

import com.tuankiet.myapplication.R;
import com.tuankiet.myapplication.data.SecurePreferenceManager;
import com.tuankiet.myapplication.model.SocialPlatform;

/** Maps locally known credentials without performing requests during rendering. */
public final class ChannelConnectionUiState {
    private ChannelConnectionUiState() {}

    public static int statusResource(SecurePreferenceManager prefs, SocialPlatform platform) {
        String token = platform == SocialPlatform.FACEBOOK ? prefs.getFacebookPageToken() : prefs.getThreadsToken();
        if (token == null || token.trim().isEmpty()) return R.string.message_not_connected;
        boolean independentPage = platform == SocialPlatform.FACEBOOK && prefs.hasSavedFacebookPageToken();
        if (!independentPage && prefs.isTokenExpired(platform)) return R.string.redesign_reconnect;
        return R.string.redesign_credential_saved;
    }
}
