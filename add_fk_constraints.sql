-- FK 제약조건 추가 스크립트
-- KR: 테스트 환경에서 Hibernate가 생성한 스키마에 FK 제약조건 추가
-- EN: Add FK constraints to schema created by Hibernate in test environment

-- Abstract Section -> Article
ALTER TABLE pubmed_abstract_section
    ADD CONSTRAINT fk_abstract_section_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article Date -> Article
ALTER TABLE pubmed_article_date
    ADD CONSTRAINT fk_article_date_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article ID -> Article
ALTER TABLE pubmed_article_id
    ADD CONSTRAINT fk_article_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article Language -> Article
ALTER TABLE pubmed_article_language
    ADD CONSTRAINT fk_article_language_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Author -> Article
ALTER TABLE pubmed_author
    ADD CONSTRAINT fk_author_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Author Affiliation -> Author
ALTER TABLE pubmed_author_affiliation
    ADD CONSTRAINT fk_author_affiliation_author
    FOREIGN KEY (author_id) REFERENCES pubmed_author(id) ON DELETE CASCADE;

-- Author Identifier -> Author
ALTER TABLE pubmed_author_identifier
    ADD CONSTRAINT fk_author_identifier_author
    FOREIGN KEY (author_id) REFERENCES pubmed_author(id) ON DELETE CASCADE;

-- Chemical -> Article
ALTER TABLE pubmed_chemical
    ADD CONSTRAINT fk_chemical_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Grant -> Article
ALTER TABLE pubmed_grant
    ADD CONSTRAINT fk_grant_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Keyword -> Article
ALTER TABLE pubmed_keyword
    ADD CONSTRAINT fk_keyword_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- MeSH Heading -> Article
ALTER TABLE pubmed_mesh_heading
    ADD CONSTRAINT fk_mesh_heading_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- MeSH Qualifier -> MeSH Heading
ALTER TABLE pubmed_mesh_qualifier
    ADD CONSTRAINT fk_mesh_qualifier_mesh_heading
    FOREIGN KEY (mesh_heading_id) REFERENCES pubmed_mesh_heading(id) ON DELETE CASCADE;

-- Publication Type -> Article
ALTER TABLE pubmed_publication_type
    ADD CONSTRAINT fk_publication_type_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Reference -> Article
ALTER TABLE pubmed_reference
    ADD CONSTRAINT fk_reference_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Reference Article ID -> Reference
ALTER TABLE pubmed_reference_article_id
    ADD CONSTRAINT fk_reference_article_id_reference
    FOREIGN KEY (reference_id) REFERENCES pubmed_reference(id) ON DELETE CASCADE;

-- Elocation ID -> Article
ALTER TABLE pubmed_elocation_id
    ADD CONSTRAINT fk_elocation_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- 그 외 테이블들 (필요시 추가)
ALTER TABLE pubmed_citation_subset
    ADD CONSTRAINT fk_citation_subset_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_comments_corrections
    ADD CONSTRAINT fk_comments_corrections_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_databank
    ADD CONSTRAINT fk_databank_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_gene_symbol
    ADD CONSTRAINT fk_gene_symbol_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_general_note
    ADD CONSTRAINT fk_general_note_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_investigator
    ADD CONSTRAINT fk_investigator_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_object
    ADD CONSTRAINT fk_object_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_other_abstract
    ADD CONSTRAINT fk_other_abstract_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_other_id
    ADD CONSTRAINT fk_other_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_personal_name_subject
    ADD CONSTRAINT fk_personal_name_subject_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_pub_date_history
    ADD CONSTRAINT fk_pub_date_history_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_publication_status
    ADD CONSTRAINT fk_publication_status_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_space_flight_mission
    ADD CONSTRAINT fk_space_flight_mission_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_supplemental_mesh
    ADD CONSTRAINT fk_supplemental_mesh_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_databank_accession
    ADD CONSTRAINT fk_databank_accession_databank
    FOREIGN KEY (databank_id) REFERENCES pubmed_databank(id) ON DELETE CASCADE;

ALTER TABLE pubmed_investigator_affiliation
    ADD CONSTRAINT fk_investigator_affiliation_investigator
    FOREIGN KEY (investigator_id) REFERENCES pubmed_investigator(id) ON DELETE CASCADE;

ALTER TABLE pubmed_investigator_identifier
    ADD CONSTRAINT fk_investigator_identifier_investigator
    FOREIGN KEY (investigator_id) REFERENCES pubmed_investigator(id) ON DELETE CASCADE;

ALTER TABLE pubmed_object_param
    ADD CONSTRAINT fk_object_param_object
    FOREIGN KEY (object_id) REFERENCES pubmed_object(id) ON DELETE CASCADE;

ALTER TABLE pubmed_other_abstract_section
    ADD CONSTRAINT fk_other_abstract_section_other_abstract
    FOREIGN KEY (other_abstract_id) REFERENCES pubmed_other_abstract(id) ON DELETE CASCADE;

ALTER TABLE pubmed_affiliation_identifier
    ADD CONSTRAINT fk_affiliation_identifier_affiliation
    FOREIGN KEY (affiliation_id) REFERENCES pubmed_author_affiliation(id) ON DELETE CASCADE;
