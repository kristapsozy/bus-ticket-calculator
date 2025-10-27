package lv.proofit.buspricing.domain.draftprice.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PassengerType {
    ADULT("Adult"),
    CHILD("Child");

    private final String value;
}