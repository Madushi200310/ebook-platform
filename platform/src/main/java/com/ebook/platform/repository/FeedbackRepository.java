package com.ebook.platform.repository;

import com.ebook.platform.model.Feedback;
import com.ebook.platform.model.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByStory(Story story);
}