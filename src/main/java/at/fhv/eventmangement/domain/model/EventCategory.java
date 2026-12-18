package at.fhv.eventmangement.domain.model;

import at.fhv.eventmangement.domain.IDs.EventCategoryId;
import at.fhv.eventmangement.domain.exceptions.DomainValidationException;
import at.fhv.eventmangement.domain.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EventCategory {
    private EventCategoryId id;
    private String categoryName;
    private LocalDateTime created;
    private LocalDateTime updated;

    public EventCategory(Builder b) {
        this.id = b.id;
        this.categoryName = b.categoryName;
        this.created = b.created;
        this.updated = b.updated;
    }

    public static Builder builder(){
        return new Builder();
    }

    public EventCategoryId getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public static final class Builder
    {
        private EventCategoryId id;
        private String categoryName;
        private LocalDateTime created;
        private LocalDateTime updated;

        public Builder setId(EventCategoryId id) {
            this.id = id;
            return this;
        }

        public Builder setCategoryName(String categoryName) {
            this.categoryName = categoryName;
            return this;
        }

        public Builder setCreated(LocalDateTime created) {
            this.created = created;
            return this;
        }

        public Builder setUpdated(LocalDateTime updated) {
            this.updated = updated;
            return this;
        }

        public EventCategory build()
        {
            List<ValidationError> errors = new ArrayList<>();

            if(categoryName == null || categoryName.isBlank())
            {
                errors.add(new ValidationError("categoryName","must not be empty"));
            }

            if (!errors.isEmpty()) {
                throw new DomainValidationException("EventCategory", errors);
            }

            return new EventCategory(this);
        }
    }
}
