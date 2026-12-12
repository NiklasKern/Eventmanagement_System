package cucumber.application.services;

import at.fhv.eventmangement.application.dto.EventCategoryDto;
import at.fhv.eventmangement.application.form.EventCategoryForm;
import at.fhv.eventmangement.application.mappers.EventCategoryMapper;
import at.fhv.eventmangement.application.services.impl.EventCategoryServiceImpl;
import at.fhv.eventmangement.domain.exceptions.EventCategoryAlreadyExistsException;
import at.fhv.eventmangement.domain.model.EventCategory;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class EventCategoryServiceTest {

    private final EventCategoryRepository repository = mock(EventCategoryRepository.class);
    private final EventCategoryMapper mapper = mock(EventCategoryMapper.class);
    private final EventCategoryServiceImpl service = new EventCategoryServiceImpl(repository, mapper);

    private List<EventCategoryDto> listed;
    private EventCategoryAlreadyExistsException error;

    @Given("the category {string} exists")
    public void theCategoryExists(String name) {
        EventCategory category = new EventCategory(name);
        EventCategoryDto dto = new EventCategoryDto(category.getId(), name);
        when(repository.findAll()).thenReturn(List.of(category));
        when(mapper.toDto(category)).thenReturn(dto);
        when(repository.existsByCategoryNameIgnoreCase(name)).thenReturn(true);
    }

    @Given("no category named {string} exists")
    public void noCategoryNamed(String name) {
        when(repository.existsByCategoryNameIgnoreCase(name)).thenReturn(false);
    }

    @When("I list all categories")
    public void iListAllCategories() {
        listed = service.getAllEventCategories();
    }

    @When("I add the category {string}")
    public void iAddTheCategory(String name) {
        try {
            service.addCategory(new EventCategoryForm(name));
        } catch (EventCategoryAlreadyExistsException e) {
            error = e;
        }
    }

    @Then("I get the category {string}")
    public void iGetTheCategory(String name) {
        assertThat(listed).extracting(EventCategoryDto::categoryName).containsExactly(name);
    }

    @Then("the category {string} is saved")
    public void theCategoryIsSaved(String name) {
        ArgumentCaptor<EventCategory> captor = ArgumentCaptor.forClass(EventCategory.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCategoryName()).isEqualTo(name);
        assertThat(captor.getValue().getId()).isNull();
    }

    @Then("I get the error {string}")
    public void iGetTheError(String message) {
        assertThat(error).isNotNull().hasMessage(message);
    }

    @Then("nothing is saved")
    public void nothingIsSaved() {
        verify(repository, never()).save(any());
    }
}