package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.exceptions.ProtectedRoleException;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoleTest {

    @Test
    void adminMustKeepRoleAndUserManagement() {
        Role admin = Role.create().setName(Role.ADMIN).setBuiltIn(true)
                .setPermissions(EnumSet.allOf(Permissions.class));

        assertThatThrownBy(() -> admin.changePermissions(EnumSet.of(Permissions.EVENT_VIEW)))
                .isInstanceOf(ProtectedRoleException.class);
    }

    @Test
    void builtInRoleCannotBeRenamed() {
        Role customer = Role.create().setName(Role.CUSTOMER).setBuiltIn(true);

        assertThatThrownBy(() -> customer.changeDetails("Client", "x"))
                .isInstanceOf(ProtectedRoleException.class);
    }

    @Test
    void disabledAccountHasNoPermissions() {
        Role customer = Role.create().setName(Role.CUSTOMER)
                .setPermissions(EnumSet.of(Permissions.BOOK_EVENTS));
        UserAccount account = UserAccount.create().setUsername("anna").setRole(customer).setEnabled(false);

        assertThat(account.hasPermission(Permissions.BOOK_EVENTS)).isFalse();
    }
}