package at.fhv.eventmangement.domain.exceptions;

import java.util.List;

public class DomainValidationException extends RuntimeException {

  private final List<ValidationError> errors;

  public DomainValidationException(String objectName, List<ValidationError> errors) {
    super(objectName + " is invalid: " + errors);
    this.errors = List.copyOf(errors);
  }

  public List<ValidationError> getErrors() {
    return errors;
  }
}
