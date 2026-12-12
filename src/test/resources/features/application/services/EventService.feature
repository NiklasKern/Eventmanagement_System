Feature: Event service
  Providers manage their own events. Users with EDIT_ALL_EVENTS manage all events.

  Background:
    Given an event category "Hiking" is available

  # Listing events

  Scenario: All events are listed
    Given the events "A" and "B" exist
    When I list all events
    Then I get the events "A" and "B" in this order

  Scenario: No events exist
    Given there are no events
    When I list all events
    Then I get no events

  Scenario: A provider sees only the own events
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Own" belongs to the organizer "test-organizer"
    When I list my managed events
    Then I get only the event "Own"
    And the list of all events is not read

  Scenario: A user with EDIT_ALL_EVENTS sees everything
    Given I am logged in as "provider" with the organizer "none" and the permissions "EDIT_ALL_EVENTS"
    And there are no events
    When I list my managed events
    Then I get no events
    And all events are read from the repository

  Scenario: An account without an organizer sees nothing
    Given I am logged in as "provider" with the organizer "none" and the permissions "EVENT_CREATE"
    When I list my managed events
    Then I get no events
    And the list of all events is not read

  # Adding events

  Scenario: The event is saved for the organizer of the logged-in account
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I add the event
    Then the saved event has no id yet
    And the saved event has the name "Summer Hike", the description "A nice walk" and the location "Dornbirn"
    And the saved event has the price 25.00 and allows 3 to 20 participants
    And the saved event has one date copied from the form and linked to the event
    And the saved event is active
    And the saved event belongs to the category "Hiking"
    And the saved event belongs to the organizer "test-organizer"

  Scenario: The result is the event as stored in the database
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I add the event
    Then the result is the DTO of the event as stored in the database

  Scenario: A missing description is stored as empty text
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And the event form has no description
    When I add the event
    Then the saved event has an empty description

  Scenario: Minimum and maximum participants may be equal
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And the event form allows exactly 10 participants
    When I add the event
    Then the event is saved

  Scenario: A user with EDIT_ALL_EVENTS may choose the organizer
    Given I am logged in as "provider" with the organizer "none" and the permissions "EVENT_CREATE, EDIT_ALL_EVENTS"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And the event form chooses the organizer "Alpine Tours"
    When I add the event
    Then the saved event belongs to the organizer "Alpine Tours"

  Scenario: A provider cannot choose another organizer
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And the event form chooses the organizer "Alpine Tours"
    When I add the event
    Then the saved event belongs to the organizer "test-organizer"
    And the chosen organizer is not looked up

  # Adding events: rejected input

  Scenario: A duplicate event name is rejected
    Given an event named "Summer Hike" already exists
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I add the event
    Then the request fails with "EventAlreadyExistsException" and the message "event name already exists"
    And no event is saved

  Scenario: An unknown category is rejected
    Given I fill in the event form for "Summer Hike" in the category "Skiing"
    When I add the event
    Then the request fails with "EventCategoryNotFoundException" and the message "unknown category"
    And no event is saved

  Scenario: A provider without an organizer is told to contact an administrator
    Given I am logged in as "provider" with the organizer "none" and the permissions "EVENT_CREATE"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I add the event
    Then the request fails with "EventOrganizerNotFoundException"
    And the message contains "not linked to an event organizer"
    And the message contains "contact an administrator"
    And no event is saved

  Scenario: A user with EDIT_ALL_EVENTS must choose an organizer
    Given I am logged in as "provider" with the organizer "none" and the permissions "EVENT_CREATE, EDIT_ALL_EVENTS"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I add the event
    Then the request fails with "EventOrganizerNotFoundException" and the message "Please choose an organizer"
    And no event is saved

  # Who can create events

  Scenario Outline: Who can create events
    Given I am logged in as "provider" with the organizer "<organizer>" and the permissions "<permissions>"
    When I ask whether I can create events
    Then the answer is "<answer>"

    Examples:
      | organizer      | permissions                   | answer |
      | test-organizer | EVENT_CREATE                  | yes    |
      | none           | EVENT_CREATE                  | no     |
      | none           | EVENT_CREATE, EDIT_ALL_EVENTS | yes    |

  Scenario: An unknown user cannot create events
    Given the user "ghost" has no account
    When I ask whether I can create events
    Then the answer is "no"

  # Opening the edit form

  Scenario: A foreign event cannot be opened for editing
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Foreign Hike" belongs to the organizer "Alpine Tours"
    When I open the event "Foreign Hike" for editing
    Then the request fails with "NotEventOwnerException"

  # Updating events

  Scenario: Only successfully notified customers are listed after an update
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Summer Hike" belongs to the organizer "test-organizer"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And changing the event "Summer Hike" affects the customers "Anna" and "Bernd"
    And the update notification to "Anna" succeeds
    And the update notification to "Bernd" fails
    When I update the event "Summer Hike"
    Then the notified customers are "Anna"

  Scenario: A failing update sends no notification
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Summer Hike" belongs to the organizer "test-organizer"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And changing the event "Summer Hike" fails because the name is already taken
    When I update the event "Summer Hike"
    Then the request fails with "EventAlreadyExistsException"
    And no notification is sent

  Scenario: A foreign event is rejected before anything is updated
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Foreign Hike" belongs to the organizer "Alpine Tours"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    When I update the event "Foreign Hike"
    Then the request fails with "NotEventOwnerException"
    And the event "Foreign Hike" was not changed

  Scenario: A user with EDIT_ALL_EVENTS may update a foreign event
    Given I am logged in as "provider" with the organizer "none" and the permissions "EDIT_ALL_EVENTS"
    And the event "Foreign Hike" belongs to the organizer "Alpine Tours"
    And I fill in the event form for "Summer Hike" in the category "Hiking"
    And changing the event "Foreign Hike" affects no customers
    When I update the event "Foreign Hike"
    Then no customers are listed as notified
    And the event "Foreign Hike" was changed

  # Cancelling events

  Scenario: Only successfully notified customers are listed after a cancellation
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Summer Hike" belongs to the organizer "test-organizer"
    And cancelling the event "Summer Hike" affects the customers "Anna" and "Bernd"
    And the cancellation notification to "Anna" succeeds
    And the cancellation notification to "Bernd" fails
    When I cancel the event "Summer Hike"
    Then the result shows the cancelled event
    And the notified customers are "Anna"

  Scenario: A failing cancellation sends no notification
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Summer Hike" belongs to the organizer "test-organizer"
    And cancelling the event "Summer Hike" fails because it is already cancelled
    When I cancel the event "Summer Hike"
    Then the request fails with "EventAlreadyCancelledException"
    And no notification is sent

  Scenario: A foreign event is rejected before anything is cancelled
    Given I am logged in as "provider" with the organizer "test-organizer" and the permissions "EDIT_OWN_EVENTS"
    And the event "Foreign Hike" belongs to the organizer "Alpine Tours"
    When I cancel the event "Foreign Hike"
    Then the request fails with "NotEventOwnerException"
    And the event "Foreign Hike" was not cancelled
    And no notification is sent