package br.com.easyescala.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.easyescala.company.CompanyService;
import br.com.easyescala.company.CompanySummary;
import br.com.easyescala.identity.data.UserRepository;
import br.com.easyescala.shared.error.NotFoundException;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import br.com.easyescala.support.CompanyFixture;
import br.com.easyescala.support.IntegrationTest;
import br.com.easyescala.support.UserFixture;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

class NotificationServiceIT extends IntegrationTest {

    private static final PageRequest FIRST_PAGE = PageRequest.of(0, 20);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private UserRepository users;

    private CompanySummary company;
    private UUID user;

    @BeforeEach
    void setUp() {
        company = CompanyFixture.create(companyService);
        user = UserFixture.createMember(users);
        TenantContext.set(AccessScope.companyAdmin(user, company.id()));
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldListUnreadNotificationWhenCreated() {
        notificationService.notify(newNotification(user, "Teste grátis acaba em 7 dias"));

        var unread = notificationService.listFor(user, true, FIRST_PAGE);

        assertThat(unread.getContent()).extracting(NotificationView::title).containsExactly("Teste grátis acaba em 7 dias");
    }

    @Test
    void shouldLeaveUnreadListWhenMarkedAsRead() {
        var created = notificationService.notify(newNotification(user, "Aviso"));

        notificationService.markRead(created.id(), user);

        assertThat(notificationService.listFor(user, true, FIRST_PAGE).getContent()).isEmpty();
        assertThat(notificationService.listFor(user, false, FIRST_PAGE).getContent())
                .singleElement().satisfies(view -> assertThat(view.readAt()).isNotNull());
    }

    @Test
    void shouldNotFindNotificationOfAnotherUser() {
        var created = notificationService.notify(newNotification(user, "Só meu"));

        assertThatThrownBy(() -> notificationService.markRead(created.id(), UserFixture.createMember(users)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldHideNotificationOfAnotherCompany() {
        notificationService.notify(newNotification(user, "Da empresa A"));
        var otherCompany = CompanyFixture.create(companyService);
        TenantContext.set(AccessScope.companyAdmin(user, otherCompany.id()));

        var visible = notificationService.listFor(user, false, FIRST_PAGE);

        assertThat(visible.getContent()).isEmpty();
    }

    private NewNotification newNotification(UUID recipient, String title) {
        return new NewNotification(company.id(), recipient, "TRIAL_ENDING", title, "Corpo do aviso");
    }
}
