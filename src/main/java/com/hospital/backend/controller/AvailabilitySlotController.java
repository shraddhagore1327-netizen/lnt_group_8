
package com.hospital.backend.controller;

import com.hospital.backend.entity.AvailabilitySlot;
import com.hospital.backend.service.AvailabilitySlotService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/availability-slots")
@CrossOrigin(origins = "http://localhost:4200")
public class AvailabilitySlotController {

    private final AvailabilitySlotService slotService;

    public AvailabilitySlotController(
            AvailabilitySlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping
    public List<AvailabilitySlot> getAllSlots() {
        return slotService.getAllSlots();
    }

    @GetMapping("/{id}")
    public AvailabilitySlot getSlotById(@PathVariable Long id) {
        return slotService.getSlotById(id);
    }

    @PostMapping
    public AvailabilitySlot addSlot(
            @RequestBody AvailabilitySlot slot) {
        return slotService.addSlot(slot);
    }

    @PutMapping("/{id}")
    public AvailabilitySlot updateSlot(
            @PathVariable Long id,
            @RequestBody AvailabilitySlot slot) {
        return slotService.updateSlot(id, slot);
    }

    @DeleteMapping("/{id}")
    public String deleteSlot(@PathVariable Long id) {
        slotService.deleteSlot(id);
        return "Availability slot deleted successfully";
    }
}
