package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class ChannelAccessTests {
    private ChannelAccess channelAccess;
    private Profile alice;
    private Profile bob;
    private Channel publicChannel;
    private Channel privateChannel;


    @BeforeEach
    void setUp() {
        channelAccess = new ChannelAccess();
        alice = new Profile("p1", "Alice");
        bob = new Profile("p2", "Bob");
        publicChannel = new Channel("c1", "general", true);
        privateChannel = new Channel("c2", "secret", false);
    }



    @Test
    void addingProfileDoseNotGiveChannelAccess(){
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfile(bob);

        assertTrue(channelAccess.getProfileAccess(bob).isEmpty());
    }

    @Test
    void addingProfileAccessGivesProfileAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingChannelRemovesAccessToEveryone() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeChannel(publicChannel);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void removingProfileDoesntRemoveAccessToOtherChannels() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeProfile(bob);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingProfileRemovesItsOwnAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        channelAccess.removeProfile(alice);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
        assertTrue(channelAccess.getProfileAccess(alice).isEmpty());
    }

    @Test
    void removedProfileHasNoAccessWhenAddedAgain() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        channelAccess.removeProfile(alice);
        channelAccess.addProfile(alice);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPublicChannelGivesAccess() {
        channelAccess.addProfile(alice);

        channelAccess.joinChannel(alice, publicChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPrivateChannelThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.joinChannel(alice, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void inviterWithAccessGivesInviteeAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);

        channelAccess.inviteToChannel(alice, bob, privateChannel);

        assertTrue(channelAccess.hasProfileAccess(bob, privateChannel));
        assertTrue(channelAccess.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void inviterWithoutAccessThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void unknownInviterThrowsAndGivesNoAccess() {
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingNullProfileThrows() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, null, privateChannel));
    }

    @Test
    void invitingToNullChannelThrows() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, null));
    }

    @Test
    void revokingAccessOnlyRemovesGivenChannel() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(alice, privateChannel);
        channelAccess.addProfileAccess(bob, publicChannel);

        channelAccess.revokeAccess(alice, publicChannel);

        assertEquals(List.of(privateChannel), channelAccess.getProfileAccess(alice));
        assertTrue(channelAccess.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void revokingAccessFromNullProfileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(null, publicChannel));
    }

    @Test
    void revokingAccessToNullChannelThrows() {
        channelAccess.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(alice, null));
    }


    @Test
    void revokingAccessFromUnknownProfileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(alice, publicChannel));
    }

    @Test
    void permittedProfilesAreOnlyThoseWithAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);
        channelAccess.addProfileAccess(bob, publicChannel);

        assertEquals(List.of(alice), channelAccess.getPermittedProfiles(privateChannel));
    }

    @Test
    void channelWithoutMembersHasNoPermittedProfiles() {
        channelAccess.addProfile(alice);

        assertTrue(channelAccess.getPermittedProfiles(publicChannel).isEmpty());
    }

    @Test
    void addingAccessForUnknownProfileThrowsAndGivesNoAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addProfileAccess(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningWithUnknownProfileThrowsAndGivesNoAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.joinChannel(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void invitingUnknownProfileThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void revokingAccessGivesFalsFromHasProfileAccess(){
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.revokeAccess(alice, publicChannel);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

}
