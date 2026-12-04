package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;

/**
 * Controller for sending messages from the text input to the chat.
 * Registers a send handler on the {@link MessageInput}. The channel and the sender are read from
 * the {@link Model} on each send, so they always belong to the active workspace.
 * @author Alfred
 */
public class MessageInputController {
    private final Model model;

    public MessageInputController(Model model, MessageInput input) {
        this.model = model;
        input.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) throws IllegalArgumentException {
        // The input is disabled when no channel is open, so there is normally always one.
        if (model.getActiveChannel() == null) {
            return;
        }
        Profile sender = model.getActiveProfile();
        if(!model.getActiveWorkspace().canPost(model.getActiveProfile(), model.getActiveChannel())) {
            throw new IllegalArgumentException("Can't post to channel");
        } else {
            model.getActiveChannel().getChatlog().addMessage(new Message(text, sender.getName(), sender.getTitles()));
        }
    }
}
