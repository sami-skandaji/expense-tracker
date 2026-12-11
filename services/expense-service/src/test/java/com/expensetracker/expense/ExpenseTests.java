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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseTests {

    private static final String CATEGORIES_URL = "/api/v1/categories";
    private static final String EXPENSES_URL = "/api/v1/expenses";

    @Autowired
    private MockMvc mockMvc;

    private String createCategory(String token, String name, String parentId) throws Exception {
        String parent = parentId == null ? "null" : "\"" + parentId + "\"";
        String body = mockMvc.perform(post(CATEGORIES_URL)
                        .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "parent_id": %s}
                                """.formatted(name, parent)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions postExpense(String token, String json) throws Exception {
        return mockMvc.perform(post(EXPENSES_URL)
                .header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
    private String createExpense(String token, String categoryId, String amount, String date) throws Exception {
        String body = postExpense(token, """
                {"amount": "%s", "category_id": "%s", "expense_date": "%s"}
                """.formatted(amount, categoryId, date))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions list(String token, String query) throws Exception {
        return mockMvc.perform(get(EXPENSES_URL + query).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token)));
    }

    @Test
    void createWithOnlyAmountAndCategoryAppliesDefaults() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String coffee = createCategory(token, "Cafés", null);
        postExpense(token, """
                {"amount": "12.5", "category_id": "%s"}
                """.formatted(coffee))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.amount").value("12.500"))
                .andExpect(jsonPath("$.currency").value("TND"))
                .andExpect(jsonPath("$.payment_method").value("cash"))
                .andExpect(jsonPath("$.expense_date").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.category_id").value(coffee));
    }

    @Test
    void createWithAllFields() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String outings = createCategory(token, "Sorties", null);

        postExpense(token, """
                {"amount": "45.750", "category_id": "%s", "currency": "EUR", "expense_date": "2026-11-20",
                 "description": "  Dîner d'anniversaire  ", "merchant": "Le Café du Port", "payment_method": "card"}
                """.formatted(outings))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value("45.750"))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.expense_date").value("2026-11-20"))
                .andExpect(jsonPath("$.description").value("Dîner d'anniversaire"))
                .andExpect(jsonPath("$.merchant").value("Le Café du Port"))
                .andExpect(jsonPath("$.payment_method").value("card"));
    }

    @Test
    void expenseCanBeAttachedToSubcategory() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createCategory(token, "Charges fixes", null);
        String electricity = createCategory(token, "Électricité", fixedCosts);

        postExpense(token, """
                {"amount": "85", "category_id": "%s"}
                """.formatted(electricity))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category_id").value(electricity));
    }

    @Test
    void invalidDataReturns400WithFieldErrors() throws Exception {
        postExpense(TestJwt.validTokenForNewUser(), """
                {"amount": "-5"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists());
    }

    @Test
    void moreThanThreeDecimalsIsRejected() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String coffee = createCategory(token, "Cafés", null);

        postExpense(token, """
                {"amount": "1.2345", "category_id": "%s"}
                """.formatted(coffee))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void filterOnCategoryIncludesSubcategoriesAndComputesTotal() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String fixedCosts = createCategory(token, "Charges fixes", null);
        String water = createCategory(token, "Eau", fixedCosts);
        String outings = createCategory(token, "Sorties", null);

        createExpense(token, water, "30", "2026-11-10");
        createExpense(token, fixedCosts, "100", "2026-11-05");
        createExpense(token, outings, "15.5", "2026-11-12");

        list(token, "?category_id=" + fixedCosts)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(2))
                .andExpect(jsonPath("$.total_amount").value("130.000"));

        list(token, "")
                .andExpect(jsonPath("$.total_items").value(3))
                .andExpect(jsonPath("$.total_amount").value("145.500"));
    }

    @Test
    void filterOnDateRangeAndSortByMostRecent() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String coffee = createCategory(token, "Cafés", null);
        createExpense(token, coffee, "3", "2026-10-31");
        createExpense(token, coffee, "4", "2026-11-01");
        createExpense(token, coffee, "5", "2026-11-15");
        createExpense(token, coffee, "6", "2026-12-01");

        list(token, "?from=2026-11-01&to=2026-11-30")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_items").value(2))
                .andExpect(jsonPath("$.items[0].expense_date").value("2026-11-15"))
                .andExpect(jsonPath("$.items[1].expense_date").value("2026-11-01"))
                .andExpect(jsonPath("$.total_amount").value("9.000"));
    }

    @Test
    void invalidDateRangeReturns400() throws Exception {
        list(TestJwt.validTokenForNewUser(), "?from=2026-12-31&to=2026-01-01")
                .andExpect(status().isBadRequest());
    }

    @Test
    void paginationReturnsRequestedPageAndGlobalTotals() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String coffee = createCategory(token, "Cafés", null);
        createExpense(token, coffee, "1", "2026-11-01");
        createExpense(token, coffee, "2", "2026-11-02");
        createExpense(token, coffee, "3", "2026-11-03");

        list(token, "?size=2&page=0")
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.total_items").value(3))
                .andExpect(jsonPath("$.total_amount").value("6.000"));

        list(token, "?size=2&page=1")
                .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    void getReturnsExpenseById() throws Exception {
        String token = TestJwt.validTokenForNewUser();
        String coffee = createCategory(token, "Cafés", null);
        String expenseId = createExpense(token, coffee, "2.8", "2026-11-20");

        mockMvc.perform(get(EXPENSES_URL + "/" + expenseId).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expenseId))
                .andExpect(jsonPath("$.amount").value("2.800"));
    }

    @Test
    void usersCannotSeeOrUseEachOthersData() throws Exception {
        String alice = TestJwt.validTokenForNewUser();
        String bob = TestJwt.validTokenForNewUser();
        String aliceCategory = createCategory(alice, "Cafés", null);
        String aliceExpense = createExpense(alice, aliceCategory, "3", "2026-11-20");

        list(bob, "").andExpect(jsonPath("$.total_items").value(0));

         mockMvc.perform(get(EXPENSES_URL + "/" + aliceExpense).header(HttpHeaders.AUTHORIZATION, TestJwt.bearer(bob)))
                .andExpect(status().isNotFound());

         postExpense(bob, """
                {"amount": "10", "category_id": "%s"}
                """.formatted(aliceCategory))
                .andExpect(status().isNotFound());
         list(bob, "?category_id=" + aliceCategory).andExpect(status().isNotFound());
    }
}