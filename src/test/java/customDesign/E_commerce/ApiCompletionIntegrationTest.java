package customDesign.E_commerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiCompletionIntegrationTest {
    @Autowired private MockMvc mvc;


    @Test void publicListings() throws Exception {
        mvc.perform(get("/api/v1/public/listings?page=0&size=20")).andExpect(status().isOk());
    }

    @Test void publicSearchSuggest() throws Exception {
        mvc.perform(get("/api/v1/public/search/suggest?q=a")).andExpect(status().isOk());
    }

    @Test void protectedAdminHealthRequiresAuth() throws Exception {
        mvc.perform(get("/api/v1/admin/system/health")).andExpect(status().isUnauthorized());
    }

    @Test void protectedBuyerAddressDeleteRequiresAuth() throws Exception {
        mvc.perform(delete("/api/v1/buyer/addresses/1")).andExpect(status().isUnauthorized());
    }
}
