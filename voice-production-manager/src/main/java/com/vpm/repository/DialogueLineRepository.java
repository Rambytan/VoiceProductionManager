
package com.vpm.repository;

import com.vpm.entity.DialogueLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DialogueLineRepository
        extends JpaRepository<DialogueLine, Long> {
}
