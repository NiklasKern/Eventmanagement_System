Feature: User account service
  User accounts have a role and can be linked to a customer or an event organizer.
  The last enabled administrator is protected.

  # Creating accounts

  Scenario: A new account stores only the password hash and a lowercase user name
    Given a stored role of the kind "customer"
    And the password hasher turns "Secret#2026" into "$argon2id$fake"
    When I create a user account for " Anna " with the password "Secret#2026" and the role of the kind "customer"
    Then the saved user account is named "anna"
    And the saved user account stores the password hash "$argon2id$fake"
    And the saved user account is enabled and has the role of the kind "customer"

  Scenario: A taken user name is rejected
    Given the user name "anna" is already taken
    When I create a user account for "Anna" with the password "Secret#2026" and an unknown role
    Then the user account request is rejected with "UserAccountAlreadyExistsException"
    And no user account is saved

  Scenario: A customer that is already linked is rejected
    Given a stored role of the kind "customer"
    And a stored customer "Anna" that is already linked to an account
    When I create a user account for "second-login" with the password "Secret#2026", the role of the kind "customer" and the customer "Anna"
    Then the user account request is rejected with "AccountAlreadyLinkedException" and a message containing "customer"
    And no user account is saved

  Scenario: An organizer that is already linked is rejected
    Given a stored role of the kind "event provider"
    And a stored organizer "Alpine Club" that is already linked to an account
    When I create a user account for "second-provider" with the password "Secret#2026", the role of the kind "event provider" and the organizer "Alpine Club"
    Then the user account request is rejected with "AccountAlreadyLinkedException" and a message containing "organizer"
    And no user account is saved

  # Disabling accounts

  Scenario: The last enabled administrator cannot be disabled
    Given an enabled user account "root" with the role of the kind "administrator"
    And the role of the kind "administrator" has 1 enabled user account
    When I disable the user account "root"
    Then the user account request is rejected with "ProtectedRoleException"
    And no user account is saved
    And no session is ended

  Scenario: An administrator can be disabled when another one remains
    Given an enabled user account "root" with the role of the kind "administrator"
    And the role of the kind "administrator" has 2 enabled user accounts
    When I disable the user account "root"
    Then the user account "root" is disabled
    And the user account "root" was saved
    And the sessions of "root" are ended

  Scenario: A normal account is disabled and logged out
    Given an enabled user account "anna" with the role of the kind "customer"
    When I disable the user account "anna"
    Then the user account "anna" is disabled
    And the sessions of "anna" are ended

  # Changing the role

  Scenario: The last enabled administrator cannot be demoted
    Given an enabled user account "root" with the role of the kind "administrator"
    And a stored role of the kind "customer"
    And the role of the kind "administrator" has 1 enabled user account
    When I change the role of the user account "root" to the role of the kind "customer"
    Then the user account request is rejected with "ProtectedRoleException"
    And no session permissions are updated
    And no session is ended

  Scenario: A role change updates the permissions without a logout
    Given an enabled user account "anna" with the role of the kind "customer"
    And a stored role of the kind "event provider" with the permissions "EVENT_VIEW, EVENT_CREATE"
    When I change the role of the user account "anna" to the role of the kind "event provider"
    Then the user account "anna" has the role of the kind "event provider"
    And the session of "anna" gets the permissions "EVENT_VIEW, EVENT_CREATE"
    And no session is ended

  # Changing the password

  Scenario: A password change logs the account out
    Given an enabled user account "anna" with the role of the kind "customer"
    And the password hasher turns "Changed#2026" into "$argon2id$new"
    When I change the password of the user account "anna" to "Changed#2026"
    Then the user account "anna" has the password hash "$argon2id$new"
    And the sessions of "anna" are ended

  # Changing the links

  Scenario: A free customer can be linked
    Given an enabled user account "anna" with the role of the kind "customer"
    And a stored customer "Anna" that is not linked to any account
    When I change the links of the user account "anna" to the customer "Anna" and no organizer
    Then the user account "anna" is linked to the customer "Anna" and to no organizer
    And the user account "anna" was saved

  Scenario: Keeping the own customer is allowed
    Given an enabled user account "anna" with the role of the kind "customer"
    And the user account "anna" is already linked to the customer "Anna"
    When I change the links of the user account "anna" to the customer "Anna" and no organizer
    Then the user account "anna" is linked to the customer "Anna" and to no organizer
    And the customer is not checked against other accounts

  Scenario: The customer of another account is rejected
    Given an enabled user account "anna" with the role of the kind "customer"
    And a stored customer "Bernd" that is already linked to an account
    When I change the links of the user account "anna" to the customer "Bernd" and no organizer
    Then the user account request is rejected with "AccountAlreadyLinkedException"
    And no user account is saved

  Scenario: Passing no customer and no organizer removes the links
    Given an enabled user account "provider" with the role of the kind "event provider"
    And the user account "provider" is already linked to the organizer "Alpine Club"
    When I change the links of the user account "provider" to no customer and no organizer
    Then the user account "provider" is linked to no customer and to no organizer
    And the user account "provider" was saved