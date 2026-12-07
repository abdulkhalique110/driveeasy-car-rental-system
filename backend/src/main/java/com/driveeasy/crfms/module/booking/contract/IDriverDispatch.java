package com.driveeasy.crfms.module.booking.contract;

import com.driveeasy.crfms.module.booking.model.DriverAssignment;
import java.util.List;

/**
 * Interface Segregation Principle (ISP):
 * Focused interface for FleetManager driver dispatch operations.
 */
public interface IDriverDispatch {
    DriverAssignment assignDriver(Long bookingId, Long driverId);
    List<DriverAssignment> getAllAssignments();
}
