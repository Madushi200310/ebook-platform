package com.ebook.platform.repository;

import com.ebook.platform.model.Story;
import com.ebook.platform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StoryRepository extends JpaRepository<Story, Long> {
    List<Story> findByAuthor(User author);
    List<Story> findByStatusAndPremiumFalse(Story.StoryStatus status);
    List<Story> findByStatus(Story.StoryStatus status);
}