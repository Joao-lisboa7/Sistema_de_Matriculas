package com.sistemadematriculas.backend.matricula.repository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class MatriculaReferenceRepository {

    private final MongoTemplate mongoTemplate;

    public MatriculaReferenceRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public boolean existsByDisciplinaId(String disciplinaId) {
        Query query = Query.query(Criteria.where("disciplinaId").is(disciplinaId)).limit(1);
        return mongoTemplate.exists(query, "matriculas");
    }
}
