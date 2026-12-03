package customDesign.E_commerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Phase2ApiIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void publicHomeAndBulkPricingAreAccessible() throws Exception {
        mockMvc.perform(get("/api/v1/public/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/v1/public/bulk-pricing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bulkMinQuantity").value(50));
    }

    @Test
    void publicShopsAndListingsRemainAccessible() throws Exception {
        mockMvc.perform(get("/api/v1/public/shops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/v1/public/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void protectedPhase2EndpointsRejectAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/v1/buyer/requests")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/seller/listings")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/mediator/shop")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/listings")).andExpect(status().isUnauthorized());
    }

    @Test
    void publicWebhookRequiresGatewaySignature() throws Exception {
        mockMvc.perform(post("/api/v1/public/payments/webhook")
                        .contentType("application/json")
                        .content("{\"event\":\"payment.captured\",\"payload\":{}}"))
                .andExpect(status().isUnauthorized());
    }
}

