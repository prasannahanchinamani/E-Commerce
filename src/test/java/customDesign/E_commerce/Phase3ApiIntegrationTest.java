package customDesign.E_commerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Phase3ApiIntegrationTest {
    @Autowired MockMvc mockMvc;

    @Test void publicHomeAndReviewsAreAccessible() throws Exception {
        mockMvc.perform(get("/api/v1/public/home")).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mockMvc.perform(get("/api/v1/public/reviews")).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
    }

    @Test void protectedLaunchEndpointsRejectAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/v1/buyer/wishlist")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/notifications")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/admin/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/mediator/reports/sales")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/seller/analytics")).andExpect(status().isUnauthorized());
    }
}

