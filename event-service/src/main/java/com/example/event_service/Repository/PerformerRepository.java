package com.example.event_service.Repository;

import com.example.event_service.Entity.Performer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformerRepository extends JpaRepository<Performer,String> {
}
