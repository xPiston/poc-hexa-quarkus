package fr.dllv.booking.ui.http.dto;

public record CreateBookingRequest(String resourceId, String startsAt, String endsAt, Boolean joinWaitlist) {

    public boolean joinWaitlistOrDefault() {
        return joinWaitlist != null && joinWaitlist;
    }
}
