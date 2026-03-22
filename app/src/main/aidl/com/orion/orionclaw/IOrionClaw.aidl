package com.orion.orionclaw;

import com.orion.orionclaw.IOrionClawCallback;

interface IOrionClaw {
    /** Send a message and get a synchronous reply */
    String sendMessage(String message);

    /** Send a message asynchronously, receive replies via callback */
    void sendMessageAsync(String message, IOrionClawCallback callback);

    /** Check if the service is ready to accept requests */
    boolean isReady();
}
