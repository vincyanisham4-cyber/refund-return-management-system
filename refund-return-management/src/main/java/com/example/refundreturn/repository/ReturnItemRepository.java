package com.example.refundreturn.repository;

import com.example.refundreturn.entity.ReturnItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnItemRepository extends JpaRepository<ReturnItem, Long> {
}
