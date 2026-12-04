package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.HashSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkspaceTest {

    private Workspace workspace;
    private Profile alice;
    private Profile bob;
    private Channel publicChannel;
    private Channel privateChannel;

    @BeforeEach
    void setUp() {
        workspace = new Workspace("w1", "TDA367");
        alice = new Profile("p1", "Alice");
        bob = new Profile("p2", "Bob");
        publicChannel = new Channel("c1", "general", true);
        privateChannel = new Channel("c2", "secret", false);
    }

    // --- basic getters/setters ---

    @Test
    void gettersReturnConstructorValues() {
        assertEquals("w1", workspace.getId());
        assertEquals("TDA367", workspace.getName());
    }

    @Test
    void setNameChangesName() {
        workspace.setName("TDA368");

        assertEquals("TDA368", workspace.getName());
    }

    @Test
    void toStringReturnsName() {
        assertEquals("TDA367", workspace.toString());
    }

    // Titles are never added through the public API today, so the list is always empty.
    @Test
    void newWorkspaceHasNoTitles() {
        assertTrue(workspace.getTitles().isEmpty());
        assertFalse(workspace.containsTitle("Teacher"));
    }

    // --- profiles ---

    @Test
    void addedProfileCanBeFoundById() {
        workspace.addProfile(alice);

        assertTrue(workspace.containsProfile("p1"));
        assertSame(alice, workspace.getProfile("p1"));
    }

    @Test
    void containsProfileIsFalseForUnknownId() {
        assertFalse(workspace.containsProfile("p1"));
    }

    @Test
    void addingDuplicateProfileThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class, () -> workspace.addProfile(alice));
    }

    @Test
    void addingDifferentProfileWithSameIdThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfile(new Profile("p1", "Other")));
    }

    @Test
    void getProfileThrowsForMissingId() {
        assertThrows(IllegalArgumentException.class, () -> workspace.getProfile("p1"));
    }

    @Test
    void removedProfileIsGone() {
        workspace.addProfile(alice);

        workspace.removeProfile(alice);

        assertFalse(workspace.containsProfile("p1"));
    }

    @Test
    void removingMissingProfileThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspace.removeProfile(alice));
    }

    // --- channels ---

    @Test
    void addedChannelCanBeFoundById() {
        workspace.addChannel(publicChannel);

        assertTrue(workspace.containsChannel("c1"));
        assertSame(publicChannel, workspace.getChannel("c1"));
    }

    @Test
    void containsChannelIsFalseForUnknownId() {
        assertFalse(workspace.containsChannel("c1"));
    }

    @Test
    void getAllChannelsReturnsChannelsInAddedOrder() {
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);

        assertEquals(List.of(publicChannel, privateChannel), workspace.getAllChannels());
    }

    @Test
    void getAllChannelsCannotBeModified() {
        workspace.addChannel(publicChannel);

        List<Channel> channels = workspace.getAllChannels();

        assertThrows(UnsupportedOperationException.class, () -> channels.add(privateChannel));
    }

    @Test
    void addingDuplicateChannelThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class, () -> workspace.addChannel(publicChannel));
    }

    @Test
    void addingDifferentChannelWithSameIdThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addChannel(new Channel("c1", "other", false)));
    }

    @Test
    void getChannelThrowsForMissingId() {
        assertThrows(NoSuchElementException.class, () -> workspace.getChannel("c1"));
    }

    @Test
    void removedChannelIsGone() {
        workspace.addChannel(publicChannel);

        workspace.removeChannel(publicChannel);

        assertFalse(workspace.containsChannel("c1"));
        assertTrue(workspace.getAllChannels().isEmpty());
    }

    @Test
    void removingMissingChannelThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspace.removeChannel(publicChannel));
    }

    @Test
    public void canPostGivesTrue() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);

        assertTrue(workspace.canPost(alice, publicChannel));
    }

    @Test
    public void canPostGivesFalseIfChannelRemoved() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        workspace.removeChannel(publicChannel);

        assertFalse(workspace.canPost(alice, publicChannel));
    }

    // --- access ---

    @Test
    void newProfileHasNoAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void addProfileAccessGivesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);

        workspace.addProfileAccess(alice, privateChannel);

        assertTrue(workspace.hasProfileAccess(alice, privateChannel));
        assertEquals(List.of(privateChannel), workspace.getProfileAccess(alice));
    }

    @Test
    void addProfileAccessKeepsEarlierChannels() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);

        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, privateChannel);

        assertEquals(Set.of(publicChannel, privateChannel),
                new HashSet<>(workspace.getProfileAccess(alice)));
    }

    @Test
    void addProfileAccessTwiceDoesNotDuplicate() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        assertEquals(1, workspace.getProfileAccess(alice).size());
    }

    @Test
    void addProfileAccessThrowsForProfileNotInWorkspace() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfileAccess(alice, publicChannel));
    }

    @Test
    void addProfileAccessThrowsForChannelNotInWorkspace() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfileAccess(alice, publicChannel));
    }

    @Test
    void getProfileAccessCannotBeModified() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        List<Channel> channels = workspace.getProfileAccess(alice);

        assertThrows(UnsupportedOperationException.class, () -> channels.add(privateChannel));
    }

    @Test
    void accessIsPerProfile() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);

        workspace.addProfileAccess(alice, publicChannel);

        assertFalse(workspace.hasProfileAccess(bob, publicChannel));
    }

    // A public channel in the workspace does not by itself give access.
    @Test
    void publicChannelDoesNotGiveAccessWithoutJoining() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removeProfileAccessRemovesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        workspace.revokeAccess(alice, publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void removeProfileAccessWithoutAccessDoesNothing() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertDoesNotThrow(() -> workspace.revokeAccess(alice, publicChannel));
        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removeProfileAccessKeepsOtherChannels() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, privateChannel);

        workspace.revokeAccess(alice, publicChannel);

        assertEquals(List.of(privateChannel), workspace.getProfileAccess(alice));
    }

    // --- removing profile/channel also removes access ---

    @Test
    void removingProfileRemovesItsAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        workspace.removeProfile(alice);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void readdedProfileDoesNotGetOldAccessBack() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.removeProfile(alice);

        workspace.addProfile(alice);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingChannelRemovesAccessForAllProfiles() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(bob, publicChannel);
        workspace.addProfileAccess(bob, privateChannel);

        workspace.removeChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertFalse(workspace.hasProfileAccess(bob, publicChannel));
        assertEquals(List.of(privateChannel), workspace.getProfileAccess(bob));
    }

    // --- joinChannel ---

    @Test
    void joiningPublicChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        workspace.joinChannel(alice, publicChannel);

        assertTrue(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPrivateChannelThrows() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, privateChannel));
        assertFalse(workspace.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void joiningChannelNotInWorkspaceThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, publicChannel));
    }

    @Test
    void joiningWithProfileNotInWorkspaceThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, publicChannel));
    }

    // --- inviteToChannel ---

    @Test
    void invitingToPrivateChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, privateChannel);

        workspace.inviteToChannel(alice, bob, privateChannel);

        assertTrue(workspace.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingToPublicChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);

        workspace.inviteToChannel(alice, bob, publicChannel);

        assertTrue(workspace.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void invitingWithoutAccessThrows() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.inviteToChannel(alice, bob, privateChannel));
        assertFalse(workspace.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingProfileNotInWorkspaceThrows() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.inviteToChannel(alice, bob, privateChannel));
    }
}
