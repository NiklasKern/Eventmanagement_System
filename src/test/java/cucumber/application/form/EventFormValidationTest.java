package cucumber.application.form;

import at.fhv.eventmangement.application.form.EventDateForm;
import at.fhv.eventmangement.application.form.EventForm;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.AfterAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class EventFormValidationTest {

    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    private EventForm form;
    private Map<String, String> errors;

    // Given

    @Given("a valid form")
    public void aValidForm() {
        form = EventForm.builder()
                .name("Summer Hike")
                .description("A nice walk")
                .location("Dornbirn")
                .eventDates(List.of(EventDateForm.builder()
                        .startTime(LocalDateTime.now().plusDays(10))
                        .endTime(LocalDateTime.now().plusDays(10).plusHours(3))
                        .build()))
                .price(new BigDecimal("25.00"))
                .minParticipants(3)
                .maxParticipants(20)
                .eventCategoryId(UUID.randomUUID())
                .build();
    }

    @Given("an empty form")
    public void anEmptyForm() {
        form = new EventForm();
    }

    @Given("the form has no description")
    public void noDescription() {
        form.setDescription(null);
    }

    @Given("the form field {string} is set to {string}")
    public void fieldIsSetTo(String field, String value) {
        switch (field) {
            case "name" -> form.setName(value);
            case "location" -> form.setLocation(value);
            case "price" -> form.setPrice(new BigDecimal(value));
            case "minParticipants" -> form.setMinParticipants(Integer.valueOf(value));
            case "maxParticipants" -> form.setMaxParticipants(Integer.valueOf(value));
            default -> throw new IllegalArgumentException("Unknown form field: " + field);
        }
    }

    @Given("the form has a single date that started {int} day(s) ago and lasts {int} hours")
    public void singlePastDate(int daysAgo, int hours) {
        LocalDateTime start = LocalDateTime.now().minusDays(daysAgo);
        form.setEventDates(List.of(EventDateForm.builder()
                .startTime(start)
                .endTime(start.plusHours(hours))
                .build()));
    }

    // When

    @When("the form is validated")
    public void theFormIsValidated() {
        Set<ConstraintViolation<EventForm>> violations = VALIDATOR.validate(form);
        // field name -> message, the first message per field
        errors = violations.stream().collect(Collectors.toMap(
                v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage,
                (first, second) -> first));
    }

    // Then

    @Then("the form has no errors")
    public void noErrors() {
        assertThat(errors).isEmpty();
    }

    @Then("the field {string} has the error {string}")
    public void fieldHasError(String field, String message) {
        assertThat(errors).containsEntry(field, message);
    }

    @Then("the field {string} has no error")
    public void fieldHasNoError(String field) {
        assertThat(errors).doesNotContainKey(field);
    }

    @Then("the form reports these errors")
    public void formReports(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            assertThat(errors).containsEntry(row.get("field"), row.get("message"));
        }
    }
}