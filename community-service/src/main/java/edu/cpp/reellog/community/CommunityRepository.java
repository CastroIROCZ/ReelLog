package edu.cpp.reellog.community;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface CommunityRepository extends JpaRepository<CommunityPost, String> {
    List<CommunityPost> findByActiveTrueOrderByPublishedAtDesc();

    List<CommunityPost> findByActiveTrueAndLakeIdOrderByPublishedAtDesc(String lakeId);
}
