Feature: Security setup
  At startup the built-in roles and a first admin account are created if they are missing.

  Scenario: All seven built-in roles are created on an empty database
    Given no built-in role exists yet
    When the built-in roles are set up
    Then exactly the seven built-in roles are created
    And all created roles are marked as built in
    And the administrator role is created with every permission

  Scenario: Existing built-in roles are left alone
    Given all built-in roles already exist
    When the built-in roles are set up
    Then no role is created

  Scenario: No new admin account is created when an enabled one exists
    Given the administrator role is stored
    And an enabled administrator account exists
    When the admin account is set up for "admin" with the password "Admin#2026"
    Then no account is created

  Scenario: An admin account is created when none exists
    Given the administrator role is stored
    And no enabled administrator account exists
    When the admin account is set up for "admin" with the password "Admin#2026"
    Then an account is created with the user name "admin", the password "Admin#2026" and the administrator role

  Scenario: Setup fails with a clear message when no admin password is configured
    Given the administrator role is stored
    And no enabled administrator account exists
    When the admin account is set up for "admin" with the password ""
    Then the setup fails with "IllegalStateException" and a message containing "app.security.admin.password"
    And no account is created