package com.expensetracker.expense;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CategoryTests {

    private static final String URL = "/api/v1/categories";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions create(String token, String name, String parentId) throws Exception {
        String parent = parentId == null ? "null" : "\"" + parentId + "\"";
        return mockMvc.perform(post(URL)
                .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "%s", "color": "#E67E22", "parent_id": %s}
                        """.formatted(name, parent)));
    }
    private String createAndGetId(String token, String name, String parentId) throws Exception {
        String body = create(token, name, parentId)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions list(String token) throws Exception {
        return mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token)));
    }

    @Test
    void createsCategoryWithSubcategoriesAndListsThemAsTree() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createAndGetId(token, "Charges fixes", null);
        createAndGetId(token, "Loyer", fixedCosts);
        createAndGetId(token, "Eau", fixedCosts);

        list(token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Charges fixes"))
                .andExpect(jsonPath("$[0].subcategories.length()").value(2))
                // Les sous-catégories sont triées par nom
                .andExpect(jsonPath("$[0].subcategories[0].name").value("Eau"))
                .andExpect(jsonPath("$[0].subcategories[1].name").value("Loyer"))
                .andExpect(jsonPath("$[0].subcategories[0].parent_id").value(fixedCosts));
    }

    @Test
    void newUserHasNoCategories() throws Exception {
        list(TestJwt.validTokenForNewUser())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void duplicateNameUnderSameParentReturns409() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        createAndGetId(token, "Charges fixes", null);

        create(token, "charges FIXES", null)
                .andExpect(status().isConflict());
    }

    @Test
    void sameNameUnderDifferentParentsIsAllowed() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createAndGetId(token, "Charges fixes", null);
        String outings = createAndGetId(token, "Sorties", null);

        create(token, "Autres", fixedCosts).andExpect(status().isCreated());
        create(token, "Autres", outings).andExpect(status().isCreated());
    }

    @Test
    void subcategoryCannotHaveSubcategories() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createAndGetId(token, "Charges fixes", null);
        String rent = createAndGetId(token, "Loyer", fixedCosts);

        create(token, "Loyer principal", rent)
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidDataReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(TestJwt.validTokenForNewUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "color": "rouge"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.color").exists());
    }

    @Test
    void updateRenamesCategory() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String id = createAndGetId(token, "Sortie", null);

        mockMvc.perform(put(URL + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Sorties", "color": "#3498DB"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sorties"))
                .andExpect(jsonPath("$.color").value("#3498DB"));
    }

    @Test
    void deletingCategoryAlsoDeletesSubcategoriesAndFreesTheName() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createAndGetId(token, "Charges fixes", null);
        createAndGetId(token, "Loyer", fixedCosts);

        mockMvc.perform(delete(URL + "/" + fixedCosts).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token)))
                .andExpect(status().isNoContent());

        list(token).andExpect(jsonPath("$.length()").value(0));
        create(token, "Charges fixes", null).andExpect(status().isCreated());
    }

    @Test
    void usersCannotSeeOrTouchEachOthersCategories() throws Exception {
        String alice = TestJwt.validTokenForNewUser();
        String bob = TestJwt.validTokenForNewUser();
        String aliceCategory = createAndGetId(alice, "Charges fixes", null);

        list(bob).andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(put(URL + "/" + aliceCategory)
                        .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(bob))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Piraté"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(URL + "/" + aliceCategory).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(bob)))
                .andExpect(status().isNotFound());

        create(bob, "Intrusion", aliceCategory).andExpect(status().isNotFound());
        list(alice).andExpect(jsonPath("$[0].name").value("Charges fixes"));
    }
}