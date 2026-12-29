package com.upms.booking.controller;

import com.upms.booking.entity.InterviewSlot;
import com.upms.booking.entity.SlotBooking;
import com.upms.booking.repository.InterviewSlotRepository;
import com.upms.booking.repository.SlotBookingRepository;
import com.upms.common.api.ApiResponse;
import com.upms.common.enums.Role;
import com.upms.common.exception.BadRequestException;
import com.upms.common.exception.ConflictException;
import com.upms.common.exception.ForbiddenException;
import com.upms.common.exception.ResourceNotFoundException;
import com.upms.common.security.SecurityUtils;
import com.upms.common.security.UserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class BookingController {
    private final InterviewSlotRepository slotRepo;
    private final SlotBookingRepository bookingRepo;

    public BookingController(InterviewSlotRepository slotRepo, SlotBookingRepository bookingRepo) {
        this.slotRepo = slotRepo;
        this.bookingRepo = bookingRepo;
    }

    public record CreateSlotRequest(
            @NotNull Long driveId, @NotBlank String driveTitle, @NotBlank String companyName,
            @NotNull LocalDateTime slotTime, @Min(1) int capacity, String venueOrLink
    ) {}

    @GetMapping("/interview-slots")
    public ResponseEntity<ApiResponse<List<InterviewSlot>>> listSlots(@RequestParam(required = false) Long driveId) {
        if (driveId != null) {
            return ResponseEntity.ok(ApiResponse.ok(slotRepo.findByDriveIdAndActiveTrueOrderBySlotTimeAsc(driveId)));
        }
        return ResponseEntity.ok(ApiResponse.ok(slotRepo.findByActiveTrueOrderBySlotTimeAsc()));
    }

    @PostMapping("/interview-slots")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<InterviewSlot>> createSlot(@Valid @RequestBody CreateSlotRequest req) {
        InterviewSlot slot = new InterviewSlot();
        slot.setDriveId(req.driveId());
        slot.setDriveTitle(req.driveTitle());
        slot.setCompanyName(req.companyName());
        slot.setSlotTime(req.slotTime());
        slot.setCapacity(req.capacity());
        slot.setVenueOrLink(req.venueOrLink());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Interview slot created", slotRepo.save(slot)));
    }

    @PostMapping("/bookings/reserve/{slotId}")
    @Transactional
    public ResponseEntity<ApiResponse<SlotBooking>> reserveSlot(@PathVariable Long slotId) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        InterviewSlot slot = slotRepo.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview slot not found"));
        if (!slot.isActive()) {
            throw new BadRequestException("This slot is no longer active");
        }
        if (bookingRepo.existsBySlotIdAndStudentEmailIgnoreCaseAndStatus(slotId, current.getEmail(), "CONFIRMED")
                || bookingRepo.existsByDriveIdAndStudentEmailIgnoreCaseAndStatus(slot.getDriveId(), current.getEmail(), "CONFIRMED")) {
            throw new ConflictException("You already have a confirmed interview slot booking for this drive");
        }
        if (slot.getBookedCount() >= slot.getCapacity()) {
            throw new ConflictException("This interview slot is fully booked");
        }
        slot.setBookedCount(slot.getBookedCount() + 1);
        slotRepo.save(slot);

        SlotBooking booking = new SlotBooking();
        booking.setSlotId(slot.getId());
        booking.setDriveId(slot.getDriveId());
        booking.setDriveTitle(slot.getDriveTitle());
        booking.setCompanyName(slot.getCompanyName());
        booking.setStudentEmail(current.getEmail());
        booking.setStudentName(current.getFullName());
        booking.setStatus("CONFIRMED");
        booking.setBookingRef("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Slot reserved successfully", bookingRepo.save(booking)));
    }

    @PostMapping("/bookings/{id}/cancel")
    @Transactional
    public ResponseEntity<ApiResponse<SlotBooking>> cancel(@PathVariable Long id) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        SlotBooking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getStudentEmail().equalsIgnoreCase(current.getEmail()) && current.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Cannot cancel another student's booking");
        }
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new BadRequestException("Booking is already cancelled");
        }
        booking.setStatus("CANCELLED");
        slotRepo.findById(booking.getSlotId()).ifPresent(slot -> {
            slot.setBookedCount(Math.max(0, slot.getBookedCount() - 1));
            slotRepo.save(slot);
        });
        return ResponseEntity.ok(ApiResponse.ok("Booking cancelled", bookingRepo.save(booking)));
    }

    @GetMapping("/bookings/mine")
    public ResponseEntity<ApiResponse<List<SlotBooking>>> myBookings() {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingRepo.findByStudentEmailIgnoreCaseOrderByBookedAtDesc(SecurityUtils.getCurrentUser().getEmail())));
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasAnyRole('ADMIN','PLACEMENT_OFFICER','RECRUITER')")
    public ResponseEntity<ApiResponse<List<SlotBooking>>> allBookings() {
        return ResponseEntity.ok(ApiResponse.ok(bookingRepo.findAll()));
    }
}
