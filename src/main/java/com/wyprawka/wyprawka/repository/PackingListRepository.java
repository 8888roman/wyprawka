package com.wyprawka.wyprawka.repository;

import com.wyprawka.wyprawka.model.PackingList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PackingListRepository extends JpaRepository<PackingList, Long> {
    Optional<PackingList> findByShareToken(String shareToken);
}

