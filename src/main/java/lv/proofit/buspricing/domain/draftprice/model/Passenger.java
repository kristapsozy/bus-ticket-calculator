package lv.proofit.buspricing.domain.draftprice.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Passenger {
    @NotNull(message = "Passenger type is required")
    private PassengerType type;
    @Min(value = 0, message = "Luggage count cannot be negative")
    private int luggageCount;
}