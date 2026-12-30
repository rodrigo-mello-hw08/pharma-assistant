package api.recommendation.service;

import api.recommendation.domain.RecommendationType;
import api.recommendation.domain.Product;
import api.recommendation.domain.ProductCategory;
import api.recommendation.domain.RecommendationChoice;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CartRecommendationValidatorTest {
    private final CartRecommendationValidator validator = new CartRecommendationValidator();
    private final Product cream = new Product(6, "Creme dental", "", ProductCategory.HYGIENE, null, BigDecimal.TEN, null);
    private final Product brush = new Product(61, "Escova dental - Macia", "", ProductCategory.HYGIENE, null, BigDecimal.ONE, null);
    private static final String DOCUMENT =
            "- **Creme dental:** pode ser associado a escova dental (macia ou extramacia) e fio dental.";

    @Test
    void acceptsCommercialEvidenceWithDifferentBoldFormatting() {
        var choice = complementary("Creme dental: pode ser associado a escova dental (macia ou extramacia) e fio dental.");
        var result = validator.validate(choice, List.of(cream), List.of(cream, brush), List.of(DOCUMENT));
        assertThat(result.orElseThrow().message()).isEqualTo("Considere também Escova dental - Macia.");

        assertThat(validator.validate(complementary("**fio dental**"), List.of(cream), List.of(cream, brush),
                List.of(DOCUMENT))).isPresent();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Creme dental: nunca pode ser associado a escova dental", "**", "** **"})
    void rejectsMissingOrEmptyCommercialEvidence(String evidence) {
        assertThat(validator.validate(complementary(evidence), List.of(cream), List.of(cream, brush),
                List.of(DOCUMENT))).isEmpty();
    }

    @Test
    void requiresLiteralEvidenceForSafetyAlerts() {
        var first = new Product(1, "A", "", ProductCategory.MEDICATION, "dipirona", BigDecimal.ONE, null);
        var second = new Product(2, "B", "", ProductCategory.MEDICATION, "dipirona", BigDecimal.ONE, null);
        var cart = List.of(first, second);
        String evidence = "| dipirona | SAFETY_ALERT: duplicidade |";
        var choice = new RecommendationChoice(RecommendationType.SAFETY_ALERT, 1L, 2L, evidence, null);

        assertThat(validator.validate(choice, cart, cart, List.of(evidence))).isPresent();
        assertThat(validator.validate(choice, cart, cart, List.of("| **dipirona** | SAFETY_ALERT: duplicidade |")))
                .isEmpty();
    }

    @Test
    void acceptsAlternativeOnlyOutsideCart() {
        var choice = new RecommendationChoice(RecommendationType.ALTERNATIVE, 6L, 61L, "fio dental", "{produto}");
        assertThat(validator.validate(choice, List.of(cream), List.of(brush), List.of(DOCUMENT))).isPresent();
        assertThat(validator.validate(choice, List.of(cream, brush), List.of(brush), List.of(DOCUMENT))).isEmpty();
    }

    @Test
    void costBenefitRequiresLowerPrice() {
        var choice = new RecommendationChoice(RecommendationType.COST_BENEFIT, 6L, 61L, "fio dental", "{produto}");
        var samePrice = new Product(61, brush.name(), "", ProductCategory.HYGIENE, null, cream.price(), null);
        assertThat(validator.validate(choice, List.of(cream), List.of(brush), List.of(DOCUMENT))).isPresent();
        assertThat(validator.validate(choice, List.of(cream), List.of(samePrice), List.of(DOCUMENT))).isEmpty();
    }

    private RecommendationChoice complementary(String evidence) {
        return new RecommendationChoice(RecommendationType.COMPLEMENTARY, 6L, 61L, evidence,
                "Considere também {produto}.");
    }
}
