package at.fhv.eventmangement.presentation.rest;

import at.fhv.eventmangement.application.dto.ContactInfoDto;
import at.fhv.eventmangement.application.dto.EventCategoryDto;
import at.fhv.eventmangement.application.dto.EventDateDto;
import at.fhv.eventmangement.application.dto.EventDto;
import at.fhv.eventmangement.application.dto.EventOrganizerDto;
import at.fhv.eventmangement.application.services.EventService;
import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.IDs.EventDateId;
import at.fhv.eventmangement.domain.IDs.EventId;
import at.fhv.eventmangement.domain.IDs.EventOrganizerId;
import at.fhv.eventmangement.domain.exceptions.EventNotFoundException;
import at.fhv.eventmangement.presentation.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * REST API tests (GlobalExceptionHandler).
 */
@WebMvcTest(EventRestController.class)
@Import(SecurityConfig.class)
@WithMockUser(authorities = {"EVENT_VIEW", "EDIT_ALL_EVENTS"})
class EventRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Test
    void getEvents_returnsEventsAsJson() throws Exception {
        UUID id = UUID.randomUUID();
        EventDto event = new EventDto(new EventId(id), "Summer Hike", "A nice walk", "Dornbirn",
                new BigDecimal("150.00"), 5, 50, "ACTIVE",
                new EventCategoryDto(new EventCategoryId(UUID.randomUUID()), "Hiking"),
                new EventOrganizerDto(new EventOrganizerId(UUID.randomUUID()), new ContactInfoDto("Alpine Club", "Street 1", "a@b.at")),
                List.of(new EventDateDto(new EventDateId(UUID.randomUUID()),
                        LocalDateTime.of(2027, 1, 10, 17, 0),
                        LocalDateTime.of(2027, 1, 10, 20, 0))));
        when(eventService.getAllEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id.id").value(id.toString()))
                .andExpect(jsonPath("$[0].name").value("Summer Hike"))
                .andExpect(jsonPath("$[0].location").value("Dornbirn"))
                .andExpect(jsonPath("$[0].price").value(150.00))
                .andExpect(jsonPath("$[0].minParticipants").value(5))
                .andExpect(jsonPath("$[0].maxParticipants").value(50))
                .andExpect(jsonPath("$[0].eventStatus").value("ACTIVE"))
                .andExpect(jsonPath("$[0].eventCategory.categoryName").value("Hiking"))
                .andExpect(jsonPath("$[0].eventOrganizer.contactInfo.name").value("Alpine Club"))
                .andExpect(jsonPath("$[0].eventDates.length()").value(1))
                .andExpect(jsonPath("$[0].eventDates[0].startTime").value("2027-01-10T17:00:00"));
    }

    @Test
    void getEvents_returnsEmptyArrayWhenNoEvents() throws Exception {
        when(eventService.getAllEvents()).thenReturn(List.of());

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unexpectedError_returns500WithoutInternalDetails() throws Exception {
        when(eventService.getAllEvents()).thenThrow(new IllegalStateException("database password is wrong"));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }

    @Test
    void getEventInfo_returnsEventAsJson() throws Exception {
        UUID id = UUID.randomUUID();
        when(eventService.getEventById(new EventId(id))).thenReturn(sampleEvent(id));

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Summer Hike"))
                .andExpect(jsonPath("$.eventCategory.categoryName").value("Hiking"))
                .andExpect(jsonPath("$.eventDates.length()").value(1));
    }

    @Test
    void getEventInfo_unknownEvent_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(eventService.getEventById(new EventId(id))).thenThrow(new EventNotFoundException());

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("event does not exist"));
    }

    @Test
    void getEventInfo_invalidId_returns400() throws Exception {
        mockMvc.perform(get("/api/events/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    private static EventDto sampleEvent(UUID id) {
        return new EventDto(new EventId(id), "Summer Hike", "A nice walk", "Dornbirn",
                new BigDecimal("150.00"), 5, 50, "ACTIVE",
                new EventCategoryDto(new EventCategoryId(UUID.randomUUID()), "Hiking"),
                new EventOrganizerDto(new EventOrganizerId(UUID.randomUUID()), new ContactInfoDto("Alpine Club", "Street 1", "a@b.at")),
                List.of(new EventDateDto(new EventDateId(UUID.randomUUID()),
                        LocalDateTime.of(2027, 1, 10, 17, 0),
                        LocalDateTime.of(2027, 1, 10, 20, 0))));
    }
}