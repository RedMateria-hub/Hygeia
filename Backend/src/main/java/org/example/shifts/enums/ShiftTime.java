package org.example.shifts.enums;

import java.time.LocalTime;

public enum ShiftTime {

    Morning(LocalTime.of(6, 0), LocalTime.of(12, 0)),
    Afternoon(LocalTime.of(12, 0), LocalTime.of(17, 0)),
    Evening(LocalTime.of(17, 0), LocalTime.of(21, 0)),
    Night(LocalTime.of(21, 0), LocalTime.of(6, 0)); // crosses midnight

    private final LocalTime start;
    private final LocalTime end;

    ShiftTime(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }

    public boolean contains(LocalTime time) {
        if (start.isBefore(end)) {
            // normal case (same day)
            return !time.isBefore(start) && time.isBefore(end);
        } else {
            // crosses midnight (Night)
            return !time.isBefore(start) || time.isBefore(end);
        }
    }

    public static ShiftTime from(LocalTime time) {
        for (ShiftTime shift : values()) {
            if (shift.contains(time)) {
                return shift;
            }
        }
        throw new IllegalStateException("Invalid time: " + time);
    }
}
