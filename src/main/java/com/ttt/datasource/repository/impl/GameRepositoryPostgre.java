package com.ttt.datasource.repository.impl;

import com.ttt.datasource.model.GameEntity;
import com.ttt.domain.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface GameRepositoryPostgre extends JpaRepository<GameEntity,String> {

}
