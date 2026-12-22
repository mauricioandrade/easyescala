package br.com.easyescala.workforce.web.v1;

import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.workforce.service.MyEmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
class MeControllerV1 {

    private final MyEmployeeService myEmployeeService;

    MeControllerV1(MyEmployeeService myEmployeeService) {
        this.myEmployeeService = myEmployeeService;
    }

    @GetMapping("/employee")
    MyEmployeeV1 employee() {
        return MyEmployeeV1.from(myEmployeeService.find(TenantContext.scope().orElseThrow()));
    }
}
