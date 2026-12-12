package com.example.RealProject.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerControllerTest {

    @Autowired
    MockMvc mvc;

    private static String customer(String id, String nic, String dob) {
        return """
                {"id":"%s","name":"Samith","email":"samith@example.com","phone":"+94771234567",
                 "address":"Colombo","nic":"%s",
                 "kyc":{"dateOfBirth":"%s","nationality":"Sri Lankan","occupation":"Engineer",
                        "sourceOfFunds":"Salary","documentType":"NIC","documentNumber":"%s",
                        "status":"VERIFIED"}}
                """.formatted(id, nic, dob, nic);
    }

    private static final String VALID = customer("C001", "199123456789", "1991-05-20");

    private ResultActions postJson(String body) throws Exception {
        return mvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void createsAndFetchesCustomerWithNicAndKyc() throws Exception {
        postJson(VALID)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/customers/C001"))
                .andExpect(jsonPath("$.nic").value("199123456789"))
                .andExpect(jsonPath("$.kyc.documentType").value("NIC"))
                // client-supplied status is ignored; new customers start PENDING
                .andExpect(jsonPath("$.kyc.status").value("PENDING"))
                .andExpect(jsonPath("$.kyc.adult").doesNotExist());

        mvc.perform(get("/customers/C001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("samith@example.com"))
                .andExpect(jsonPath("$.kyc.dateOfBirth").value("1991-05-20"));
    }

    @Test
    void acceptsOldFormatNic() throws Exception {
        postJson(customer("C002", "912345678V", "1991-05-20")).andExpect(status().isCreated());
    }

    @Test
    void rejectsInvalidCustomer() throws Exception {
        String invalid = """
                {"id":"","name":"S","email":"not-an-email","phone":"12","nic":"12345"}
                """;
        postJson(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").value("email must be a valid email address"))
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.nic").exists())
                .andExpect(jsonPath("$.errors.kyc").value("kyc is required"));
    }

    @Test
    void rejectsInvalidKyc() throws Exception {
        String invalid = """
                {"id":"C003","name":"Samith","email":"samith@example.com","nic":"199123456789",
                 "kyc":{"dateOfBirth":"2999-01-01","nationality":""}}
                """;
        postJson(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['kyc.dateOfBirth']").exists())
                .andExpect(jsonPath("$.errors['kyc.nationality']").exists())
                .andExpect(jsonPath("$.errors['kyc.documentType']").exists())
                .andExpect(jsonPath("$.errors['kyc.documentNumber']").exists());
    }

    @Test
    void rejectsMinor() throws Exception {
        String dob = LocalDate.now().minusYears(17).toString();
        postJson(customer("C004", "200912345678", dob))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['kyc.adult']").value("customer must be at least 18 years old"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        postJson("{bad").andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateId() throws Exception {
        postJson(VALID).andExpect(status().isCreated());
        postJson(customer("C001", "912345678V", "1991-05-20")).andExpect(status().isConflict());
    }

    @Test
    void rejectsDuplicateNic() throws Exception {
        postJson(customer("C005", "912345678V", "1991-05-20")).andExpect(status().isCreated());
        postJson(customer("C006", "912345678v", "1991-05-20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A customer with this NIC already exists"));
    }

    @Test
    void returns404ForUnknownCustomer() throws Exception {
        mvc.perform(get("/customers/NOPE")).andExpect(status().isNotFound());
    }
}
