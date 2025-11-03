package com.springboot.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.springboot.model.ProjectMember;
import com.springboot.model.ProjectMemberId;

@Repository

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {
    public Page<ProjectMember> findByIdUserIdOrderByCreatedAtDesc(String id, Pageable pageble);
    public Page<ProjectMember> findByIdProjectId(String id, Pageable pageble);

    @Modifying
    @Query(
    """
        DELETE FROM ProjectMember p WHERE p.id.projectId = ?1
    """)
    public void deleteByProjectId(String id);
}
