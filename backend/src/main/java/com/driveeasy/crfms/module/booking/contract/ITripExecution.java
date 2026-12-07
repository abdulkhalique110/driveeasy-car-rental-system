package com.driveeasy.crfms.module.booking.contract;

import com.driveeasy.crfms.module.booking.model.AssignmentStatus;
import com.driveeasy.crfms.module.booking.model.DriverAssignment;
import java.util.List;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for Driver trip execution operations.
 */
public interface ITripExecution {
    List<DriverAssignment> getTripsForDriver(Long driverId);
    DriverAssignment updateTripStatus(Long assignmentId, Long driverId, AssignmentStatus status);
}
