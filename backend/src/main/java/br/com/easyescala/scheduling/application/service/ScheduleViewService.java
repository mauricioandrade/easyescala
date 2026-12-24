package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.scheduling.application.port.in.ScheduleRef;
import br.com.easyescala.scheduling.application.port.in.ScheduleView;
import br.com.easyescala.scheduling.application.port.in.ViewScheduleUseCase;
import br.com.easyescala.shared.tenant.AccessScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ScheduleViewService implements ViewScheduleUseCase {

    private final ScheduleOpener opener;
    private final ScheduleViewer viewer;

    ScheduleViewService(ScheduleOpener opener, ScheduleViewer viewer) {
        this.opener = opener;
        this.viewer = viewer;
    }

    @Override
    public ScheduleView view(AccessScope scope, ScheduleRef ref) {
        var open = opener.open(scope, ref);
        return viewer.view(scope.requireCompanyId(), open.month(), open.schedule());
    }
}
