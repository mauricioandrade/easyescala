package br.com.easyescala.billing.service;

import br.com.easyescala.billing.TrialMilestone;
import br.com.easyescala.billing.TrialMilestoneReached;
import br.com.easyescala.company.CompanyDirectory;
import br.com.easyescala.identity.AdminContact;
import br.com.easyescala.identity.CompanyAdminDirectory;
import br.com.easyescala.notification.EmailMessage;
import br.com.easyescala.notification.EmailSender;
import br.com.easyescala.notification.NewNotification;
import br.com.easyescala.notification.NotificationService;
import br.com.easyescala.shared.tenant.TenantContext;
import java.time.format.DateTimeFormatter;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class TrialMilestoneListener {

    private static final String TYPE = "TRIAL_ENDING";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String D7_TITLE = "Faltam 7 dias para o fim do teste grátis";
    private static final String D1_TITLE = "O teste grátis termina amanhã";
    private static final String BODY = """
            O teste grátis da empresa %s termina em %s. Depois dessa data, a empresa fica somente leitura: \
            vocês continuam vendo tudo, mas não conseguem fazer alterações até a assinatura ser ativada. \
            Fale com o suporte do EasyEscala para continuar.""";

    private final CompanyAdminDirectory adminDirectory;
    private final CompanyDirectory companyDirectory;
    private final NotificationService notificationService;
    private final EmailSender emailSender;

    TrialMilestoneListener(CompanyAdminDirectory adminDirectory, CompanyDirectory companyDirectory,
            NotificationService notificationService, EmailSender emailSender) {
        this.adminDirectory = adminDirectory;
        this.companyDirectory = companyDirectory;
        this.notificationService = notificationService;
        this.emailSender = emailSender;
    }

    @Async
    @TransactionalEventListener
    void on(TrialMilestoneReached event) {
        TenantContext.runAsSystem(() -> {
            var companyName = companyDirectory.findName(event.companyId()).orElse("");
            var title = event.milestone() == TrialMilestone.D1 ? D1_TITLE : D7_TITLE;
            var body = BODY.formatted(companyName, event.trialEndsOn().format(DATE));
            adminDirectory.activeAdmins(event.companyId()).forEach(admin -> warn(event, admin, title, body));
        });
    }

    private void warn(TrialMilestoneReached event, AdminContact admin, String title, String body) {
        var notification = new NewNotification(event.companyId(), admin.userId(), TYPE, title, body);
        if (notificationService.alreadySent(notification)) {
            return;
        }
        emailSender.send(new EmailMessage(admin.email(), title, "Olá, " + admin.name() + "!\n\n" + body + "\n"));
        notificationService.notify(notification);
    }
}
