package com.tabmind.backend.repository;

import com.tabmind.backend.model.Session;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SessionRepository extends MongoRepository<Session, String> {

    List<Session> findByWorkspaceId(String workspaceId);
}
