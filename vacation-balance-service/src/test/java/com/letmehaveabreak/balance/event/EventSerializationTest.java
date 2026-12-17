package com.letmehaveabreak.balance.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class EventSerializationTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private EmployeeRegisteredEvent employee() {
        return new EmployeeRegisteredEvent(
                10L,
                "Sabekov Nazir Abdumanovich",
                "employee10@example.com",
                "Development",
                "Java Developer",
                "EMPLOYEE",
                LocalDate.of(2025, 6, 1),
                4L
        );
    }

    private VacationEvent vacation() {
        return new VacationEvent(
                7L,
                10L,
                "Sabekov Nazir Abdumanovich",
                "Development",
                LocalDate.of(2027, 1, 18),
                LocalDate.of(2027, 1, 22),
                5,
                "PENDING",
                4L,
                "Family vacation"
        );
    }

    @Test
    void shouldSerializeEmployeeEvent() throws Exception {
        String json = mapper.writeValueAsString(employee());

        assertEquals(10L,
                mapper.readTree(json).get("employeeId").asLong());

        assertEquals("Development",
                mapper.readTree(json).get("department").asText());
    }

    @Test
    void shouldDeserializeEmployeeEvent() throws Exception {
        String json = mapper.writeValueAsString(employee());

        EmployeeRegisteredEvent result =
                mapper.readValue(json, EmployeeRegisteredEvent.class);

        assertEquals(employee(), result);
    }

    @Test
    void shouldPreserveVacationEventDuringRoundTrip()
            throws Exception {

        String json = mapper.writeValueAsString(vacation());

        VacationEvent result =
                mapper.readValue(json, VacationEvent.class);

        assertEquals(vacation(), result);
    }

    @Test
    void shouldEncodeDatesInIsoFormat() throws Exception {
        String json = mapper.writeValueAsString(vacation());

        assertEquals("2027-01-18",
                mapper.readTree(json).get("startDate").asText());

        assertEquals("2027-01-22",
                mapper.readTree(json).get("endDate").asText());
    }

    @Test
    void shouldRejectInvalidJson() {
        assertThrows(JsonProcessingException.class,
                () -> mapper.readValue(
                        "{invalid-json", VacationEvent.class));
    }
}
