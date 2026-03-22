package com.orion.orionclaw.ui.chat;

import com.orion.orionclaw.agent.AgentLoop;
import com.orion.orionclaw.data.ConversationDao;
import com.orion.orionclaw.data.MessageDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class ChatViewModel_Factory implements Factory<ChatViewModel> {
  private final Provider<AgentLoop> agentLoopProvider;

  private final Provider<ConversationDao> conversationDaoProvider;

  private final Provider<MessageDao> messageDaoProvider;

  public ChatViewModel_Factory(Provider<AgentLoop> agentLoopProvider,
      Provider<ConversationDao> conversationDaoProvider, Provider<MessageDao> messageDaoProvider) {
    this.agentLoopProvider = agentLoopProvider;
    this.conversationDaoProvider = conversationDaoProvider;
    this.messageDaoProvider = messageDaoProvider;
  }

  @Override
  public ChatViewModel get() {
    return newInstance(agentLoopProvider.get(), conversationDaoProvider.get(), messageDaoProvider.get());
  }

  public static ChatViewModel_Factory create(Provider<AgentLoop> agentLoopProvider,
      Provider<ConversationDao> conversationDaoProvider, Provider<MessageDao> messageDaoProvider) {
    return new ChatViewModel_Factory(agentLoopProvider, conversationDaoProvider, messageDaoProvider);
  }

  public static ChatViewModel newInstance(AgentLoop agentLoop, ConversationDao conversationDao,
      MessageDao messageDao) {
    return new ChatViewModel(agentLoop, conversationDao, messageDao);
  }
}
