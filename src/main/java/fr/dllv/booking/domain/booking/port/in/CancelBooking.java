package fr.dllv.booking.domain.booking.port.in;

import fr.dllv.booking.domain.booking.port.in.command.CancelBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.CancellationResult;

public interface CancelBooking {
    CancellationResult handle(CancelBookingCommand command);
}
