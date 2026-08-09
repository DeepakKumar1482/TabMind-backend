package com.tabmind.backend.repository;

import com.tabmind.backend.model.Workspace;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WorkspaceRepository extends MongoRepository<Workspace, String> {
}
