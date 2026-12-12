Feature: Event form validation
  The event form checks mandatory fields, positive numbers, the participant limits and future dates.

  Scenario: A valid form has no errors
    Given a valid form
    When the form is validated
    Then the form has no errors

  Scenario: An empty form reports every mandatory field
    Given an empty form
    When the form is validated
    Then the form reports these errors
      | field           | message                      |
      | name            | please fill mandatory fields |
      | location        | please fill mandatory fields |
      | eventDates      | please add at least one date |
      | price           | please fill mandatory fields |
      | minParticipants | please fill mandatory fields |
      | maxParticipants | please fill mandatory fields |
      | eventCategoryId | please fill mandatory fields |

  Scenario: The description is optional
    Given a valid form
    And the form has no description
    When the form is validated
    Then the field "description" has no error

  Scenario: A blank name is rejected
    Given a valid form
    And the form field "name" is set to "   "
    When the form is validated
    Then the field "name" has the error "please fill mandatory fields"

  Scenario: A blank location is rejected
    Given a valid form
    And the form field "location" is set to ""
    When the form is validated
    Then the field "location" has the error "please fill mandatory fields"

  Scenario Outline: A price that is not greater than zero is rejected
    Given a valid form
    And the form field "price" is set to "<price>"
    When the form is validated
    Then the field "price" has the error "must be greater than 0"

    Examples:
      | price |
      | 0     |
      | -5    |

  Scenario: The smallest price of 0.01 is accepted
    Given a valid form
    And the form field "price" is set to "0.01"
    When the form is validated
    Then the field "price" has no error

  Scenario Outline: A participant limit of zero is rejected
    Given a valid form
    And the form field "<field>" is set to "0"
    When the form is validated
    Then the field "<field>" has the error "must be greater than 0"

    Examples:
      | field           |
      | maxParticipants |
      | minParticipants |

  Scenario: A date in the past is rejected
    Given a valid form
    And the form has a single date that started 1 day ago and lasts 3 hours
    When the form is validated
    Then the field "eventDates[0].startTime" has the error "Date has to be in the future"

  Scenario: A minimum above the maximum is rejected
    Given a valid form
    And the form field "minParticipants" is set to "30"
    And the form field "maxParticipants" is set to "20"
    When the form is validated
    Then the field "maxParticipantsValid" has the error "must not be less than minimum participants"