Feature: Role service
  Roles bundle permissions. Built-in roles and roles that are in use are protected.

  Scenario: A new role is saved with a trimmed name and its permissions
    When I create the role "  Auditor " described as "reads things" with the permissions "VIEW_ALL_BOOKINGS"
    Then the saved role is called "Auditor"
    And the saved role has exactly the permissions "VIEW_ALL_BOOKINGS"
    And the saved role is not built in

  Scenario: A duplicate role name is rejected
    Given a role named "Auditor" already exists
    When I create the role "Auditor" with no description and no permissions
    Then the role request is rejected with "RoleAlreadyExistsException"

  Scenario: The administrator role must keep its management permissions
    Given the built-in administrator role exists with all permissions
    When I update the administrator role, keeping its name, to the permissions "EVENT_VIEW"
    Then the role request is rejected with "ProtectedRoleException"
    And the role is not saved

  Scenario: Changed permissions are passed on to everyone with that role
    Given the role "Auditor" exists with the permissions "EVENT_VIEW"
    And the accounts "anna" and "ben" have the role "Auditor"
    When I update the role "Auditor" to the name "Auditor", the description "reads things" and the permissions "EVENT_VIEW, VIEW_ALL_BOOKINGS"
    Then the sessions of "anna" and "ben" get the permissions "EVENT_VIEW, VIEW_ALL_BOOKINGS"

  Scenario: A rename changes no sessions
    Given the role "Auditor" exists with the permissions "EVENT_VIEW"
    When I update the role "Auditor" to the name "Reviewer", the description "new name" and the permissions "EVENT_VIEW"
    Then no session permissions are changed

  Scenario: A built-in role cannot be deleted
    Given the built-in customer role exists
    When I delete the customer role
    Then the role request is rejected with "ProtectedRoleException"
    And no role is deleted

  Scenario: A role that is still assigned cannot be deleted
    Given the custom role "Auditor" exists
    And 3 accounts have the role "Auditor"
    When I delete the role "Auditor"
    Then the role request is rejected with "RoleInUseException"
    And no role is deleted

  Scenario: An unused custom role is deleted
    Given the custom role "Auditor" exists
    And no account has the role "Auditor"
    When I delete the role "Auditor"
    Then the role "Auditor" is deleted