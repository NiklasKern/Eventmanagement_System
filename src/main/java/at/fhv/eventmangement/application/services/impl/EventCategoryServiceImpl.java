package at.fhv.eventmangement.application.services.impl;

import at.fhv.eventmangement.application.dto.EventCategoryDto;
import at.fhv.eventmangement.application.mappers.EventCategoryMapper;
import at.fhv.eventmangement.application.form.EventCategoryForm;
import at.fhv.eventmangement.domain.model.EventCategoryBuilder;
import at.fhv.eventmangement.domain.exceptions.EventCategoryAlreadyExistsException;
import at.fhv.eventmangement.domain.repositories.EventCategoryRepository;
import at.fhv.eventmangement.application.services.EventCategoryService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EventCategoryServiceImpl implements EventCategoryService {

    private final EventCategoryRepository eventCategoryRepository;
    private final EventCategoryMapper eventCategoryMapper;

    public EventCategoryServiceImpl(EventCategoryRepository eventCategoryRepository, EventCategoryMapper eventCategoryMapper) {
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventCategoryMapper = eventCategoryMapper;
    }

    @Override
    public List<EventCategoryDto> getAllEventCategories() {
        return eventCategoryRepository.findAll().stream().map(eventCategoryMapper::toDto).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addCategory(EventCategoryForm form) throws EventCategoryAlreadyExistsException {
        String name = form.getCategoryName().trim();

        if (eventCategoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new EventCategoryAlreadyExistsException();
        }

        eventCategoryRepository.save(EventCategoryBuilder.eventCategory()
                .categoryName(name)
                .build());
    }

}
