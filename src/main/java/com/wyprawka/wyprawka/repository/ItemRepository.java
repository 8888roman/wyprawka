package com.wyprawka.wyprawka.repository;

import com.wyprawka.wyprawka.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}

