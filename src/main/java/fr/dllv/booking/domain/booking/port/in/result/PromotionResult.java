package fr.dllv.booking.domain.booking.port.in.result;

public record PromotionResult(String promotedBookingId) {

    public boolean somebodyWasPromoted() {
        return promotedBookingId != null;
    }
}
