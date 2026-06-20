package com.ebook.platform.repository;

import com.ebook.platform.model.Purchase;
import com.ebook.platform.model.Story;
import com.ebook.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    boolean existsByReaderAndStory(User reader, Story story);
    List<Purchase> findByReader(User reader);
}