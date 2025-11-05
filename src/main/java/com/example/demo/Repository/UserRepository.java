package com.example.demo.Repository;

import java.util.Optional;

import com.example.demo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

	
	Optional<User>findByEmail(String email);
}
