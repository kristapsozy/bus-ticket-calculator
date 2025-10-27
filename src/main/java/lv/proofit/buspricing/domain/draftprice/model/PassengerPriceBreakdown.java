package lv.proofit.buspricing.domain.draftprice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PassengerPriceBreakdown {
    private PassengerType type;
    private List<ItemPrice> items;
    private BigDecimal subtotal;
}