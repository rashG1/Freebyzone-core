package com.freebyzone.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

import com.freebyzone.auth.support.IntegrationTest;

class UserAdminTest extends IntegrationTest {

    private static final String USERS = "/api/auth/admin/users";

    @Autowired
    private AmqpAdmin broker;

    @Autowired
    private RabbitTemplate rabbit;

    @Test
    void onlyAdminsManageUsers() {
        Person customer = join("Kasun");
        send(HttpMethod.GET, USERS, customer, null).expectStatus().isForbidden();
        send(HttpMethod.DELETE, USERS + "/" + customer.id(), customer, null).expectStatus().isForbidden();
        send(HttpMethod.GET, USERS, null, null).expectStatus().isUnauthorized();
    }

    @Test
    void anAdminWhoLostTheRoleIsStoppedAtOnce() {
        Person admin = admin();
        jdbc.sql("DELETE FROM user_roles WHERE user_id = ? AND role = 'ADMIN'").param(admin.id()).update();
        send(HttpMethod.GET, USERS, admin, null).expectStatus().isForbidden();
    }

    @Test
    void usersAreFoundByNameOrPhone() {
        Person admin = admin();
        String name = "Dilshan 100%_" + UUID.randomUUID();
        Person dilshan = join(name);

        assertThat(search(admin, dilshan.phone().substring(1))).extracting("id").containsExactly(dilshan.id().toString());
        assertThat(search(admin, "DILSHAN 100%_")).extracting("name").contains(name);
        assertThat(search(admin, "dilshan_100")).isEmpty();
        assertThat(search(admin, "")).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void aSuspendedUserCannotUseTheAccountUntilItIsRestored() {
        Person admin = admin();
        Person kasun = join("Kasun");

        assertThat(read(send(HttpMethod.POST, USERS + "/" + kasun.id() + "/suspend", admin, null)))
                .containsEntry("status", "SUSPENDED");
        send(HttpMethod.GET, "/api/auth/me", kasun, null).expectStatus().isForbidden();
        send(HttpMethod.POST, "/api/auth/refresh", null, Map.of("refreshToken", kasun.refreshToken()))
                .expectStatus().isUnauthorized();
        send(HttpMethod.POST, "/api/auth/login", null, Map.of("phone", kasun.phone(), "password", password))
                .expectStatus().isForbidden();

        read(send(HttpMethod.POST, USERS + "/" + kasun.id() + "/restore", admin, null));
        assertThat(login(kasun.phone()).id()).isEqualTo(kasun.id());
    }

    @Test
    void deletingAUserRemovesPersonalDataAndTellsOtherServices() {
        Queue listener = new Queue("test." + UUID.randomUUID());
        broker.declareQueue(listener);
        broker.declareBinding(new Binding(listener.getName(), Binding.DestinationType.QUEUE,
                "freebyzone.events", "user.deleted", null));
        Person admin = admin();
        Person kasun = join("Kasun");

        send(HttpMethod.DELETE, USERS + "/" + kasun.id(), admin, null).expectStatus().isNoContent();

        assertThat(jdbc.sql("SELECT name, phone, password_hash FROM users WHERE id = ?").param(kasun.id())
                .query().singleRow()).containsEntry("name", "Deleted user").containsEntry("phone", null)
                .containsEntry("password_hash", null);
        send(HttpMethod.GET, "/api/auth/me", kasun, null).expectStatus().isUnauthorized();
        send(HttpMethod.DELETE, USERS + "/" + kasun.id(), admin, null).expectStatus().isNotFound();
        assertThat(search(admin, "Deleted user")).isEmpty();

        Message message = rabbit.receive(listener.getName(), 10_000);
        broker.deleteQueue(listener.getName());
        assertThat(message).isNotNull();
        assertThat(new String(message.getBody())).isEqualTo("{\"userId\":\"" + kasun.id() + "\"}");
    }

    @Test
    void adminAccountsAreProtected() {
        Person admin = admin();
        Person other = admin();
        send(HttpMethod.DELETE, USERS + "/" + admin.id(), admin, null).expectStatus().isEqualTo(409);
        send(HttpMethod.POST, USERS + "/" + other.id() + "/suspend", admin, null).expectStatus().isEqualTo(409);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> search(Person admin, String text) {
        return (List<Map<String, Object>>) read(send(HttpMethod.GET,
                USERS + "?search=" + text, admin, null)).get("items");
    }
}
