package com.orion.orionclaw;

interface IOrionClawCallback {
    void onReply(String message);
    void onToolUse(String toolName, String description);
    void onError(String error);
}
