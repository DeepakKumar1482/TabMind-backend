package com.tabmind.backend.repository;

import com.tabmind.backend.model.Page;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PageRepository extends MongoRepository<Page, String> {

    List<Page> findBySessionId(String sessionId);

    List<Page> findByWorkspaceId(String workspaceId);

    List<Page> findByUrlIn(List<String> urls);
}
