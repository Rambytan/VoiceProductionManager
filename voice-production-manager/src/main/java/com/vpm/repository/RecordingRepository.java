
package com.vpm.repository;

import com.vpm.entity.Recording;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecordingRepository
        extends JpaRepository<Recording, Long> {
}
