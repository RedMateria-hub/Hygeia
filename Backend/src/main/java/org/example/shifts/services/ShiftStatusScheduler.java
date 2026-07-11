package org.example.shifts.services;

import org.example.shifts.entities.Shift;
import org.example.shifts.enums.ShiftStatus;
import org.example.shifts.repositories.ShiftRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class ShiftStatusScheduler {

    private final ShiftRepository shiftRepository;

    private static final Set<ShiftStatus> UnavailableStatutes = EnumSet.of(
            ShiftStatus.Pending,
            ShiftStatus.EmployeeCancelled,
            ShiftStatus.ClientCancelled,
            ShiftStatus.EmployeeAbsent
    );

    public ShiftStatusScheduler(ShiftRepository shiftRepository) {
        this.shiftRepository = shiftRepository;
    }

    @Scheduled(fixedRate = 60000) // every minute
    @Transactional
    public void updateShiftStatuses() {
        System.out.println("Shift scheduler is running at " + LocalDateTime.now());
        ZoneId zone = ZoneId.of("Europe/Bucharest");
        LocalDate currentDate = LocalDate.now(zone);
        LocalTime currentTime = LocalTime.now(zone);

        List<Shift> shifts = shiftRepository.findAll();

        for (Shift shift : shifts) {

            if (shift.getDate() == null || shift.getEndTime() == null) {
                continue;
            }

            boolean isExpired =
                    shift.getDate().isBefore(currentDate) ||
                            (shift.getDate().isEqual(currentDate) &&
                                    !shift.getEndTime().isAfter(currentTime));

            if (!isExpired) {
                continue;
            }

            // Rule 1: CONFIRMED -> COMPLETED
            if (shift.getShiftStatus() == ShiftStatus.Confirmed) {
                shift.setShiftStatus(ShiftStatus.Completed);
            }

            // Rule 2: certain statuses -> UNAVAILABLE
            else if (UnavailableStatutes.contains(shift.getShiftStatus())) {
                shift.setShiftStatus(ShiftStatus.Unavailable);
            }
        }
    }
}
