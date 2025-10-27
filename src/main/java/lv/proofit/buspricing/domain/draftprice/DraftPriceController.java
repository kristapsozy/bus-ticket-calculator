package lv.proofit.buspricing.domain.draftprice;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lv.proofit.buspricing.domain.draftprice.model.DraftPriceRequest;
import lv.proofit.buspricing.domain.draftprice.model.DraftPriceResult;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/draft-price")
@RequiredArgsConstructor
@Validated
class DraftPriceController {
    private final DraftPriceService draftPriceService;
    
    @PostMapping("/calculate")
    ResponseEntity<DraftPriceResult> calculateDraftPrice(@Valid @RequestBody DraftPriceRequest request) {
        var result = draftPriceService.calculatePrice(request);
        return ResponseEntity.ok(result);
    }
}