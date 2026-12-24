package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.adapter.in.web.v1.ScheduleGridV1.GridCellV1;
import br.com.easyescala.scheduling.domain.preview.AssignmentPreview;
import java.util.List;

record AssignmentPreviewV1(List<GridCellV1> days, List<ViolationV1> violations) {

    static AssignmentPreviewV1 from(AssignmentPreview preview) {
        return new AssignmentPreviewV1(preview.days().stream().map(GridRowsV1::cell).toList(),
                preview.violations().stream().map(ViolationV1::from).toList());
    }
}
