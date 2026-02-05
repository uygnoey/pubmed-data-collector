package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedSpaceFlightMission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedSpaceFlightMission Repository
 * KR: PubmedSpaceFlightMission 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedSpaceFlightMission entity
 */
@Repository
public interface PubmedSpaceFlightMissionRepository extends JpaRepository<PubmedSpaceFlightMission, Long> {
}
