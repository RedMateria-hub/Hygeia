package org.example.shifts.dtos;

import org.example.shifts.enums.ShiftStatus;

public class ShiftStatusUpdateDTO {

    private ShiftStatus shiftStatus;

    public ShiftStatusUpdateDTO() {
    }

    public ShiftStatus getShiftStatus() {
        return shiftStatus;
    }

    public void setShiftStatus(ShiftStatus shiftStatus) {
        this.shiftStatus = shiftStatus;
    }
}
