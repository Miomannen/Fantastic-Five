package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class MessageInputControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Workspace first = new Workspace("a", "A");
    private final Workspace second = new Workspace("b", "B");
    private final Channel firstChannel = joinedChannel(first);
    private final Channel secondChannel = joinedChannel(second);
    private final FakeInput input = new FakeInput();
    private final Model model = new Model(account);

    public MessageInputControllerTest() {
        account.getProfile(first).setName("First name");
        account.getProfile(second).setName("Second name");
        account.getProfile(second).addTitle("Teacher");
        model.selectWorkspace(first);
        model.selectChannel(firstChannel);
        new MessageInputController(model, input);
    }

    @Test
    public void messageIsSentToActiveChannelWithActiveProfile() {
        input.onSend.accept("hello");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("hello", message.getText());
        assertEquals("First name", message.getSender());
        assertEquals(List.of(), message.getSenderTitles());
    }

    @Test
    public void senderChangesWithTheWorkspace() {
        model.selectWorkspace(second);
        model.selectChannel(secondChannel);

        input.onSend.accept("hello");

        Message message = secondChannel.getChatlog().getMessages().getFirst();
        assertEquals("Second name", message.getSender());
        assertEquals(List.of("Teacher"), message.getSenderTitles());
        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
    }

    @Test
    public void nothingIsSentWithoutActiveChannel() {
        model.selectWorkspace(second);

        input.onSend.accept("hello");

        assertTrue(firstChannel.getChatlog().getMessages().isEmpty());
        assertTrue(secondChannel.getChatlog().getMessages().isEmpty());
    }

    @Test
    public void cantPostToChannelOnceAccessIsRemoved(){
        input.onSend.accept("hello");

        Message message = firstChannel.getChatlog().getMessages().getFirst();
        assertEquals("hello", message.getText());

        first.revokeAccess(account.getProfile(first), firstChannel);
        assertThrows(IllegalArgumentException.class, () -> input.onSend.accept("Goodbye"));

        message = firstChannel.getChatlog().getMessages().getLast();
        assertEquals("hello", message.getText());
    }

    private Channel joinedChannel(Workspace workspace) {
        Channel channel = new Channel(workspace.getId(), "Channel", true);
        account.addWorkspace(workspace);
        workspace.addChannel(channel);
        workspace.joinChannel(account.getProfile(workspace), channel);
        return channel;
    }



    private static class FakeInput implements MessageInput {
        Consumer<String> onSend;

        @Override
        public void setOnSend(Consumer<String> handler) {
            this.onSend = handler;
        }
    }
}
