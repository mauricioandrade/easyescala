package br.com.easyescala.scheduling.adapter.in.web.v1;

import br.com.easyescala.scheduling.domain.PatternTemplate;
import java.util.List;

record PatternTemplateV1(String key, String name, boolean twelveByThirtySix, boolean requiresAgreement,
        List<DayKindV1> positions) {

    enum DayKindV1 {
        WORK,
        REST
    }

    static PatternTemplateV1 from(PatternTemplate template) {
        var positions = template.workDays().stream().map(work -> work ? DayKindV1.WORK : DayKindV1.REST).toList();
        return new PatternTemplateV1(template.key(), template.key(), template.twelveByThirtySix(),
                template.requiresAgreement(), positions);
    }
}
