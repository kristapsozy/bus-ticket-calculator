package lv.proofit.buspricing.domain.draftprice;

import com.fasterxml.jackson.databind.ObjectMapper;
import lv.proofit.buspricing.domain.draftprice.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static lv.proofit.buspricing.domain.draftprice.model.PassengerType.ADULT;
import static lv.proofit.buspricing.domain.draftprice.model.PassengerType.CHILD;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DraftPriceControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void shouldCalculateDraftPriceSuccessfullyWithValidCredentials() throws Exception {
        // Given
        var request = getTestDraftPriceRequest();
        
        // When & Then
        mockMvc.perform(post("/api/v1/draft-price/calculate")
                        .with(httpBasic("test-user", "test-password"))
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_JSON))
                .andExpect(jsonPath("$.totalPrice").value(29.04))
                .andExpect(jsonPath("$.passengerPrices").isArray())
                .andExpect(jsonPath("$.passengerPrices.length()").value(2))
                .andExpect(jsonPath("$.passengerPrices[0].type").value("ADULT"))
                .andExpect(jsonPath("$.passengerPrices[0].subtotal").value(19.36))
                .andExpect(jsonPath("$.passengerPrices[0].items.length()").value(3))
                .andExpect(jsonPath("$.passengerPrices[1].type").value("CHILD"))
                .andExpect(jsonPath("$.passengerPrices[1].subtotal").value(9.68))
                .andExpect(jsonPath("$.passengerPrices[1].items.length()").value(2));
    }
    
    @Test
    void shouldReturnUnauthorizedWithoutAuthentication() throws Exception {
        // Given
        var request = getTestDraftPriceRequest();

        // When & Then
        mockMvc.perform(post("/api/v1/draft-price/calculate")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    void shouldReturnUnauthorizedWithInvalidCredentials() throws Exception {
        // Given
        var request = getTestDraftPriceRequest();

        // When & Then
        mockMvc.perform(post("/api/v1/draft-price/calculate")
                        .with(httpBasic("wrong-user", "wrong-password"))
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    private static DraftPriceRequest getTestDraftPriceRequest() {
        var passengers = List.of(
                new Passenger(ADULT, 2),
                new Passenger(CHILD, 1)
        );
        return new DraftPriceRequest("Vilnius, Lithuania", LocalDate.now(), passengers);
    }
}