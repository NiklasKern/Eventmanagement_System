package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Who may change which event (UserAccount.canEdit)
class UserAccountTest {

    private final EventOrganizer mine = EventOrganizer.create().setId(new EventOrganizerId(UUID.randomUUID()));
    private final EventOrganizer other = EventOrganizer.create().setId(new EventOrganizerId(UUID.randomUUID()));

    private static UserAccount account(EventOrganizer organizer, boolean enabled, Permissions... permissions) {
        Role role = Role.create().setName("Test").setPermissions(EnumSet.of(permissions[0], permissions));
        return UserAccount.create().setUsername("anna").setEnabled(enabled).setRole(role).setOrganizer(organizer);
    }

    private static Event eventOf(EventOrganizer organizer) {
        return Event.create().setName("Hike").setEventOrganizer(organizer);
    }

    @Test
    void editAll_canEditEveryEvent() {
        assertThat(account(null, true, Permissions.EDIT_ALL_EVENTS).canEdit(eventOf(other))).isTrue();
    }

    @Test
    void editOwn_canEditOwnEvent() {
        assertThat(account(mine, true, Permissions.EDIT_OWN_EVENTS).canEdit(eventOf(mine))).isTrue();
    }

    @Test
    void editOwn_cannotEditForeignEvent() {
        assertThat(account(mine, true, Permissions.EDIT_OWN_EVENTS).canEdit(eventOf(other))).isFalse();
    }

    @Test
    void editOwn_comparesIdsNotObjects() {
        EventOrganizer sameOrganizerLoadedAgain = EventOrganizer.create().setId(mine.getId());

        assertThat(account(mine, true, Permissions.EDIT_OWN_EVENTS).canEdit(eventOf(sameOrganizerLoadedAgain))).isTrue();
    }

    @Test
    void editOwn_withoutLinkedOrganizer_cannotEdit() {
        assertThat(account(null, true, Permissions.EDIT_OWN_EVENTS).canEdit(eventOf(mine))).isFalse();
    }

    @Test
    void editOwn_eventWithoutOrganizer_cannotEdit() {
        assertThat(account(mine, true, Permissions.EDIT_OWN_EVENTS).canEdit(eventOf(null))).isFalse();
    }

    @Test
    void withoutEditPermission_cannotEdit() {
        assertThat(account(mine, true, Permissions.EVENT_CREATE).canEdit(eventOf(mine))).isFalse();
    }

    @Test
    void disabledAccount_cannotEdit() {
        assertThat(account(mine, false, Permissions.EDIT_ALL_EVENTS).canEdit(eventOf(mine))).isFalse();
    }
}