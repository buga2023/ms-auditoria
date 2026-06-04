package com.ucsal.auditoria.repository;

import com.ucsal.auditoria.entity.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {

    List<LogAuditoria> findByServico(String servico);

    List<LogAuditoria> findByUsuario(String usuario);

    List<LogAuditoria> findByServicoAndUsuario(String servico, String usuario);

    List<LogAuditoria> findByTimestampBetween(LocalDateTime inicio, LocalDateTime fim);
}
