package lv.proofit.buspricing.domain.draftprice;

import lombok.RequiredArgsConstructor;
import lv.proofit.buspricing.domain.draftprice.model.*;
import lv.proofit.buspricing.integration.baseprice.BasePriceService;
import lv.proofit.buspricing.integration.taxrate.TaxRateService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.lang.String.format;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;
import static lv.proofit.buspricing.domain.draftprice.model.PassengerType.ADULT;

@Service
@RequiredArgsConstructor
class DraftPriceService {
    private static final BigDecimal CHILD_DISCOUNT_RATE = new BigDecimal("0.50");
    private static final BigDecimal LUGGAGE_RATE = new BigDecimal("0.30");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final BasePriceService basePriceService;
    private final TaxRateService taxRateService;

    DraftPriceResult calculatePrice(DraftPriceRequest request) {
        var basePrice = basePriceService.getBasePrice(request.getRoute());
        var taxRates = taxRateService.getTaxRates(request.getPurchaseDate());
        var totalTaxRate = calculateTotalTaxRate(taxRates);

        List<PassengerPriceBreakdown> passengerPrices = new ArrayList<>();

        request.getPassengers().forEach(passenger -> {
            List<ItemPrice> passengerItems = new ArrayList<>();

            var passengerPrice = calculatePassengerPrice(passenger, basePrice, totalTaxRate);
            passengerItems.add(passengerPrice);
            var luggagePrices = calculateLuggagePrices(passenger, basePrice, totalTaxRate);
            passengerItems.addAll(luggagePrices);

            var passengerSubtotal = formatCurrency(passengerItems.stream()
                    .map(ItemPrice::getTotalPrice)
                    .reduce(ZERO, BigDecimal::add));

            passengerPrices.add(new PassengerPriceBreakdown(passenger.getType(), passengerItems, passengerSubtotal));
        });

        var totalPrice = formatCurrency(passengerPrices.stream()
                .map(PassengerPriceBreakdown::getSubtotal)
                .reduce(ZERO, BigDecimal::add));

        return new DraftPriceResult(passengerPrices, totalPrice);
    }

    private static ItemPrice calculatePassengerPrice(Passenger passenger, BigDecimal basePrice, BigDecimal totalTaxRate) {
        var effectiveBasePrice = getEffectiveBasePrice(passenger.getType(), basePrice);
        var description = format("%s Ticket", passenger.getType().getValue());
        return calculateItemPrice(description, effectiveBasePrice, totalTaxRate);
    }

    private static List<ItemPrice> calculateLuggagePrices(Passenger passenger, BigDecimal basePrice, BigDecimal totalTaxRate) {
        List<ItemPrice> luggagePrices = new ArrayList<>();

        for (int i = 0; i < passenger.getLuggageCount(); i++) {
            var luggageBasePrice = basePrice.multiply(LUGGAGE_RATE);
            var description = format("Luggage %s", i + 1);
            luggagePrices.add(calculateItemPrice(description, luggageBasePrice, totalTaxRate));
        }

        return luggagePrices;
    }

    private static BigDecimal calculateTotalTaxRate(Map<String, BigDecimal> taxRates) {
        return taxRates.values().stream()
                .reduce(ZERO, BigDecimal::add);
    }

    private static ItemPrice calculateItemPrice(String description, BigDecimal baseAmount, BigDecimal totalTaxRate) {
        var taxAmount = baseAmount.multiply(totalTaxRate).divide(ONE_HUNDRED, 2, HALF_UP);
        var totalPrice = formatCurrency(baseAmount.add(taxAmount));
        return new ItemPrice(description, formatCurrency(baseAmount), taxAmount, totalPrice);
    }

    private static BigDecimal formatCurrency(BigDecimal amount) {
        return amount.setScale(2, HALF_UP);
    }

    private static BigDecimal getEffectiveBasePrice(PassengerType passengerType, BigDecimal basePrice) {
        if (passengerType == ADULT) {
            return basePrice;
        }

        return basePrice.multiply(CHILD_DISCOUNT_RATE);
    }
}