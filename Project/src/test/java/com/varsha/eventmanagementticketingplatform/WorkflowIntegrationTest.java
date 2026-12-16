package com.varsha.eventmanagementticketingplatform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.varsha.eventmanagementticketingplatform.booking.entity.BookingStatus;
import com.varsha.eventmanagementticketingplatform.booking.repository.BookingRepository;
import com.varsha.eventmanagementticketingplatform.learning.spring.SpringLifecycleAndScopeDemo.LifecycleSingletonBean;
import com.varsha.eventmanagementticketingplatform.learning.spring.SpringLifecycleAndScopeDemo.PrototypeTokenBean;
import com.varsha.eventmanagementticketingplatform.user.entity.Role;
import com.varsha.eventmanagementticketingplatform.user.entity.User;
import com.varsha.eventmanagementticketingplatform.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private ApplicationContext applicationContext;
    @Autowired private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void swaggerDocsAndSecurityEntryPointWork() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Event Management & Ticketing Platform API")));

        mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("WWW-Authenticate"));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"unknown@test.com\",\"password\":\"WrongPass123!\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{malformed-json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void endToEndTicketingWorkflowAndRoleRestrictions() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String adminEmail = "admin-" + suffix + "@test.com";
        String orgEmail = "org-" + suffix + "@test.com";
        String volEmail = "vol-" + suffix + "@test.com";
        String attEmail = "att-" + suffix + "@test.com";

        createUser("Admin", adminEmail, "Pass1234!", Role.ADMIN);
        createUser("Organiser", orgEmail, "Pass1234!", Role.ORGANISER);
        User volunteer = createUser("Volunteer", volEmail, "Pass1234!", Role.VOLUNTEER);

        // Register attendee via API and verify role is ATTENDEE
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"Attendee","email":"%s","password":"Pass1234!","phone":"9999999999"}
                            """.formatted(attEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ATTENDEE"))
                .andReturn();
        String attToken = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        String adminToken = loginAndGetToken(adminEmail, "Pass1234!");
        String orgToken = loginAndGetToken(orgEmail, "Pass1234!");
        String volToken = loginAndGetToken(volEmail, "Pass1234!");

        // Role restriction: attendee cannot access admin endpoint
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isForbidden());

        // 1. Organiser creates event
        LocalDateTime start = LocalDateTime.now().plusDays(10).withNano(0);
        LocalDateTime end = start.plusHours(4);
        MvcResult createEventRes = mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"title":"Spring Conf","description":"Java conf","venue":"Hall A","startDate":"%s","endDate":"%s"}
                            """.formatted(start, end)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        long eventId = objectMapper.readTree(createEventRes.getResponse().getContentAsString()).get("id").asLong();

        // Attendee cannot approve event
        mockMvc.perform(patch("/api/events/{id}/approve", eventId)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isForbidden());

        // 2. Admin approves, Organiser publishes
        mockMvc.perform(patch("/api/events/{id}/approve", eventId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(patch("/api/events/{id}/publish", eventId)
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));

        // 3. Organiser creates ticket category
        MvcResult catRes = mockMvc.perform(post("/api/events/{id}/categories", eventId)
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name":"VIP","description":"VIP pass","price":100.00,"quantity":5}
                            """))
                .andExpect(status().isCreated())
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Attendee creates booking and simulates failed payment (inventory restored)
        MvcResult failBookRes = mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"eventId":%d,"items":[{"categoryId":%d,"quantity":2}]}
                            """.formatted(eventId, catId)))
                .andExpect(status().isCreated())
                .andReturn();
        long failBookingId = objectMapper.readTree(failBookRes.getResponse().getContentAsString()).get("bookingId").asLong();

        mockMvc.perform(post("/api/payments/{id}/simulate", failBookingId)
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"successful\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.bookingStatus").value("CANCELLED"));

        // 5. Attendee creates booking and simulates successful payment
        MvcResult bookRes = mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"eventId":%d,"items":[{"categoryId":%d,"quantity":2}]}
                            """.formatted(eventId, catId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(200.00))
                .andReturn();
        long bookingId = objectMapper.readTree(bookRes.getResponse().getContentAsString()).get("bookingId").asLong();

        mockMvc.perform(post("/api/payments/{id}/simulate", bookingId)
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"successful\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.bookingStatus").value("CONFIRMED"));

        // 5b. Verify GET /api/bookings/my pagination, createdAt DESC order, and resilience to Swagger sort params
        MvcResult myBookingsRes = mockMvc.perform(get("/api/bookings/my")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andReturn();
        JsonNode myBookingsContent = objectMapper.readTree(myBookingsRes.getResponse().getContentAsString()).get("content");
        assertEquals(bookingId, myBookingsContent.get(0).get("bookingId").asLong());
        assertEquals(failBookingId, myBookingsContent.get(1).get("bookingId").asLong());

        mockMvc.perform(get("/api/bookings/my")
                        .param("page", "0")
                        .param("size", "1")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/bookings/my")
                        .param("page", "0")
                        .param("size", "20")
                        .param("sort", "[]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/bookings/my")
                        .param("sort", "[\"string\"]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());

        // 6. Attendee retrieves generated tickets
        MvcResult ticketsRes = mockMvc.perform(get("/api/tickets/my")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode ticketsContent = objectMapper.readTree(ticketsRes.getResponse().getContentAsString()).get("content");
        assertEquals(2, ticketsContent.size());
        String qrPayload = ticketsContent.get(0).get("qrPayload").asText();

        // 7. Assign volunteer and check in ticket; duplicate check-in rejected
        mockMvc.perform(post("/api/events/{eventId}/volunteers/{volId}", eventId, volunteer.getId())
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/check-ins/verify")
                        .param("qrPayload", qrPayload)
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        mockMvc.perform(post("/api/check-ins/verify")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrPayload\":\"" + qrPayload + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        mockMvc.perform(post("/api/check-ins/verify")
                        .header("Authorization", "Bearer " + volToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrPayload\":\"" + qrPayload + "\"}"))
                .andExpect(status().isConflict());

        // 8. Complete event, submit feedback, and view analytics
        mockMvc.perform(patch("/api/events/{id}/complete", eventId)
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/api/events/{id}/feedback", eventId)
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Awesome!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(get("/api/analytics/organiser/summary")
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents").value(1))
                .andExpect(jsonPath("$.confirmedBookings").value(1))
                .andExpect(jsonPath("$.totalRevenue").value(200.00));

        // 9. Verify remaining endpoints, ownership rules, and Swagger sort resilience
        mockMvc.perform(get("/api/events/{id}", eventId)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/events/{id}/categories", eventId)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/bookings/{id}", bookingId)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1));
        mockMvc.perform(get("/api/bookings/{id}", bookingId)
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/payments/booking/{id}", bookingId)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/events/{id}/volunteers", eventId)
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/volunteers/my-assignments")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/check-ins/verify")
                        .header("Authorization", "Bearer " + volToken))
                .andExpect(status().isBadRequest());

        // Paginated endpoints resilient to Swagger sort=[] / sort=["string"]
        mockMvc.perform(get("/api/events").param("sort", "[\"string\"]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/events/my").param("sort", "[]")
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/tickets/my").param("sort", "[]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/payments/my").param("sort", "[\"string\"]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/events/{id}/feedback", eventId).param("sort", "[]")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/users").param("sort", "[\"string\"]")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/admin/users/{id}/role", volunteer.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"VOLUNTEER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("VOLUNTEER"));
    }

    @Test
    void springLifecycleScopesAndAggregateQueryWork() {
        LifecycleSingletonBean singleton = applicationContext.getBean(LifecycleSingletonBean.class);
        assertTrue(singleton.isInitialized());

        PrototypeTokenBean p1 = applicationContext.getBean(PrototypeTokenBean.class);
        PrototypeTokenBean p2 = applicationContext.getBean(PrototypeTokenBean.class);
        assertNotEquals(p1.getInstanceId(), p2.getInstanceId());

        assertNotNull(bookingRepository.findBookingAggregatesByOrganiserAndStatus(-1L, BookingStatus.CONFIRMED));
    }

    @Test
    void remainingEndpointsPaginationClampingAndRolePermissions() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String adminEmail = "adm2-" + suffix + "@test.com";
        String orgEmail = "org2-" + suffix + "@test.com";
        String attEmail = "att2-" + suffix + "@test.com";

        createUser("Admin2", adminEmail, "Pass1234!", Role.ADMIN);
        createUser("Org2", orgEmail, "Pass1234!", Role.ORGANISER);
        createUser("Att2", attEmail, "Pass1234!", Role.ATTENDEE);

        String adminToken = loginAndGetToken(adminEmail, "Pass1234!");
        String orgToken = loginAndGetToken(orgEmail, "Pass1234!");
        String attToken = loginAndGetToken(attEmail, "Pass1234!");

        LocalDateTime laterStart = LocalDateTime.now().plusDays(20).withNano(0);
        LocalDateTime earlierStart = LocalDateTime.now().plusDays(5).withNano(0);

        // Create two events: laterStart first, earlierStart second
        long eventA = createEventAndGetId(orgToken, "Later Event " + suffix, laterStart);
        long eventB = createEventAndGetId(orgToken, "Earlier Event " + suffix, earlierStart);

        // Approve & publish both
        for (long id : new long[]{eventA, eventB}) {
            mockMvc.perform(patch("/api/events/{id}/approve", id)
                            .header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk());
            mockMvc.perform(patch("/api/events/{id}/publish", id)
                            .header("Authorization", "Bearer " + orgToken))
                    .andExpect(status().isOk());
        }

        // Create a third event to test PUT update, reject, and cancel
        long eventC = createEventAndGetId(orgToken, "Editable Event " + suffix, earlierStart.plusDays(1));
        String updateBody = """
                {"title":"Updated Event %s","description":"Updated desc","venue":"Hall B","startDate":"%s","endDate":"%s"}
                """.formatted(suffix, earlierStart.plusDays(2), earlierStart.plusDays(2).plusHours(3));

        // PUT /api/events/{id}: attendee 403, organiser 200
        mockMvc.perform(put("/api/events/{id}", eventC)
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/events/{id}", eventC)
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Event " + suffix));

        // PATCH /api/events/{id}/reject: organiser 403, admin 200
        mockMvc.perform(patch("/api/events/{id}/reject", eventC)
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/events/{id}/reject", eventC)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        // PATCH /api/events/{id}/cancel: attendee 403, organiser 200
        long eventD = createEventAndGetId(orgToken, "Cancelable Event " + suffix, earlierStart.plusDays(3));
        mockMvc.perform(patch("/api/events/{id}/cancel", eventD)
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/events/{id}/cancel", eventD)
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // PUT /api/events/{id}/categories/{catId}: attendee 403, organiser 200
        MvcResult catRes = mockMvc.perform(post("/api/events/{id}/categories", eventB)
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Std\",\"description\":\"Standard\",\"price\":50.00,\"quantity\":10}"))
                .andExpect(status().isCreated())
                .andReturn();
        long catId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/events/{id}/categories/{catId}", eventB, catId)
                        .header("Authorization", "Bearer " + attToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Std Plus\",\"description\":\"Updated\",\"price\":60.00,\"quantity\":15}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/events/{id}/categories/{catId}", eventB, catId)
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Std Plus\",\"description\":\"Updated\",\"price\":60.00,\"quantity\":15}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Std Plus"))
                .andExpect(jsonPath("$.totalQuantity").value(15));

        // GET /api/analytics/organiser/events: attendee 403, organiser 200
        mockMvc.perform(get("/api/analytics/organiser/events")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/analytics/organiser/events")
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        // Verify explicit ordering on GET /api/events (startDate ASC) and GET /api/events/my (createdAt DESC)
        MvcResult pubRes = mockMvc.perform(get("/api/events")
                        .param("page", "0")
                        .param("size", "100")
                        .header("Authorization", "Bearer " + attToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode pubContent = objectMapper.readTree(pubRes.getResponse().getContentAsString()).get("content");
        int idxA = -1, idxB = -1;
        for (int i = 0; i < pubContent.size(); i++) {
            long id = pubContent.get(i).get("id").asLong();
            if (id == eventA) idxA = i;
            if (id == eventB) idxB = i;
        }
        assertTrue(idxB >= 0 && idxA > idxB, "Earlier startDate eventB must appear before later startDate eventA");

        MvcResult myEventsRes = mockMvc.perform(get("/api/events/my")
                        .header("Authorization", "Bearer " + orgToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andReturn();
        JsonNode myEventsContent = objectMapper.readTree(myEventsRes.getResponse().getContentAsString()).get("content");
        assertEquals(eventD, myEventsContent.get(0).get("id").asLong());

        // Verify page/size clamping (negative page -> 0, zero size -> 1, size > 100 -> 100) across all paginated endpoints
        String[] paginatedPaths = {
                "/api/events",
                "/api/events/my",
                "/api/bookings/my",
                "/api/tickets/my",
                "/api/payments/my",
                "/api/events/" + eventB + "/feedback"
        };
        for (String path : paginatedPaths) {
            String token = path.equals("/api/events/my") ? orgToken : attToken;
            mockMvc.perform(get(path).param("page", "-2").param("size", "0")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.number").value(0))
                    .andExpect(jsonPath("$.size").value(1));
            mockMvc.perform(get(path).param("page", "0").param("size", "500")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.size").value(100));
        }

        mockMvc.perform(get("/api/admin/users").param("page", "-1").param("size", "0")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(1));
        mockMvc.perform(get("/api/admin/users").param("page", "0").param("size", "500")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }

    private long createEventAndGetId(String orgToken, String title, LocalDateTime start) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + orgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"title":"%s","description":"Desc","venue":"Hall A","startDate":"%s","endDate":"%s"}
                            """.formatted(title, start, start.plusHours(2))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private User createUser(String name, String email, String rawPassword, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }
}
