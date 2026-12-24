package br.com.easyescala.scheduling.application.port.in;

import br.com.easyescala.scheduling.application.port.in.AssignPatternUseCase.NewAssignment;
import br.com.easyescala.scheduling.domain.preview.AssignmentPreview;
import br.com.easyescala.shared.tenant.AccessScope;

/**
 * Shows the first weeks of a pattern for an employee before it is assigned. Nothing is saved.
 */
public interface PreviewAssignmentUseCase {

    AssignmentPreview preview(AccessScope scope, NewAssignment request);
}
