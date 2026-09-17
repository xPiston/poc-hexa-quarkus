package fr.dllv.booking.domain.booking.port.in;

import fr.dllv.booking.domain.booking.port.in.command.ConfirmBookingCommand;
import fr.dllv.booking.domain.booking.port.in.result.BookingResult;

public interface ConfirmBooking {
    BookingResult handle(ConfirmBookingCommand command);
}
