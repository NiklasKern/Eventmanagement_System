package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.application.dto.EventCategoryDto;
import at.fhv.eventmangement.domain.exceptions.EventCategoryAlreadyExistsException;
import at.fhv.eventmangement.application.form.EventCategoryForm;

import java.util.List;

public interface EventCategoryService {
    List<EventCategoryDto> getAllEventCategories();
    void addCategory(EventCategoryForm form) throws EventCategoryAlreadyExistsException;
}
