Feature: Event organizer service
  Organizers are the companies and clubs that offer events.

  Scenario: An organizer is saved with trimmed name, address and email
    When I add the organizer " Alpine Club " with the address " Hauptstrasse 1 " and the email " info@alpine.at "
    Then the saved organizer has no id yet
    And the saved organizer has the name "Alpine Club", the address "Hauptstrasse 1" and the email "info@alpine.at"

  Scenario: A duplicate organizer name is rejected
    Given an organizer named "Alpine Club" already exists
    When I add the organizer "Alpine Club" with the address "Hauptstrasse 1" and the email "info@alpine.at"
    Then the organizer request is rejected with the message "organizer name already exists"
    And no organizer is saved

  Scenario: All organizers are returned as DTOs
    Given the organizers "Alpine Club" and "Valley Tours" are stored
    When I list all organizers
    Then I get the organizer DTOs of "Alpine Club" and "Valley Tours" in this order