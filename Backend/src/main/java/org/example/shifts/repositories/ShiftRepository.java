package org.example.shifts.repositories;

import org.example.shifts.entities.Shift;
import org.example.shifts.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByShiftStatus(ShiftStatus shiftStatus);

    List<Shift> findByShiftStatusAndDateLessThanEqual(ShiftStatus shiftStatus, LocalDate date);

    List<Shift> findByClient_ClientId(Long clientId);

    List<Shift> findByEmployee_UserId(Long employeeId);

    List<Shift> findByClient_Agencies_AgencyId(Long agencyId);

    List<Shift> findByContract_Agency_AgencyId(Long agencyId);
}
