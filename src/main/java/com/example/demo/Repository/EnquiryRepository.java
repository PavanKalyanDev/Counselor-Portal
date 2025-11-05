package com.example.demo.Repository;

import com.example.demo.Entity.Enquiry;
import com.example.demo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {
    List<Enquiry> findByCounselor(User counselor);
    long countByCounselorAndSuccessTrue(User counselor);
}