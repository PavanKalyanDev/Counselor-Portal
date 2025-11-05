package com.example.demo.Controller;

import com.example.demo.Entity.Enquiry;
import com.example.demo.Entity.User;
import com.example.demo.Repository.EnquiryRepository;
import com.example.demo.Repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enquiries")
public class EnquiryController {

    private final EnquiryRepository enquiryRepo;
    private final UserRepository userRepo;

    public EnquiryController(EnquiryRepository enquiryRepo, UserRepository userRepo) {
        this.enquiryRepo = enquiryRepo;
        this.userRepo = userRepo;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    @PostMapping
    public ResponseEntity<Enquiry> add(@RequestBody Enquiry enquiry) {
        User counselor = getCurrentUser();
        enquiry.setCounselor(counselor);
        Enquiry saved = enquiryRepo.save(enquiry);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Enquiry>> list() {
        List<Enquiry> list = enquiryRepo.findByCounselor(getCurrentUser());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enquiry> get(@PathVariable Long id) {
        Enquiry e = enquiryRepo.findById(id).orElseThrow();
        if (!e.getCounselor().equals(getCurrentUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(e);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Enquiry> update(@PathVariable Long id, @RequestBody Enquiry updated) {
        Enquiry e = enquiryRepo.findById(id).orElseThrow();
        if (!e.getCounselor().equals(getCurrentUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        e.setName(updated.getName());
        e.setCourse(updated.getCourse());
        e.setMode(updated.getMode());
        e.setDate(updated.getDate());
        e.setAddress(updated.getAddress());
        Enquiry saved = enquiryRepo.save(e);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Enquiry e = enquiryRepo.findById(id).orElseThrow();
        if (!e.getCounselor().equals(getCurrentUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        enquiryRepo.delete(e);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/success-count")
    public ResponseEntity<Long> count() {
        long count = enquiryRepo.countByCounselorAndSuccessTrue(getCurrentUser());
        return ResponseEntity.ok(count);
    }

    @PatchMapping("/{id}/toggle-success")
    public ResponseEntity<Enquiry> toggle(@PathVariable Long id) {
        Enquiry e = enquiryRepo.findById(id).orElseThrow();
        if (!e.getCounselor().equals(getCurrentUser())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        e.setSuccess(!e.isSuccess());
        Enquiry saved = enquiryRepo.save(e);
        return ResponseEntity.ok(saved);
    }
}