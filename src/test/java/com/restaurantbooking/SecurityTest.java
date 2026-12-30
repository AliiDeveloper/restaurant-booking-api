package com.restaurantbooking;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Who can call what. The credentials are the development defaults of application.yml. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import({TestcontainersConfiguration.class, FixedClockConfiguration.class})
class SecurityTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/admin/reservations?date=2027-01-15", "/api/admin/tables", "/api/admin/opening-hours"})
    void staffEndpointsNeedALogin(String url) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("WWW-Authenticate"))
                .andExpect(jsonPath("$.detail").value("Staff only: wrong or missing credentials"));

        mvc.perform(get(url).with(httpBasic("staff", "staff"))).andExpect(status().isOk());
    }

    @Test
    void changesNeedALoginToo() throws Exception {
        mvc.perform(post("/api/admin/tables").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/admin/opening-hours").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsAWrongPassword() throws Exception {
        mvc.perform(get("/api/admin/tables").with(httpBasic("staff", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void doesNotRememberTheLogin() throws Exception {
        mvc.perform(get("/api/admin/tables").with(httpBasic("staff", "staff")))
                .andExpect(cookie().doesNotExist("JSESSIONID"));
    }

    @Test
    void customersNeedNoLogin() throws Exception {
        mvc.perform(get("/api/availability").param("date", "2027-01-15").param("partySize", "2"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
