package lv.proofit.buspricing.domain.draftprice;

import lv.proofit.buspricing.domain.draftprice.model.*;
import lv.proofit.buspricing.integration.baseprice.BasePriceService;
import lv.proofit.buspricing.integration.taxrate.TaxRateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static lv.proofit.buspricing.domain.draftprice.model.PassengerType.ADULT;
import static lv.proofit.buspricing.domain.draftprice.model.PassengerType.CHILD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DraftPriceServiceTest {

    @Mock
    private BasePriceService basePriceService;

    @Mock
    private TaxRateService taxRateService;

    private DraftPriceService draftPriceService;

    @BeforeEach
    void setUp() {
        when(basePriceService.getBasePrice(anyString())).thenReturn(new BigDecimal("10.00"));
        when(taxRateService.getTaxRates(any(LocalDate.class))).thenReturn(Map.of("VAT", new BigDecimal("21")));
        draftPriceService = new DraftPriceService(basePriceService, taxRateService);
    }

    @Test
    void shouldCalculatePriceForSingleAdult() {
        // Given
        var request = createRequest("Route A",
                List.of(new Passenger(ADULT, 0)));

        // When
        var result = draftPriceService.calculatePrice(request);

        // Then
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("12.10"));
        assertThat(result.getPassengerPrices()).hasSize(1);

        var passengerBreakdown = result.getPassengerPrices().getFirst();
        assertThat(passengerBreakdown.getType()).isEqualTo(ADULT);
        assertThat(passengerBreakdown.getSubtotal()).isEqualTo(new BigDecimal("12.10"));
        assertThat(passengerBreakdown.getItems()).hasSize(1);

        var adultItem = passengerBreakdown.getItems().getFirst();
        assertThat(adultItem.getDescription()).isEqualTo("Adult Ticket");
        assertThat(adultItem.getBasePrice()).isEqualTo(new BigDecimal("10.00"));
        assertThat(adultItem.getTaxAmount()).isEqualTo(new BigDecimal("2.10"));
        assertThat(adultItem.getTotalPrice()).isEqualTo(new BigDecimal("12.10"));
    }

    @Test
    void shouldApplyChildDiscount() {
        // Given
        var request = createRequest("Route A",
                List.of(new Passenger(CHILD, 0)));

        // When
        var result = draftPriceService.calculatePrice(request);

        // Then
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("6.05"));

        var childItem = result.getPassengerPrices().getFirst().getItems().getFirst();
        assertThat(childItem.getDescription()).isEqualTo("Child Ticket");
        assertThat(childItem.getBasePrice()).isEqualTo(new BigDecimal("5.00"));
        assertThat(childItem.getTaxAmount()).isEqualTo(new BigDecimal("1.05"));
        assertThat(childItem.getTotalPrice()).isEqualTo(new BigDecimal("6.05"));
    }

    @Test
    void shouldCalculateLuggagePrice() {
        // Given
        var request = createRequest("Route A",
                List.of(new Passenger(ADULT, 2)));

        // When
        var result = draftPriceService.calculatePrice(request);

        // Then
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("19.36"));

        var passengerBreakdown = result.getPassengerPrices().getFirst();
        assertThat(passengerBreakdown.getItems()).hasSize(3);

        var luggage1 = passengerBreakdown.getItems().get(1);
        assertThat(luggage1.getDescription()).isEqualTo("Luggage 1");
        assertThat(luggage1.getBasePrice()).isEqualTo(new BigDecimal("3.00"));
        assertThat(luggage1.getTaxAmount()).isEqualTo(new BigDecimal("0.63"));
        assertThat(luggage1.getTotalPrice()).isEqualTo(new BigDecimal("3.63"));

        var luggage2 = passengerBreakdown.getItems().get(2);
        assertThat(luggage2.getDescription()).isEqualTo("Luggage 2");
        assertThat(luggage2.getTotalPrice()).isEqualTo(new BigDecimal("3.63"));
    }

    @Test
    void shouldHandleMultipleTaxRates() {
        // Given
        var request = createRequest("Route A",
                List.of(new Passenger(ADULT, 0)));
        when(taxRateService.getTaxRates(LocalDate.now())).thenReturn(
                Map.of("VAT", new BigDecimal("21"), "SERVICE_TAX", new BigDecimal("5")));

        // When
        var result = draftPriceService.calculatePrice(request);

        // Then
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("12.60"));

        var adultItem = result.getPassengerPrices().getFirst().getItems().getFirst();
        assertThat(adultItem.getBasePrice()).isEqualTo(new BigDecimal("10.00"));
        assertThat(adultItem.getTaxAmount()).isEqualTo(new BigDecimal("2.60"));
        assertThat(adultItem.getTotalPrice()).isEqualTo(new BigDecimal("12.60"));
    }

    @Test
    void shouldHandleMultiplePassengers() {
        // Given
        var passengers = List.of(
                new Passenger(ADULT, 2),
                new Passenger(CHILD, 1)
        );
        var request = createRequest("Vilnius, Lithuania", passengers);

        // When
        var result = draftPriceService.calculatePrice(request);

        // Then
        assertThat(result.getTotalPrice()).isEqualTo(new BigDecimal("29.04"));
        assertThat(result.getPassengerPrices()).hasSize(2);

        var adultBreakdown = result.getPassengerPrices().getFirst();
        assertThat(adultBreakdown.getType()).isEqualTo(ADULT);
        assertThat(adultBreakdown.getSubtotal()).isEqualTo(new BigDecimal("19.36"));
        assertThat(adultBreakdown.getItems()).hasSize(3);

        var adultTicket = adultBreakdown.getItems().get(0);
        assertThat(adultTicket.getTotalPrice()).isEqualTo(new BigDecimal("12.10"));

        var luggage1 = adultBreakdown.getItems().get(1);
        assertThat(luggage1.getTotalPrice()).isEqualTo(new BigDecimal("3.63"));
        var luggage2 = adultBreakdown.getItems().get(2);
        assertThat(luggage2.getTotalPrice()).isEqualTo(new BigDecimal("3.63"));

        var childBreakdown = result.getPassengerPrices().get(1);
        assertThat(childBreakdown.getType()).isEqualTo(CHILD);
        assertThat(childBreakdown.getSubtotal()).isEqualTo(new BigDecimal("9.68"));
        assertThat(childBreakdown.getItems()).hasSize(2);

        var childTicket = childBreakdown.getItems().get(0);
        assertThat(childTicket.getTotalPrice()).isEqualTo(new BigDecimal("6.05"));

        var childLuggage = childBreakdown.getItems().get(1);
        assertThat(childLuggage.getTotalPrice()).isEqualTo(new BigDecimal("3.63"));
    }

    private static DraftPriceRequest createRequest(String route, List<Passenger> passengers) {
        return new DraftPriceRequest(route, LocalDate.now(), passengers);
    }
}