package fr.dllv.booking.domain.booking.port.in;

import fr.dllv.booking.domain.booking.port.in.command.PromoteFromWaitlistCommand;
import fr.dllv.booking.domain.booking.port.in.result.PromotionResult;

public interface PromoteFromWaitlist {
    PromotionResult handle(PromoteFromWaitlistCommand command);
}
